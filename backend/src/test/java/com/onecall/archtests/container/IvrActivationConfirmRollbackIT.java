package com.onecall.archtests.container;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import com.onecall.core.ivr.internal.activationconfirm.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static org.assertj.core.api.Assertions.*;

class IvrActivationConfirmRollbackIT {
    private java.util.concurrent.atomic.AtomicReference<java.sql.SQLException> captureServerFailure(IvrActivationConfirmFixture fixture) {
        var captured = new java.util.concurrent.atomic.AtomicReference<java.sql.SQLException>();
        fixture.dsl().configuration().set(new org.jooq.impl.DefaultExecuteListener() {
            @Override public void exception(org.jooq.ExecuteContext context) {
                var failure = context.sqlException();
                if (failure != null && "P0001".equals(failure.getSQLState())) captured.compareAndSet(null, failure);
            }
        });
        return captured;
    }
    private Throwable issueExistingTrial(IvrActivationConfirmFixture fixture, String event, String fingerprint) {
        var server = captureServerFailure(fixture);
        var failure = org.assertj.core.api.Assertions.catchThrowable(() -> fixture.write().execute(status -> {
            var repository = new JooqIvrInboundResolveRepository(fixture.source(), fixture.dsl(), fixture.inbound.login);
            var witness = repository.begin(false);
            try {
                fixture.inbound.context.getBean(com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.class).issueFirstTrial(
                        new com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.TrialCommand(
                                fixture.inbound.subject, fixture.policy, event, fingerprint),
                        new com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.Witness(witness.login(), witness.pid(), witness.transactionId()));
                return null;
            } finally { repository.restore(witness); }
        }));
        assertThat(failure).isInstanceOfAny(IllegalStateException.class, IvrInboundResolveException.class);
        assertThat(failure.getMessage()).isIn("IVR trial unavailable", "SERVICE_UNAVAILABLE");
        assertThat((Object) server.get()).isNotNull();
        return server.get();
    }
    private java.sql.SQLException sqlState(Throwable failure, String expectedMessage) {
        for (Throwable current = failure; current != null; current = current.getCause())
            if (current instanceof java.sql.SQLException sql && "P0001".equals(sql.getSQLState())) {
                assertThat(sql.getMessage()).contains(expectedMessage);
                assertThat((Object) sql).isInstanceOf(org.postgresql.util.PSQLException.class);
                var metadata = ((org.postgresql.util.PSQLException) sql).getServerErrorMessage();
                assertThat(metadata).isNotNull();
                assertThat(metadata.getSQLState()).isEqualTo("P0001");
                assertThat(metadata.getMessage()).isEqualTo(expectedMessage);
                assertThat(metadata.getSeverity()).isEqualTo("ERROR");
                assertThat(metadata.getRoutine()).isEqualTo("exec_stmt_raise");
                System.out.println("PA52 native fault: " + metadata.getSQLState() + " " + metadata.getMessage() + " " + metadata.getRoutine());
                return sql;
            }
        fail("expected PostgreSQL P0001 " + expectedMessage, failure);
        throw new AssertionError("unreachable");
    }
    private IvrCallUsageReservation deny(IvrCallUsageReservation delegate, boolean debit) {
        return new IvrCallUsageReservation() {
            public Preview preview(UUID subject, ApprovedInput input, Witness witness) { return delegate.preview(subject, input, witness); }
            public Reservation reserve(String call, UUID subject, ApprovedInput input, Preview preview, Witness witness) {
                if (debit) delegate.reserve(call, subject, input, preview, witness);
                return new Reservation(Denial.DATA_INTEGRITY, null, null, 0, null, preview.balanceAsOf(), null);
            }
        };
    }
    private void noAttempt(IvrActivationConfirmFixture fixture) throws Exception {
        assertThat(fixture.inbound.scalar("SELECT status FROM ivr.outbound_call_task")).isEqualTo("PENDING");
        assertThat(fixture.inbound.scalar("SELECT count(*) FROM ivr.call_record WHERE task_id IS NOT NULL")).isEqualTo("0");
        assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
        assertThat(fixture.inbound.scalar("SELECT reserved_units FROM entitlement_metering.entitlement_balance")).isEqualTo("0");
        assertThat(fixture.inbound.scalar("SELECT status FROM ivr.inbound_session")).isEqualTo("CONFIRMED");
        fixture.assertAccepted();
    }
    @Test void retainsActivationTrialAndConfirmedSessionOnExpectedDenial() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(true); fixture.inbound.task(); var request = fixture.original("denial");
            var service = fixture.customized(repository -> repository, repository -> repository, owner -> deny(owner, false), fixture.inbound.providers.decisions(), fixture.write());
            assertThat(service.confirmIvrActivation(request).reasonCode()).isEqualTo("DATA_INTEGRITY"); noAttempt(fixture);
        }
    }
    @Test void undoesTentativeClaimLinkDebitAndReservationWithoutSwitch() throws Exception {
        for (boolean debit : List.of(true, false)) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(true); fixture.inbound.task(); var request = fixture.original("tentative"); var claims = new AtomicInteger();
            var service = fixture.customized(repository -> IvrInboundResolveFixture.intercept(repository, (method, arguments) -> {
                if (method.getName().equals("claim")) claims.incrementAndGet();
                if (!debit && method.getName().equals("link")) return false;
                return IvrInboundResolveFixture.PASS;
            }), repository -> repository, owner -> debit ? deny(owner, true) : owner, fixture.inbound.providers.decisions(), fixture.write());
            var result = service.confirmIvrActivation(request); assertThat(result.reservationId()).isNull();
            assertThat(claims.get()).isEqualTo(1); noAttempt(fixture);
            String before = fixture.snapshot(); assertThat(service.confirmIvrActivation(request)).isEqualTo(result); assertThat(fixture.snapshot()).isEqualTo(before);
        }
    }
    @Test void rollsWholeTransactionOnOwnerAndTrialSqlFault() throws Exception {
        for (String relation : List.of("activation_consent.consent_record", "entitlement_metering.trial_grant")) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("owner-sql"); String before = fixture.snapshot();
            try (var connection = fixture.inbound.database.admin()) { execute(connection, "ALTER TABLE " + relation + " ADD CONSTRAINT pa52_fault CHECK (false) NOT VALID"); }
            assertThatThrownBy(() -> fixture.service().confirmIvrActivation(request)).isInstanceOf(IvrInboundResolveException.class);
            assertThat(fixture.snapshot()).isEqualTo(before);
        }
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("policy-disable-race"); String before = fixture.snapshot();
            var trialFailure = captureServerFailure(fixture);
            var service = fixture.customized(java.util.function.UnaryOperator.identity(), java.util.function.UnaryOperator.identity(),
                    trial -> new com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial() {
                        public com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.PolicyResult currentPolicy(
                                com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.Witness witness) { return trial.currentPolicy(witness); }
                        public com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.TrialResult issueFirstTrial(
                                com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.TrialCommand command,
                                com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.Witness witness) {
                            try (var connection = fixture.inbound.database.admin()) {
                                execute(connection, "UPDATE entitlement_metering.trial_policy_version SET enabled=false,revision=revision+1 WHERE id=?", command.policyVersionId());
                            } catch (Exception failure) { throw new AssertionError(failure); }
                            return trial.issueFirstTrial(command, witness);
                        }
                    }, java.util.function.UnaryOperator.identity(), fixture.inbound.providers.decisions(), fixture.write());
            var response = fixture.http(request, true, service);
            assertThat(response.statusCode()).isEqualTo(503);
            assertThat(response.body()).doesNotContain("TRIAL_POLICY_NOT_FOUND", "P0001", "entitlement_metering", "policy-disable-race");
            sqlState(trialFailure.get(), "TRIAL_POLICY_NOT_FOUND");
            assertThat(fixture.snapshot()).isEqualTo(before);
            assertThat(fixture.inbound.scalar("SELECT enabled::text FROM entitlement_metering.trial_policy_version")).isEqualTo("false");
        }
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("trial-action-conflict"); fixture.service().confirmIvrActivation(request);
            String before = fixture.snapshot();
            var conflict = issueExistingTrial(fixture, request.command().eventId(), "a".repeat(64));
            sqlState(conflict, "TRIAL_ACTION_CONFLICT");
            assertThat(fixture.snapshot()).isEqualTo(before);
        }
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("trial-data-integrity"); fixture.service().confirmIvrActivation(request);
            try (var connection = fixture.inbound.database.admin()) {
                execute(connection, "SET session_replication_role = replica");
                execute(connection, "UPDATE entitlement_metering.entitlement_grant SET source_ref_id=?", UUID.randomUUID());
                execute(connection, "SET session_replication_role = origin");
            }
            String before = fixture.snapshot();
            var integrity = issueExistingTrial(fixture, "trial-data-integrity-retry", "b".repeat(64));
            sqlState(integrity, "TRIAL_DATA_INTEGRITY");
            assertThat(fixture.snapshot()).isEqualTo(before);
        }
    }
    @Test void rollsWholeTransactionOnDecisionOutboxAuditAndCipherFault() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("cipher-fault"); String before = fixture.snapshot();
            var cipher = new IvrInboundProviders.DecisionCipher() {
                public IvrInboundProviders.Result<IvrInboundProviders.Envelope> seal(byte[] plaintext, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) {
                    throw new IllegalStateException("pa52-cipher-sentinel");
                }
                public IvrInboundProviders.Result<byte[]> open(IvrInboundProviders.Envelope envelope, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) {
                    return fixture.inbound.providers.decisions().open(envelope, purpose, dataClass);
                }
            };
            var service = fixture.customized(repository -> repository, repository -> repository, owner -> owner, cipher, fixture.write());
            assertThatThrownBy(() -> service.confirmIvrActivation(request)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
            assertThat(fixture.snapshot()).isEqualTo(before);
        }
        for (String relation : List.of("ivr.ivr_decision", "platform.outbox_event", "audit.audit_fact")) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("fact-sql"); String before = fixture.snapshot();
            try (var connection = fixture.inbound.database.admin()) { execute(connection, "ALTER TABLE " + relation + " ADD CONSTRAINT pa52_fault CHECK (false) NOT VALID"); }
            assertThatThrownBy(() -> fixture.service().confirmIvrActivation(request)).isInstanceOf(IvrInboundResolveException.class);
            assertThat(fixture.snapshot()).isEqualTo(before);
        }
    }
    @Test void poisonsTransactionOnEveryRoleRestorationFault() throws Exception {
        for (boolean ownerReturn : List.of(false, true)) for (boolean risk : List.of(true, false)) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("restore");
            if (risk) fixture.risk("CONFLICT", true); else fixture.service().confirmIvrActivation(request);
            String before = fixture.snapshot();
            var armed = new java.util.concurrent.atomic.AtomicBoolean(ownerReturn);
            var entered = new java.util.concurrent.atomic.AtomicBoolean();
            if (ownerReturn) fixture.dsl().configuration().set(new org.jooq.impl.DefaultExecuteListener() {
                @Override public void executeStart(org.jooq.ExecuteContext context) {
                    if ("SET LOCAL ROLE activation_consent_role".equals(context.sql())) entered.set(true);
                    if (entered.get() && "SET LOCAL ROLE ivr_role".equals(context.sql()) && armed.compareAndSet(true, false)) throw new IllegalStateException("owner return failed");
                }
            });
            var service = fixture.customized(repository -> IvrInboundResolveFixture.intercept(repository, (method, arguments) -> {
                if (!ownerReturn && method.getName().equals("restore")) throw new IllegalStateException("role restoration failed");
                return IvrInboundResolveFixture.PASS;
            }), repository -> repository, owner -> owner, fixture.inbound.providers.decisions(), fixture.write());
            assertThatThrownBy(() -> service.confirmIvrActivation(request)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
            assertThat(fixture.snapshot()).isEqualTo(before);
            fixture.risk("CONFLICT", false); assertThatCode(() -> fixture.service().confirmIvrActivation(request)).doesNotThrowAnyException();
        }
    }
    @Test void preservesCurrentUnknownAndConfirmedSessionOnRefusal() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("unknown");
            try (var connection = fixture.inbound.database.admin()) { execute(connection, "UPDATE ivr.call_record SET status='UNKNOWN',revision=revision+1"); }
            var result = fixture.service().confirmIvrActivation(request);
            assertThat(result.reasonCode()).isEqualTo("CONFIRMATION_NOT_ALLOWED");
            assertThat(fixture.inbound.scalar("SELECT status FROM ivr.call_record")).isEqualTo("UNKNOWN");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM activation_consent.consent_record")).isEqualTo("0");
        }
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("confirmed-without-decision");
            try (var connection = fixture.inbound.database.admin()) {
                execute(connection, "UPDATE ivr.inbound_session SET status='CONFIRMED',confirmed_subject_id=subject_id,confirmed_at=clock_timestamp(),revision=revision+1 WHERE call_id=?", request.callId());
            }
            String before = fixture.snapshot();
            var response = fixture.http(request, true);
            assertThat(response.statusCode()).isEqualTo(503);
            assertThat(response.body()).doesNotContain("confirmed-without-decision", "ACTIVATION_NEXT_ACTION", "P0001", "SELECT ");
            assertThat(fixture.snapshot()).isEqualTo(before);
        }
    }
    @Test void returnsOnlyProvenCommittedFirstEventAfterLostCommitAck() throws Exception {
        for (String risk : List.of("absent", "cleared", "open")) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("lost-ack"); var attempts = new AtomicInteger();
            if (risk.equals("cleared")) { fixture.risk("RECYCLED", true); fixture.risk("RECYCLED", false); }
            var lost = new TransactionTemplate() {
                @Override public <Value> Value execute(TransactionCallback<Value> callback) {
                    attempts.incrementAndGet(); fixture.write().execute(callback);
                    if (risk.equals("open")) try { fixture.risk("RECYCLED", true); } catch (Exception failure) { throw new AssertionError(failure); }
                    throw new TransactionSystemException("lost committed acknowledgement");
                }
            };
            var service = fixture.customized(repository -> repository, repository -> repository, owner -> owner, fixture.inbound.providers.decisions(), lost);
            if (risk.equals("open")) assertThatThrownBy(() -> service.confirmIvrActivation(request)).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
            else assertThat(service.confirmIvrActivation(request).purpose()).isEqualTo("ACTIVATION_NEXT_ACTION");
            assertThat(attempts.get()).isEqualTo(1); fixture.assertAccepted();
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM ivr.ivr_decision WHERE purpose='ACTIVATION_NEXT_ACTION'")).isEqualTo("1");
        }
    }
    @Test void failsClosedForUncommittedOrAliasCommitUncertainty() throws Exception {
        for (boolean alias : List.of(true, false)) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var original = fixture.original("uncertain");
            if (alias) fixture.service().confirmIvrActivation(original);
            var request = alias ? fixture.event(original, "alias") : original;
            var lost = new TransactionTemplate() {
                @Override public <Value> Value execute(TransactionCallback<Value> callback) {
                    fixture.write().execute(status -> { Value value = callback.doInTransaction(status); if (!alias) status.setRollbackOnly(); return value; });
                    throw new TransactionSystemException("uncertain acknowledgement");
                }
            };
            var service = fixture.customized(repository -> repository, repository -> repository, owner -> owner, fixture.inbound.providers.decisions(), lost);
            assertThatThrownBy(() -> service.confirmIvrActivation(request)).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.trial_grant")).isEqualTo(alias ? "1" : "0");
        }
    }
    @Test void rollsBackOnLockStatementAndConnectionFailures() throws Exception {
        for (String operation : List.of("lock", "hasOpenCurrentBindingRisk", "time", "connection", "witness")) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("technical"); String before = fixture.snapshot();
            java.util.function.BiFunction<java.lang.reflect.Method, Object[], Object> fault = (method, arguments) -> {
                if (method.getName().equals(operation)) fixture.dsl().fetch("SELECT pg_sleep(3)");
                if (method.getName().equals("hasOpenCurrentBindingRisk") && operation.equals("connection")) {
                    int pid = fixture.dsl().fetchSingle("SELECT pg_backend_pid() AS pid").get("pid", Integer.class);
                    try (var connection = fixture.inbound.database.admin()) { execute(connection, "SELECT pg_terminate_backend(?)", pid); }
                    catch (Exception failure) { throw new AssertionError(failure); }
                }
                if (method.getName().equals("hasOpenCurrentBindingRisk") && operation.equals("witness")) {
                    var witness = (IvrInboundResolveRepository.Witness) arguments[1];
                    arguments[1] = new IvrInboundResolveRepository.Witness(witness.login(), witness.pid() + 1, witness.transactionId());
                }
                return IvrInboundResolveFixture.PASS;
            };
            var service = fixture.customized(repository -> IvrInboundResolveFixture.intercept(repository, fault),
                    repository -> IvrActivationConfirmFixture.intercept(IvrActivationConfirmRepository.class, repository, fault), owner -> owner,
                    fixture.inbound.providers.decisions(), fixture.write());
            assertThatThrownBy(() -> service.confirmIvrActivation(request)).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
            assertThat(fixture.snapshot()).isEqualTo(before);
            fixture.write().execute(status -> {
                assertThat(fixture.dsl().fetchSingle("SELECT current_user AS role").get("role", String.class)).isEqualTo(fixture.inbound.login); return null;
            });
        }
    }
    @Test void redactsAllPersistedFactsErrorsAndCapturedLogs() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(true); fixture.inbound.task(); var request = fixture.original("redaction"); var decision = fixture.service().confirmIvrActivation(request);
            String facts = fixture.inbound.scalar("SELECT coalesce(string_agg(response_snapshot::text,' '),'') FROM ivr.ivr_decision")
                    + fixture.inbound.scalar("SELECT coalesce(string_agg(payload_redacted::text,' '),'') FROM platform.outbox_event");
            assertThat(facts).doesNotContain(fixture.inbound.caller, fixture.inbound.password, "fixture-signature");
            String payload = fixture.inbound.scalar("SELECT payload_redacted::text FROM platform.outbox_event WHERE event_type='IVR_CONFIRMATION_DECIDED'");
            assertThat(fixture.inbound.scalar("SELECT event_domain FROM platform.outbox_event WHERE event_type='IVR_CONFIRMATION_DECIDED'")).isEqualTo("IVR_CONFIRM");
            assertThat(fixture.inbound.scalar("SELECT dedupe_key FROM platform.outbox_event WHERE event_type='IVR_CONFIRMATION_DECIDED'")).isEqualTo("ivr_decision:" + decision.decisionId());
            assertThat(fixture.inbound.scalar("SELECT aggregate_type FROM platform.outbox_event WHERE event_type='IVR_CONFIRMATION_DECIDED'")).isEqualTo("IVR_DECISION");
            assertThat(fixture.inbound.scalar("SELECT aggregate_id::text FROM platform.outbox_event WHERE event_type='IVR_CONFIRMATION_DECIDED'")).isEqualTo(decision.decisionId().toString());
            var fields = fixture.mapper.readTree(payload); var keys = new TreeSet<String>(); fields.properties().forEach(entry -> keys.add(entry.getKey()));
            assertThat(fields.get("decisionId").asString()).isEqualTo(decision.decisionId().toString());
            assertThat(fields.get("callId").asString()).isEqualTo(decision.callId());
            assertThat(fields.get("purpose").asString()).isEqualTo("ACTIVATION_NEXT_ACTION");
            assertThat(fields.get("action").asString()).isEqualTo(decision.action().name());
            assertThat(fields.get("reasonCode").asString()).isEqualTo(decision.reasonCode());
            assertThat(fields.get("reservationId").asString()).isEqualTo(decision.reservationId().toString());
            assertThat(fields.get("taskId").asString()).isEqualTo(decision.task().taskId());
            assertThat(fields.get("authorizedRecordingSeconds").asInt()).isEqualTo(decision.authorizedRecordingSeconds());
            assertThat(fields.get("authorizationExpiresAt").asString()).isEqualTo(decision.authorizationExpiresAt().toString());
            assertThat(keys).containsExactlyInAnyOrder("decisionId", "callId", "purpose", "action", "reasonCode", "reservationId", "taskId", "authorizedRecordingSeconds", "authorizationExpiresAt");
            var canonical = new TreeMap<String, Object>(); fields.properties().forEach(entry -> canonical.put(entry.getKey(), entry.getValue()));
            assertThat(fixture.inbound.scalar("SELECT payload_sha256 FROM platform.outbox_event WHERE event_type='IVR_CONFIRMATION_DECIDED'"))
                    .isEqualTo(com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.sha256(com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics.canonical(canonical)));
            assertThat(fixture.inbound.scalar("SELECT (fact.after_snapshot=decision.response_snapshot)::text FROM audit.audit_fact fact JOIN ivr.ivr_decision decision ON decision.id=fact.object_id WHERE fact.action_code='IVR_ACTIVATION_CONFIRM'")).isEqualTo("true");
            fixture.risk("MANUAL_REVIEW", true); String before = fixture.snapshot();
            var root = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
            var captured = new ch.qos.logback.core.read.ListAppender<ch.qos.logback.classic.spi.ILoggingEvent>(); captured.start(); root.addAppender(captured);
            try {
                var response = fixture.http(request, true); assertThat(response.statusCode()).isEqualTo(409);
                assertThat(response.body()).doesNotContain("MANUAL_REVIEW", "subject_risk_state", fixture.inbound.binding.toString(), "SELECT ", fixture.inbound.caller);
                assertThat(captured.list).allSatisfy(event -> assertThat(event.getFormattedMessage()).doesNotContain("MANUAL_REVIEW", "subject_risk_state", fixture.inbound.binding.toString(), fixture.inbound.password, fixture.inbound.caller, "fixture-signature"));
            } finally { root.detachAppender(captured); captured.stop(); }
            assertThat(fixture.snapshot()).isEqualTo(before);
        }
    }
}
