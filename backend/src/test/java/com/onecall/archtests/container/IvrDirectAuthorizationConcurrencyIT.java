package com.onecall.archtests.container;

import com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationService;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.Decision;
import java.sql.Connection;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.one;

class IvrDirectAuthorizationConcurrencyIT {
    private List<Object> race(IvrDirectAuthorizationFixture fixture, IvrDirectAuthorizationService.Invocation first, IvrDirectAuthorizationService.Invocation second) throws Exception {
        try (var executor = Executors.newFixedThreadPool(2)) {
            var ready = new CountDownLatch(2); var start = new CountDownLatch(1);
            var futures = List.of(first, second).stream().map(request -> executor.submit(() -> {
                ready.countDown(); start.await();
                try { return (Object) fixture.service().authorizeIvrDirectOutbound(request); }
                catch (IvrInboundResolveException failure) { return failure; }
            })).toList();
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue(); start.countDown();
            return List.of(futures.getFirst().get(10, TimeUnit.SECONDS), futures.getLast().get(10, TimeUnit.SECONDS));
        }
    }
    private Object waiting(IvrDirectAuthorizationFixture fixture, Connection holder, IvrDirectAuthorizationService.Invocation request) throws Exception {
        try (var executor = Executors.newSingleThreadExecutor()) {
            var future = executor.submit(() -> {
                try { return (Object) fixture.service().authorizeIvrDirectOutbound(request); }
                catch (IvrInboundResolveException failure) { return failure; }
            });
            return releaseBlocked(fixture, holder, future);
        }
    }
    private Object releaseBlocked(IvrDirectAuthorizationFixture fixture, Connection holder, Future<?> future) throws Exception {
            boolean observed = false; long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            try (var observer = fixture.inbound.database.admin()) {
                while (System.nanoTime() < deadline && !future.isDone()) {
                    observed = "true".equals(one(observer, "SELECT EXISTS(SELECT 1 FROM pg_locks l JOIN pg_stat_activity a ON a.pid=l.pid WHERE a.usename='" + fixture.inbound.login + "' AND NOT l.granted)::text"));
                    if (observed) break;
                    Thread.onSpinWait();
                }
                assertThat(observed).as("native PostgreSQL waiter before release").isTrue();
                holder.commit(); return future.get(5, TimeUnit.SECONDS);
            } finally { holder.rollback(); }
    }
    private Connection lock(IvrDirectAuthorizationFixture fixture, String key) throws Exception {
        var connection = fixture.inbound.database.admin(); connection.setAutoCommit(false);
        execute(connection, "SELECT pg_advisory_xact_lock(hashtextextended(?,0))", key); return connection;
    }
    private void oneReservation(IvrDirectAuthorizationFixture fixture) throws Exception {
        assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("1");
        assertThat(fixture.sql("SELECT count(*) FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'")).isEqualTo("1");
        assertThat(fixture.sql("SELECT reserved_units FROM entitlement_metering.entitlement_balance")).isEqualTo("30");
        assertThat(fixture.sql("SELECT count(*) FROM platform.outbox_event WHERE event_type='IVR_DIRECT_AUTHORIZATION_DECIDED'")).isEqualTo("1");
        assertThat(fixture.sql("SELECT count(*) FROM audit.audit_fact WHERE action_code='IVR_DIRECT_AUTHORIZATION'")).isEqualTo("1");
    }
    @Test void sameEventConcurrentAuthorizationHasOneWinner() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("same-event"); var outcomes = race(fixture, request, request);
            assertThat(outcomes.getFirst()).isInstanceOf(Decision.class).isEqualTo(outcomes.getLast()); oneReservation(fixture);
            assertThat(fixture.sql("SELECT source_event_id FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'")).isEqualTo(request.command().eventId());
        }
    }
    @Test void newEventSameSemanticsConcurrentAuthorizationReplaysWinner() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("new-event"); var outcomes = race(fixture, request, fixture.change(request, "other", "12345645"));
            assertThat(outcomes.getFirst()).isInstanceOf(Decision.class).isEqualTo(outcomes.getLast()); oneReservation(fixture);
            String source = fixture.sql("SELECT source_event_id FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'");
            assertThat(source).isIn(request.command().eventId(), "other");
            String before = fixture.activation.snapshot();
            assertThat(fixture.service().authorizeIvrDirectOutbound(fixture.change(request, "after-race", "12345645"))).isEqualTo(outcomes.getFirst());
            assertThat(fixture.activation.snapshot()).isEqualTo(before);
            assertThat(fixture.sql("SELECT source_event_id FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'")).isEqualTo(source);
        }
    }
    @Test void changedCalleeConcurrentAuthorizationConflictsLoser() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("changed-callee"); var outcomes = race(fixture, request, fixture.change(request, "other", "12345646"));
            assertThat(outcomes.stream().filter(Decision.class::isInstance)).hasSize(1);
            assertThat(outcomes.stream().filter(IvrInboundResolveException.class::isInstance).map(IvrInboundResolveException.class::cast).map(IvrInboundResolveException::code)).containsExactly(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH);
            oneReservation(fixture);
        }
    }
    @Test void directAuthorizationAndTaskCreationUseCallerLock() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("task-first");
            try (var holder = lock(fixture, "ivr.caller:" + fixture.inbound.hmac(fixture.inbound.caller))) {
                fixture.inbound.task();
                assertThat(waiting(fixture, holder, request)).isInstanceOfSatisfying(Decision.class, decision -> assertThat(decision.reasonCode()).isEqualTo("CONFIRMATION_NOT_ALLOWED"));
            }
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
            assertThat(fixture.sql("SELECT status FROM ivr.outbound_call_task")).isEqualTo("PENDING");
        }
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("direct-first");
            fixture.service().authorizeIvrDirectOutbound(request); fixture.taskService();
            assertThatThrownBy(fixture::createTask).isInstanceOfSatisfying(com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException.class,
                    failure -> assertThat(failure.code().name()).isEqualTo("OUTBOUND_CALL_IN_PROGRESS"));
            oneReservation(fixture); assertThat(fixture.sql("SELECT count(*) FROM ivr.outbound_call_task")).isEqualTo("0");
        }
    }
    private void competing(IvrDirectAuthorizationFixture fixture, Connection connection, String status) throws Exception {
        UUID session = UUID.randomUUID();
        String caller = "12345679";
        execute(connection, "INSERT INTO ivr.inbound_session(id,call_id,subject_id,trusted_caller,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,node_id,protocol_version,prompt_version) VALUES (?,'other',?,true,?,?,'123***78',?,'node','v1','prompt')",
                session, fixture.inbound.subject, fixture.inbound.ciphertext(caller), fixture.inbound.hmac(caller), "876***21");
        execute(connection, "INSERT INTO ivr.call_record(id,call_id,session_id,subject_id,caller_ciphertext,caller_number_hmac,caller_masked,access_number_masked,status,node_id,protocol_version) VALUES (?,'other',?,?,?,?,'123***78',?,?,'node','v1')",
                UUID.randomUUID(), session, fixture.inbound.subject, fixture.inbound.ciphertext(caller), fixture.inbound.hmac(caller), "876***21", status);
    }
    @Test void directAuthorizationAndCompetingCallUseCallerSubjectLocks() throws Exception {
        for (boolean directFirst : List.of(false, true)) for (String state : List.of("ACTIVE", "UNKNOWN")) {
            try (var fixture = new IvrDirectAuthorizationFixture()) {
                fixture.start(true); var request = fixture.initial("competing-orders");
                Decision first = directFirst ? fixture.service().authorizeIvrDirectOutbound(request) : null;
                try (var holder = lock(fixture, "subject_number.subject:" + fixture.inbound.subject)) {
                    competing(fixture, holder, state);
                    assertThat(waiting(fixture, holder, request)).isInstanceOfSatisfying(Decision.class, decision -> {
                        if (directFirst) assertThat(decision).isEqualTo(first);
                        else assertThat(decision.reasonCode()).isEqualTo("CALL_IN_PROGRESS");
                    });
                }
                assertThat(fixture.sql("SELECT status FROM ivr.call_record WHERE call_id='other'")).isEqualTo(state);
                assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo(directFirst ? "1" : "0");
            }
        }
    }
    @Test void bindingRevocationAndReplacementSerializeWithAuthorization() throws Exception {
        for (boolean directFirst : List.of(false, true)) for (boolean replacement : List.of(false, true)) {
            try (var fixture = new IvrDirectAuthorizationFixture()) {
                fixture.start(true); var request = fixture.initial("binding-orders");
                if (directFirst) fixture.service().authorizeIvrDirectOutbound(request);
                try (var holder = lock(fixture, "subject_number.number:" + fixture.inbound.hmac(fixture.inbound.caller))) {
                    execute(holder, "UPDATE subject_number.caller_number_binding SET status='DISABLED',revision=revision+1 WHERE id=?", fixture.inbound.binding);
                    if (replacement) {
                        UUID replacementSubject = UUID.randomUUID();
                        execute(holder, "INSERT INTO subject_number.business_subject(id,source) VALUES (?,'IVR')", replacementSubject);
                        execute(holder, "INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,status,verified_at) VALUES (?,?,'MOBILE',?,?,'123***78','ACTIVE',clock_timestamp())",
                                UUID.randomUUID(), replacementSubject, fixture.inbound.ciphertext(fixture.inbound.caller), fixture.inbound.hmac(fixture.inbound.caller));
                    }
                    assertThat(waiting(fixture, holder, request)).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
                }
                assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo(directFirst ? "1" : "0");
            }
        }
    }
    @Test void activationSuspensionAndConsentChangeSerializeWithAuthorization() throws Exception {
        for (boolean directFirst : List.of(false, true)) for (boolean suspension : List.of(false, true)) {
            try (var fixture = new IvrDirectAuthorizationFixture()) {
                fixture.start(true); var request = fixture.initial("activation-orders");
                Decision first = directFirst ? fixture.service().authorizeIvrDirectOutbound(request) : null;
                try (var holder = lock(fixture, "subject_number.subject:" + fixture.inbound.subject)) {
                    if (suspension) execute(holder, "UPDATE activation_consent.service_activation SET status='SUSPENDED',revision=revision+1,updated_at=clock_timestamp()");
                    else {
                        var old = fixture.inbound.approved;
                        fixture.inbound.approved = new com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders.ApprovedConfiguration(old.promptVersion(), old.policyCode(), "v2", old.consentChannel(), old.authorization());
                        execute(holder, "INSERT INTO activation_consent.consent_record(id,subject_id,purpose,channel,event_domain,policy_code,policy_version,prompt_version,action,source_type,source_ref,account_id,snapshot,snapshot_sha256,event_id,request_fingerprint,accepted_at) VALUES (?,?,'SERVICE_ACTIVATION','WEB','ACTIVATION','policy','v2','prompt','DECLINE','ACCOUNT',?,?, '{}'::jsonb,?,?,?,clock_timestamp())",
                            UUID.randomUUID(), fixture.inbound.subject, fixture.inbound.account.toString(), fixture.inbound.account, "a".repeat(64), UUID.randomUUID().toString(), "a".repeat(64));
                    }
                    assertThat(waiting(fixture, holder, request)).isInstanceOfSatisfying(Decision.class, decision -> {
                        if (directFirst) assertThat(decision).isEqualTo(first);
                        else assertThat(decision.reasonCode()).isEqualTo(suspension ? "ACTIVATION_SUSPENDED" : "CONSENT_REQUIRED");
                    });
                }
                assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo(directFirst ? "1" : "0");
            }
        }
    }
    @Test void ownerAccountAndOrganizationRevocationSerializeWithAuthorization() throws Exception {
        for (boolean organization : List.of(false, true)) for (boolean directFirst : List.of(false, true)) {
            try (var fixture = new IvrDirectAuthorizationFixture()) {
                fixture.activation.start(true, organization); var request = fixture.initial("owner-orders");
                Decision first = directFirst ? fixture.service().authorizeIvrDirectOutbound(request) : null;
                String key = organization ? "organization_access.organization:" + fixture.inbound.workspace : "customer_iam.account:" + fixture.inbound.account;
                try (var holder = lock(fixture, key)) {
                    execute(holder, organization ? "UPDATE organization_access.organization SET status='DISABLED',revision=revision+1 WHERE id=?" : "UPDATE customer_iam.customer_account SET status='DISABLED',revision=revision+1 WHERE id=?",
                            organization ? fixture.inbound.workspace : fixture.inbound.account);
                    if (directFirst) { holder.commit(); assertThat(fixture.service().authorizeIvrDirectOutbound(request)).isEqualTo(first); }
                    else assertThat(waiting(fixture, holder, request)).isInstanceOfSatisfying(Decision.class, decision -> assertThat(decision.reasonCode()).isEqualTo(organization ? "ORGANIZATION_INACTIVE" : "ACCOUNT_DISABLED"));
                }
            }
        }
    }
    @Test void currentBindingRiskOpenAndClearSerializeWithReplay() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("risk-replay"); var first = fixture.service().authorizeIvrDirectOutbound(request);
            try (var holder = lock(fixture, "subject_number.subject:" + fixture.inbound.subject)) {
                fixture.activation.risk("CONFLICT", true);
                assertThat(waiting(fixture, holder, request)).isInstanceOf(IvrInboundResolveException.class);
            }
            fixture.activation.risk("CONFLICT", false);
            assertThat(fixture.service().authorizeIvrDirectOutbound(request)).isEqualTo(first); oneReservation(fixture);
        }
        for (String path : List.of("fresh", "same-event", "new-event", "lost-ack")) for (String state : List.of("ABSENT", "OPEN", "CLEARED")) {
            try (var fixture = new IvrDirectAuthorizationFixture()) {
                fixture.start(true); var original = fixture.initial("risk-barrier");
                Decision first = path.equals("same-event") || path.equals("new-event") ? fixture.service().authorizeIvrDirectOutbound(original) : null;
                var request = path.equals("new-event") ? fixture.change(original, "new-risk-event", "12345645") : original;
                String before = first == null ? null : fixture.activation.snapshot();
                Object outcome;
                if (path.equals("lost-ack")) {
                    var committed = new CountDownLatch(1); var proof = new CountDownLatch(1); var writes = new java.util.concurrent.atomic.AtomicInteger();
                    var lost = new org.springframework.transaction.support.TransactionTemplate() {
                        @Override public <Value> Value execute(org.springframework.transaction.support.TransactionCallback<Value> callback) {
                            writes.incrementAndGet(); fixture.activation.write().execute(callback); committed.countDown();
                            try { if (!proof.await(5, TimeUnit.SECONDS)) throw new AssertionError("proof barrier not released"); }
                            catch (InterruptedException failure) { Thread.currentThread().interrupt(); throw new AssertionError(failure); }
                            throw new org.springframework.transaction.TransactionSystemException("lost acknowledgement");
                        }
                    };
                    try (var executor = Executors.newSingleThreadExecutor()) {
                        var future = executor.submit(() -> {
                            try { return (Object) fixture.customized(owner -> owner, fixture.inbound.providers.decisions(), lost).authorizeIvrDirectOutbound(request); }
                            catch (IvrInboundResolveException failure) { return failure; }
                        });
                        try {
                            assertThat(committed.await(5, TimeUnit.SECONDS)).isTrue();
                            before = fixture.activation.snapshot();
                            try (var holder = lock(fixture, "subject_number.subject:" + fixture.inbound.subject)) {
                                risk(fixture, holder, state); proof.countDown(); outcome = releaseBlocked(fixture, holder, future);
                            }
                        } finally { proof.countDown(); }
                    }
                    assertThat(writes).hasValue(1);
                } else {
                    try (var holder = lock(fixture, "subject_number.subject:" + fixture.inbound.subject)) {
                        risk(fixture, holder, state); outcome = waiting(fixture, holder, request);
                    }
                }
                if (state.equals("OPEN")) {
                    assertThat(outcome).as(path + "/" + state).isInstanceOfSatisfying(IvrInboundResolveException.class,
                            failure -> assertThat(failure.code()).isEqualTo(path.equals("lost-ack") ? IvrInboundResolveException.Code.SERVICE_UNAVAILABLE : IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
                    assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo(path.equals("fresh") ? "0" : "1");
                    if (before != null) assertThat(fixture.activation.snapshot()).isEqualTo(before);
                    fixture.activation.risk("CONFLICT", false);
                    var recovered = fixture.service().authorizeIvrDirectOutbound(fixture.change(original, "after-clear", "12345645"));
                    if (first != null) assertThat(recovered).isEqualTo(first);
                } else {
                    assertThat(outcome).as(path + "/" + state).isInstanceOf(Decision.class);
                    if (first != null) assertThat(outcome).isEqualTo(first);
                    if (before != null) assertThat(fixture.activation.snapshot()).isEqualTo(before);
                }
                oneReservation(fixture);
                assertThat(fixture.sql("SELECT source_event_id FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'"))
                        .isEqualTo(path.equals("fresh") && state.equals("OPEN") ? "after-clear" : original.command().eventId());
                assertThat(fixture.sql("SELECT count(*) FROM subject_number.subject_risk_state")).isEqualTo(state.equals("ABSENT") ? "0" : "1");
            }
        }
    }
    private void risk(IvrDirectAuthorizationFixture fixture, Connection holder, String state) throws Exception {
        if (state.equals("ABSENT")) return;
        execute(holder, "INSERT INTO subject_number.subject_risk_state(id,caller_number_binding_id,risk_type,state,source,observed_at,cleared_at) VALUES (?,?,'CONFLICT',?,'OPERATIONS',clock_timestamp(),CASE WHEN ?='CLEARED' THEN clock_timestamp() ELSE NULL END)", UUID.randomUUID(), fixture.inbound.binding, state, state);
    }
    @Test void balanceContentionAndNamedUniqueRacesNeverDoubleReserve() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("balance-lock");
            try (var holder = fixture.inbound.database.admin()) {
                holder.setAutoCommit(false); execute(holder, "SELECT id FROM entitlement_metering.entitlement_balance FOR UPDATE");
                assertThat(waiting(fixture, holder, request)).isInstanceOf(Decision.class);
            }
            oneReservation(fixture);
            try (var connection = fixture.inbound.database.admin()) {
                var classifier = com.onecall.core.ivr.internal.directauthorization.DefaultIvrDirectAuthorizationService.class.getDeclaredMethod("namedDecisionRace", Throwable.class);
                classifier.setAccessible(true);
                String copyDecision = "INSERT INTO ivr.ivr_decision SELECT (jsonb_populate_record(NULL::ivr.ivr_decision,to_jsonb(original)||jsonb_build_object('id',gen_random_uuid(),'source_event_id','other-source'))).* FROM ivr.ivr_decision original WHERE purpose='DIRECT_AUTHORIZATION'";
                org.postgresql.util.PSQLException decisionFailure = catchThrowableOfType(() -> execute(connection, copyDecision), org.postgresql.util.PSQLException.class);
                assertThat((Throwable) decisionFailure).isNotNull(); assertThat(decisionFailure.getSQLState()).isEqualTo("23505");
                assertThat(decisionFailure.getServerErrorMessage().getConstraint()).isEqualTo("uq_ivr_decision_call_purpose");
                assertThat((Boolean) classifier.invoke(null, decisionFailure)).isEqualTo(true);
                String copyReservation = "INSERT INTO entitlement_metering.usage_reservation SELECT (jsonb_populate_record(NULL::entitlement_metering.usage_reservation,to_jsonb(original)||jsonb_build_object('id',gen_random_uuid()))).* FROM entitlement_metering.usage_reservation original";
                org.postgresql.util.PSQLException reservationFailure = catchThrowableOfType(() -> execute(connection, copyReservation), org.postgresql.util.PSQLException.class);
                assertThat((Throwable) reservationFailure).isNotNull(); assertThat(reservationFailure.getSQLState()).isEqualTo("23505");
                assertThat(reservationFailure.getServerErrorMessage().getConstraint()).isEqualTo("uq_usage_reservation_call");
                assertThat((Boolean) classifier.invoke(null, reservationFailure)).isEqualTo(false);
                connection.setAutoCommit(false);
                execute(connection, "ALTER TABLE ivr.ivr_decision DROP CONSTRAINT uq_ivr_decision_call_purpose");
                org.postgresql.util.PSQLException sourceFailure = catchThrowableOfType(() -> execute(connection, copyDecision.replace("'source_event_id','other-source'", "'source_event_id',original.source_event_id")), org.postgresql.util.PSQLException.class);
                connection.rollback();
                assertThat((Throwable) sourceFailure).isNotNull(); assertThat(sourceFailure.getSQLState()).isEqualTo("23505");
                assertThat(sourceFailure.getServerErrorMessage().getConstraint()).isEqualTo("uq_ivr_decision_source");
                assertThat((Boolean) classifier.invoke(null, sourceFailure)).isEqualTo(true);
                assertThat((Boolean) classifier.invoke(null, new java.sql.SQLException("uq_ivr_decision_source", "23505"))).isEqualTo(false);
            }
        }
        for (String constraint : List.of("uq_ivr_decision_call_purpose", "uq_ivr_decision_source", "pk_ivr_decision")) {
            try (var fixture = new IvrDirectAuthorizationFixture()) {
                fixture.start(true); var request = fixture.initial("real-unique-retry");
                if (constraint.equals("uq_ivr_decision_source")) fixture.execute("ALTER TABLE ivr.ivr_decision DROP CONSTRAINT uq_ivr_decision_call_purpose");
                assertThat(fixture.sql("SELECT has_schema_privilege('ivr_role','public','USAGE')::text")).isEqualTo("false");
                fixture.execute("CREATE SEQUENCE ivr.pa57_race");
                fixture.execute("GRANT USAGE,SELECT ON SEQUENCE ivr.pa57_race TO ivr_role");
                fixture.execute("CREATE FUNCTION public.pa57_race() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN IF nextval('ivr.pa57_race')=1 THEN INSERT INTO ivr.ivr_decision SELECT (jsonb_populate_record(NULL::ivr.ivr_decision,to_jsonb(NEW)"
                        + (constraint.equals("pk_ivr_decision") ? "" : "||jsonb_build_object('id',gen_random_uuid())") + ")).*; END IF; RETURN NEW; END $$");
                fixture.execute("CREATE TRIGGER pa57_race BEFORE INSERT ON ivr.ivr_decision FOR EACH ROW WHEN (NEW.purpose='DIRECT_AUTHORIZATION') EXECUTE FUNCTION public.pa57_race()");
                var sqlFailures = new ArrayList<java.sql.SQLException>();
                fixture.activation.dsl().configuration().set((org.jooq.ExecuteListenerProvider) () -> new org.jooq.ExecuteListener() {
                    @Override public void exception(org.jooq.ExecuteContext context) {
                        if (context.sqlException() != null) sqlFailures.add(context.sqlException());
                    }
                });
                var attempts = new java.util.concurrent.atomic.AtomicInteger();
                var service = fixture.customized(owner -> new com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation() {
                    public Preview preview(UUID subject, ApprovedInput input, Witness witness) { return owner.preview(subject, input, witness); }
                    public Reservation reserve(String call, UUID subject, ApprovedInput input, Preview preview, Witness witness) {
                        attempts.incrementAndGet(); return owner.reserve(call, subject, input, preview, witness);
                    }
                }, fixture.inbound.providers.decisions(), fixture.activation.write());
                String before = fixture.activation.snapshot();
                if (constraint.equals("pk_ivr_decision")) {
                    assertThatThrownBy(() -> service.authorizeIvrDirectOutbound(request)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                            failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
                    assertThat(attempts).hasValue(1); assertThat(fixture.activation.snapshot()).isEqualTo(before);
                } else {
                    assertThat(service.authorizeIvrDirectOutbound(request).action()).isNull();
                    assertThat(attempts).hasValue(2); oneReservation(fixture);
                    assertThat(fixture.sql("SELECT last_value FROM ivr.pa57_race")).isEqualTo("3");
                    assertThat(fixture.sql("SELECT source_event_id FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'")).isEqualTo(request.command().eventId());
                    assertThat(sqlFailures).hasSize(1);
                }
                assertThat(sqlFailures).filteredOn(failure -> "23505".equals(failure.getSQLState())).singleElement()
                        .isInstanceOfSatisfying(org.postgresql.util.PSQLException.class,
                                failure -> assertThat(failure.getServerErrorMessage().getConstraint()).isEqualTo(constraint));
                if (constraint.equals("uq_ivr_decision_source")) fixture.execute("ALTER TABLE ivr.ivr_decision ADD CONSTRAINT uq_ivr_decision_call_purpose UNIQUE(call_id,purpose)");
                assertThat(fixture.sql("SELECT count(*) FROM pg_class WHERE relname IN ('uq_ivr_decision_call_purpose','uq_ivr_decision_source','uq_usage_reservation_call')")).isEqualTo("3");
            }
        }
    }
}
