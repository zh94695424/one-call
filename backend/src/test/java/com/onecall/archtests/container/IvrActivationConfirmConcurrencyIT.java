package com.onecall.archtests.container;

import com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmService;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.JooqIvrInboundResolveRepository;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.Decision;
import java.sql.Connection;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.one;
import static org.assertj.core.api.Assertions.*;

class IvrActivationConfirmConcurrencyIT {
    private List<Object> race(IvrActivationConfirmFixture fixture, IvrActivationConfirmService.Invocation first,
            IvrActivationConfirmService.Invocation second) throws Exception {
        try (var executor = Executors.newFixedThreadPool(2)) {
            var ready = new CountDownLatch(2);
            var start = new CountDownLatch(1);
            var futures = List.of(first, second).stream().map(request -> executor.submit(() -> {
                ready.countDown(); start.await();
                try { return (Object) fixture.service().confirmIvrActivation(request); }
                catch (IvrInboundResolveException failure) { return failure; }
            })).toList();
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue(); start.countDown();
            return List.of(futures.getFirst().get(10, TimeUnit.SECONDS), futures.getLast().get(10, TimeUnit.SECONDS));
        }
    }
    private Object waiting(IvrActivationConfirmFixture fixture, Connection holder,
            IvrActivationConfirmService.Invocation request) throws Exception {
        return waiting(fixture,holder,request,()->{});
    }
    private interface BeforeRelease { void run() throws Exception; }
    private Object waiting(IvrActivationConfirmFixture fixture, Connection holder,
            IvrActivationConfirmService.Invocation request, BeforeRelease beforeRelease) throws Exception {
        try (var executor = Executors.newSingleThreadExecutor()) {
            var started = new CountDownLatch(1);
            var result = executor.submit(() -> {
                started.countDown();
                try { return (Object) fixture.service().confirmIvrActivation(request); }
                catch (IvrInboundResolveException failure) { return failure; }
            });
            assertThat(started.await(2, TimeUnit.SECONDS)).isTrue();
            boolean observed = false;
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            try (var observer = fixture.inbound.database.admin()) {
                while (System.nanoTime() < deadline && !result.isDone()) {
                    observed = "true".equals(one(observer, "SELECT EXISTS(SELECT 1 FROM pg_locks l JOIN pg_stat_activity a ON a.pid=l.pid WHERE a.usename='" + fixture.inbound.login + "' AND NOT l.granted)::text"));
                    if (observed) break;
                    Thread.onSpinWait();
                }
                assertThat(observed).as("native PostgreSQL waiter before release").isTrue();
                if (request.callId().equals("resample")) {
                    long expiryDeadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(220);
                    while (!"true".equals(one(observer, "SELECT (expires_at<=clock_timestamp())::text FROM ivr.outbound_call_task"))) {
                        if (System.nanoTime() > expiryDeadline) throw new AssertionError("database expiry not observed within lock budget");
                        Thread.onSpinWait();
                    }
                }
                beforeRelease.run();holder.commit();
                return result.get(5, TimeUnit.SECONDS);
            } finally { holder.rollback(); }
        }
    }
    private void lock(Connection connection, String key) throws Exception {
        connection.setAutoCommit(false);
        execute(connection, "SELECT pg_advisory_xact_lock(hashtextextended(?,0))", key);
    }
    private Decision confirmationFirst(IvrActivationConfirmFixture fixture, com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmService.Invocation request,
            List<String> keys, String sql, Object... arguments) throws Exception {
        try(var executor=Executors.newFixedThreadPool(2)){
            var reached=new CountDownLatch(1);var release=new CountDownLatch(1);var writerPid=new java.util.concurrent.atomic.AtomicInteger();
            var service=fixture.customized(repository->IvrInboundResolveFixture.intercept(repository,(method,parameters)->{
                if(method.getName().equals("restore")){
                    reached.countDown();try{if(!release.await(5,TimeUnit.SECONDS))throw new AssertionError("confirmation release missing");}
                    catch(InterruptedException failure){Thread.currentThread().interrupt();throw new AssertionError(failure);}
                }
                return IvrInboundResolveFixture.PASS;
            }),repository->repository,owner->owner,fixture.inbound.providers.decisions(),fixture.write());
            var confirmation=executor.submit(()->service.confirmIvrActivation(request));assertThat(reached.await(5,TimeUnit.SECONDS)).isTrue();
            var writer=executor.submit(()->{
                try(var connection=fixture.inbound.database.admin()){
                    writerPid.set(Integer.parseInt(one(connection,"SELECT pg_backend_pid()::text")));
                    for(String key:keys)lock(connection,key);
                    execute(connection,sql,arguments);connection.commit();return true;
                }
            });
            try(var observer=fixture.inbound.database.admin()){
                boolean observed=false;long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(2);
                while(System.nanoTime()<deadline&&!writer.isDone()){
                    observed="true".equals(one(observer,"SELECT EXISTS(SELECT 1 FROM pg_locks WHERE pid="+writerPid.get()+" AND NOT granted)::text"));
                    if(observed)break;Thread.onSpinWait();
                }
                assertThat(observed).as("lifecycle writer waits for confirmation transaction").isTrue();
            }finally{release.countDown();}
            var result=confirmation.get(5,TimeUnit.SECONDS);assertThat(writer.get(5,TimeUnit.SECONDS)).isTrue();return result;
        }
    }
    private void riskAfterConfirmation(String risk) throws Exception {
        try (var fixture = new IvrActivationConfirmFixture(); var executor = Executors.newFixedThreadPool(2)) {
            fixture.start(false); var request = fixture.original("confirmation-first");
            var committed = new CountDownLatch(1); var release = new CountDownLatch(1);
            var service = fixture.customized(repository -> IvrInboundResolveFixture.intercept(repository, (method, arguments) -> {
                if (method.getName().equals("restore")) {
                    committed.countDown();
                    try { if (!release.await(5, TimeUnit.SECONDS)) throw new AssertionError("confirmation release missing"); }
                    catch (InterruptedException failure) { Thread.currentThread().interrupt(); throw new AssertionError(failure); }
                }
                return IvrInboundResolveFixture.PASS;
            }), repository -> repository, owner -> owner, fixture.inbound.providers.decisions(), fixture.write());
            var confirmation = executor.submit(() -> service.confirmIvrActivation(request));
            assertThat(committed.await(5, TimeUnit.SECONDS)).isTrue();
            var writer = executor.submit(() -> {
                try (var connection = fixture.inbound.database.admin()) {
                    lock(connection, "subject_number.number:" + fixture.inbound.hmac(fixture.inbound.caller));
                    lock(connection, "subject_number.subject:" + fixture.inbound.subject);
                    execute(connection, "INSERT INTO subject_number.subject_risk_state(id,caller_number_binding_id,risk_type,state,source,observed_at) VALUES (?,?,?,'OPEN','OPERATIONS',clock_timestamp())", java.util.UUID.randomUUID(), fixture.inbound.binding, risk);
                    connection.commit(); return true;
                }
            });
            try (var observer = fixture.inbound.database.admin()) {
                boolean observed = false; long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
                while (System.nanoTime() < deadline && !writer.isDone()) {
                    observed = "true".equals(one(observer, "SELECT EXISTS(SELECT 1 FROM pg_locks WHERE locktype='advisory' AND NOT granted)::text"));
                    if (observed) break; Thread.onSpinWait();
                }
                assertThat(observed).isTrue();
            } finally { release.countDown(); }
            var result = confirmation.get(5, TimeUnit.SECONDS); assertThat(writer.get(5, TimeUnit.SECONDS)).isTrue(); fixture.assertAccepted();
            String before = fixture.snapshot();
            assertThatThrownBy(() -> fixture.service().confirmIvrActivation(request)).isInstanceOf(IvrInboundResolveException.class);
            assertThat(fixture.snapshot()).isEqualTo(before);
            fixture.risk(risk, false); assertThat(fixture.service().confirmIvrActivation(request)).isEqualTo(result);
        }
    }
    @Test void serializesSameCallAndEventToOneConfirmation() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("same-event");
            var results = race(fixture, request, request);
            assertThat(results).allMatch(Decision.class::isInstance); assertThat(results.getFirst()).isEqualTo(results.getLast());
            fixture.assertAccepted();
        }
    }
    @Test void serializesNewEventReplayAndRejectsChangedSemantics() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("new-event");
            var results = race(fixture, request, fixture.event(request, "second-event"));
            assertThat(results).allMatch(Decision.class::isInstance); assertThat(results.getFirst()).isEqualTo(results.getLast());
            fixture.assertAccepted();
            var command = request.command();
            var changed = new IvrActivationConfirmService.Invocation(request.callId(), new IvrActivationConfirmService.Command(command.eventId(), "changed", command.policyVersion(), command.promptVersion(), command.contentSha256(), command.decision()), request.confirmation(), request.traceId());
            String before = fixture.snapshot();
            assertThatThrownBy(() -> fixture.service().confirmIvrActivation(changed)).isInstanceOf(IvrInboundResolveException.class);
            assertThat(fixture.snapshot()).isEqualTo(before);
        }
    }
    @Test void conflictsSameEventAcrossDifferentCalls() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var first = fixture.original("event-a"); var second = fixture.captured("event-b", false);
            var results = race(fixture, first, fixture.event(second, first.command().eventId()));
            assertThat(results.stream().filter(Decision.class::isInstance)).hasSize(1);
            assertThat(results.stream().filter(IvrInboundResolveException.class::isInstance)).hasSize(1);
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM platform.idempotency_record WHERE scope='IVR_CONFIRM'")).isEqualTo("1");
        }
    }
    @Test void allowsOnlyOneCallToClaimOneTask() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(true); fixture.inbound.task(); var first = fixture.original("task-a"); var second = fixture.captured("task-b", false);
            race(fixture, first, second);
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("1");
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM ivr.outbound_call_task WHERE status='CLAIMED'")).isEqualTo("1");
        }
    }
    @Test void serializesConfirmationAgainstTaskCancelAndReplace() throws Exception {
        for (String terminal : List.of("CANCELLED", "REPLACED")) for (boolean cancelFirst : List.of(true, false)) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(true); fixture.inbound.task(); var request = fixture.original("cancel");
            if (cancelFirst) try (var connection = fixture.inbound.database.admin()) {
                connection.setAutoCommit(false); execute(connection, "SELECT id FROM ivr.outbound_call_task FOR UPDATE");
                execute(connection, "UPDATE ivr.outbound_call_task SET status=?,reason_code=?,terminal_at=clock_timestamp(),updated_at=clock_timestamp(),revision=revision+1 WHERE status='PENDING'", terminal, "TASK_" + terminal);
                assertThat(waiting(fixture, connection, request)).isInstanceOf(Decision.class);
                assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
            } else {
                confirmationFirst(fixture,request,List.of("ivr.caller:"+fixture.inbound.hmac(fixture.inbound.caller),"subject_number.number:"+fixture.inbound.hmac(fixture.inbound.caller),"subject_number.subject:"+fixture.inbound.subject),
                        "UPDATE ivr.outbound_call_task SET status=?,reason_code=?,terminal_at=clock_timestamp(),updated_at=clock_timestamp(),revision=revision+1 WHERE status='PENDING'",terminal,"TASK_"+terminal);
                assertThat(fixture.inbound.scalar("SELECT status FROM ivr.outbound_call_task")).isEqualTo("CLAIMED");
            }
        }
    }
    @Test void observesBothSuspensionSerialOrders() throws Exception {
        for (boolean writerFirst : List.of(true, false)) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("suspend");
            if (writerFirst) {
                fixture.inbound.activate("INACTIVE", false);
                try (var connection = fixture.inbound.database.admin()) {
                    lock(connection, "subject_number.subject:" + fixture.inbound.subject);
                    execute(connection, "UPDATE activation_consent.service_activation SET status='SUSPENDED',revision=revision+1,updated_at=clock_timestamp()");
                    assertThat(((Decision) waiting(fixture, connection, request)).reasonCode()).isEqualTo("ACTIVATION_SUSPENDED");
                }
            } else {
                var result = fixture.service().confirmIvrActivation(request);
                try (var connection = fixture.inbound.database.admin()) { execute(connection, "UPDATE activation_consent.service_activation SET status='SUSPENDED',revision=revision+1,updated_at=clock_timestamp()"); }
                assertThat(fixture.service().confirmIvrActivation(request)).isEqualTo(result);
            }
        }
    }
    @Test void observesBothBindingRevocationAndRebindOrders() throws Exception {
        for (String risk : List.of("RECYCLED", "CONFLICT", "MANUAL_REVIEW")) riskAfterConfirmation(risk);
        for (boolean rebind : List.of(true, false)) for (boolean writerFirst : List.of(true, false)) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("binding-order");
            if (!writerFirst) fixture.service().confirmIvrActivation(request);
            try (var connection = fixture.inbound.database.admin()) {
                lock(connection, "subject_number.number:" + fixture.inbound.hmac(fixture.inbound.caller));
                execute(connection, "UPDATE subject_number.caller_number_binding SET status=?,revision=revision+1 WHERE id=?", rebind ? "RETIRED" : "DISABLED", fixture.inbound.binding);
                if (rebind) {
                    var replacement = java.util.UUID.randomUUID();
                    execute(connection, "INSERT INTO subject_number.business_subject(id,source) VALUES (?,'IVR')", replacement);
                    execute(connection, "INSERT INTO subject_number.caller_number_binding(id,subject_id,number_type,number_ciphertext,number_hmac,number_masked,status,verified_at) VALUES (?,?,'MOBILE',?,?,'123***78','ACTIVE',clock_timestamp())", java.util.UUID.randomUUID(), replacement, fixture.inbound.ciphertext(fixture.inbound.caller), fixture.inbound.hmac(fixture.inbound.caller));
                }
                assertThat(waiting(fixture, connection, request)).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
            }
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.trial_grant")).isEqualTo(writerFirst ? "0" : "1");
        }
        for (String risk : List.of("RECYCLED", "CONFLICT", "MANUAL_REVIEW")) for (boolean open : List.of(true, false))
            try (var fixture = new IvrActivationConfirmFixture()) {
                fixture.start(false); var request = fixture.original("risk-order");
                Decision frozen=open?null:fixture.service().confirmIvrActivation(request);
                if (!open) fixture.risk(risk, true);
                try (var connection = fixture.inbound.database.admin()) {
                    lock(connection, "subject_number.number:" + fixture.inbound.hmac(fixture.inbound.caller));
                    lock(connection,"subject_number.subject:"+fixture.inbound.subject);
                    if (open) execute(connection, "INSERT INTO subject_number.subject_risk_state(id,caller_number_binding_id,risk_type,state,source,observed_at) VALUES (?,?,?,'OPEN','OPERATIONS',clock_timestamp())", java.util.UUID.randomUUID(), fixture.inbound.binding, risk);
                    else execute(connection, "UPDATE subject_number.subject_risk_state SET state='CLEARED',cleared_at=clock_timestamp(),revision=revision+1 WHERE state='OPEN'");
                    Object result = waiting(fixture, connection, request);
                    if (open) assertThat(result).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
                    else assertThat(result).isEqualTo(frozen);
                }
                if (open) {
                    fixture.risk(risk, false); var result = fixture.service().confirmIvrActivation(request);
                    fixture.risk(risk, true); String before = fixture.snapshot();
                    assertThatThrownBy(() -> fixture.service().confirmIvrActivation(request)).isInstanceOf(IvrInboundResolveException.class);
                    assertThat(fixture.snapshot()).isEqualTo(before); fixture.risk(risk, false);
                    assertThat(fixture.service().confirmIvrActivation(request)).isEqualTo(result);
                }
            }
    }
    @Test void observesBothOrganizationMembershipAndAccountRevocationOrders() throws Exception {
        for (String kind : List.of("account", "membership", "organization")) for (boolean writerFirst : List.of(true, false)) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(kind.equals("account"), !kind.equals("account")); fixture.inbound.task(); var request = fixture.original("authority-order");
            String namespace = kind.equals("account") ? "customer_iam.account:" + fixture.inbound.account
                    : kind.equals("membership") ? "organization_access.membership:" + fixture.inbound.workspace + ":" + fixture.inbound.account : "organization_access.organization:" + fixture.inbound.workspace;
            String sql = kind.equals("account") ? "UPDATE customer_iam.customer_account SET status='DISABLED',revision=revision+1 WHERE id=?"
                    : kind.equals("membership") ? "UPDATE organization_access.organization_membership SET status='REVOKED',revision=revision+1 WHERE organization_id=?"
                    : "UPDATE organization_access.organization SET status='DISABLED',revision=revision+1 WHERE id=?";
            Object identity = kind.equals("account") ? fixture.inbound.account : fixture.inbound.workspace;
            if (writerFirst) try (var connection = fixture.inbound.database.admin()) {
                lock(connection, namespace); execute(connection, sql, identity);
                assertThat(((Decision) waiting(fixture, connection, request)).reasonCode()).isEqualTo(kind.equals("account") ? "ACCOUNT_DISABLED" : kind.equals("membership") ? "WORKSPACE_ACCESS_REVOKED" : "ORGANIZATION_INACTIVE");
                assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
            } else {
                var result = confirmationFirst(fixture,request,List.of(namespace),sql,identity);
                String before = fixture.snapshot();
                assertThat(fixture.service().confirmIvrActivation(request)).isEqualTo(result);
                assertThat(fixture.snapshot()).isEqualTo(before);
            }
        }
    }
    @Test void resamplesExpiryAndBalanceAfterLockWaits() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(true); var request = fixture.original("balance-wait"); fixture.inbound.task();
            fixture.write().execute(status -> {
                var repository = new JooqIvrInboundResolveRepository(fixture.source(), fixture.dsl(), fixture.inbound.login); var witness = repository.begin(false);
                try {
                    fixture.inbound.context.getBean(com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.class).issueFirstTrial(
                            new com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.TrialCommand(fixture.inbound.subject, fixture.policy, "preissued", "a".repeat(64)),
                            new com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.Witness(witness.login(), witness.pid(), witness.transactionId()));
                    return null;
                } finally { repository.restore(witness); }
            });
            try (var connection = fixture.inbound.database.admin()) {
                connection.setAutoCommit(false);
                execute(connection, "UPDATE entitlement_metering.entitlement_balance SET consumed_units=granted_units,status='EXHAUSTED',revision=revision+1,updated_at=clock_timestamp()");
                var result = (Decision) waiting(fixture, connection, request);
                assertThat(result.reservationId()).isNull();assertThat(result.availableRecordingSeconds()).isZero();
                assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
                assertThat(fixture.inbound.scalar("SELECT status FROM ivr.outbound_call_task")).isEqualTo("PENDING");fixture.assertAccepted();
            }
        }
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(true); var request = fixture.original("resample");
            try (var connection = fixture.inbound.database.admin()) {
                lock(connection, "ivr.caller:" + fixture.inbound.hmac(fixture.inbound.caller));
                fixture.inbound.task(180L);
                assertThat(((Decision) waiting(fixture, connection, request)).reasonCode()).isEqualTo("TASK_EXPIRED");
                assertThat(fixture.inbound.scalar("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
            }
        }
    }
    @Test void recoversNamedConsentActivationDecisionAndTrialUniqueLosers() throws Exception {
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false);var request=fixture.original("trial-subject-unique");
            try(var holder=fixture.inbound.database.admin()){
                holder.setAutoCommit(false);execute(holder,"LOCK TABLE entitlement_metering.entitlement_grant IN ACCESS EXCLUSIVE MODE");
                var result=waiting(fixture,holder,request,()->execute(holder,"""
                        WITH issued AS (
                          INSERT INTO entitlement_metering.entitlement_grant(id,subject_id,source_type,source_ref_id,entitlement_type,granted_units,valid_from,expires_at,snapshot,snapshot_sha256,granted_at)
                          SELECT gen_random_uuid(),?,'TRIAL',id,'RECORDING_SECONDS',granted_seconds,statement_timestamp(),statement_timestamp()+valid_days*interval '1 day',snapshot,snapshot_sha256,statement_timestamp()
                          FROM entitlement_metering.trial_policy_version WHERE id=? RETURNING *
                        ), original AS (
                          INSERT INTO entitlement_metering.trial_grant(id,subject_id,campaign_key,trial_policy_version_id,entitlement_grant_id,source_action_domain,source_action_event_id,request_fingerprint,granted_at,expires_at)
                          SELECT gen_random_uuid(),subject_id,'FIRST-TRIAL',source_ref_id,id,'ACTIVATION','native-winner',?,granted_at,expires_at FROM issued RETURNING *
                        ) INSERT INTO entitlement_metering.entitlement_balance(id,grant_id,granted_units)
                          SELECT gen_random_uuid(),issued.id,issued.granted_units FROM issued JOIN original ON original.entitlement_grant_id=issued.id
                        """,fixture.inbound.subject,fixture.policy,"a".repeat(64)));
                assertThat(result).isInstanceOf(Decision.class);fixture.assertAccepted();
                Throwable cause=fixture.inbound.repositoryFailure.get();assertThat(cause).isNotNull();
                while(!(cause instanceof org.postgresql.util.PSQLException)&&cause.getCause()!=null)cause=cause.getCause();
                assertThat(cause).isInstanceOfSatisfying(org.postgresql.util.PSQLException.class,sql->{assertThat(sql.getSQLState()).isEqualTo("23505");assertThat(sql.getServerErrorMessage().getConstraint()).isEqualTo("uq_trial_grant_subject");});
            }
        }
        for (String scenario : List.of("activation_consent.consent_record", "activation_consent.service_activation", "activation_consent.service_activation_transition", "activation_consent.service_activation_transition:action", "entitlement_metering.trial_grant", "ivr.ivr_decision")) try (var fixture = new IvrActivationConfirmFixture()) {
            String table = scenario.split(":")[0];
            fixture.start(false); var request = fixture.original("forced-unique");
            var otherSubject = java.util.UUID.randomUUID();
            try (var connection = fixture.inbound.database.admin()) { execute(connection, "INSERT INTO subject_number.business_subject(id,source) VALUES (?,'IVR')", otherSubject); }
            List<String> columns = new java.util.ArrayList<>();
            try (var connection = fixture.inbound.database.admin(); var statement = connection.prepareStatement("SELECT column_name FROM information_schema.columns WHERE table_schema=? AND table_name=? ORDER BY ordinal_position")) {
                statement.setString(1, table.split("\\.")[0]); statement.setString(2, table.split("\\.")[1]);
                try (var rows = statement.executeQuery()) { while (rows.next()) columns.add(rows.getString(1)); }
            }
            String insert = "INSERT INTO " + table + " (" + String.join(",", columns) + ") SELECT "
                    + String.join(",", columns.stream().map(column -> column.equals("id") ? "pg_catalog.gen_random_uuid()"
                            : scenario.endsWith(":action") && (column.equals("from_revision") || column.equals("to_revision")) ? column + "+1"
                            : column.equals("status_event_id") || table.endsWith("transition") && !scenario.endsWith(":action") && column.equals("source_action_event_id") ? "pg_catalog.gen_random_uuid()::text" : column).toList())
                    + " FROM " + table + (table.equals("ivr.ivr_decision") ? " WHERE purpose='ACTIVATION_NEXT_ACTION'" : "");
            var attempts = new java.util.concurrent.atomic.AtomicInteger();
            var service = fixture.customized(repository -> repository, delegate -> com.onecall.archtests.container.IvrActivationConfirmFixture.intercept(
                    com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmRepository.class, delegate, (method, arguments) -> {
                        if (method.getName().equals("freeze") && attempts.getAndIncrement() == 0) {
                            if (table.equals("ivr.ivr_decision")) delegate.freeze((com.onecall.core.ivr.internal.inboundresolve.IvrInboundDecisionCodec.Stored) arguments[0], (String) arguments[1], (java.util.UUID) arguments[2], (java.util.UUID) arguments[3]);
                            else fixture.dsl().execute("SET LOCAL ROLE " + (table.startsWith("activation_consent") ? "activation_consent_role" : "entitlement_metering_role"));
                            try {
                                if (table.equals("entitlement_metering.trial_grant")) fixture.dsl().fetch("SELECT * FROM entitlement_metering.issue_first_trial(?,'FIRST-TRIAL',?,'IVR_CONFIRM',?,?)", otherSubject, fixture.policy, request.command().eventId(), "a".repeat(64));
                                else fixture.dsl().execute(insert);
                            } catch (org.jooq.exception.DataAccessException failure) {
                                Throwable cause = failure; while (!(cause instanceof org.postgresql.util.PSQLException) && cause.getCause() != null) cause = cause.getCause();
                                assertThat(cause).isInstanceOfSatisfying(org.postgresql.util.PSQLException.class, sql -> {
                                    assertThat(sql.getSQLState()).isEqualTo("23505");
                                    assertThat(sql.getServerErrorMessage().getConstraint()).isEqualTo(table.endsWith("consent_record") ? "uq_consent_event"
                                            : table.endsWith("service_activation") ? "uq_service_activation_subject"
                                            : table.endsWith("transition") ? scenario.endsWith(":action") ? "uq_activation_transition_action" : "uq_activation_transition_revision"
                                            : table.endsWith("trial_grant") ? "uq_trial_grant_source" : "uq_ivr_decision_call_purpose");
                                });
                                throw failure;
                            }
                            throw new AssertionError("native unique constraint was not enforced");
                        }
                        return IvrInboundResolveFixture.PASS;
                    }), owner -> owner, fixture.inbound.providers.decisions(), fixture.write());
            assertThat(service.confirmIvrActivation(request).purpose()).isEqualTo("ACTIVATION_NEXT_ACTION");
            assertThat(attempts.get()).isEqualTo(2); fixture.assertAccepted();
        }
        for (String state : List.of("23505", "23503", "23514")) try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false);var request=fixture.original("unrelated-constraint");String before=fixture.snapshot();var attempts=new java.util.concurrent.atomic.AtomicInteger();
            var service=fixture.customized(repository->repository,delegate->IvrActivationConfirmFixture.intercept(com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmRepository.class,delegate,(method,arguments)->{
                if(method.getName().equals("freeze")){
                    attempts.incrementAndGet();fixture.dsl().execute("SET LOCAL ROLE activation_consent_role");
                    try {
                        if (state.equals("23505")) fixture.dsl().execute("INSERT INTO activation_consent.consent_record SELECT * FROM activation_consent.consent_record");
                        else fixture.dsl().execute("INSERT INTO activation_consent.service_activation(id,subject_id,status) VALUES (?,?,?)", java.util.UUID.randomUUID(), java.util.UUID.randomUUID(), state.equals("23514") ? "INVALID" : "INACTIVE");
                    } catch (org.jooq.exception.DataAccessException failure) {
                        Throwable cause = failure; while (!(cause instanceof org.postgresql.util.PSQLException) && cause.getCause() != null) cause = cause.getCause();
                        assertThat(cause).isInstanceOfSatisfying(org.postgresql.util.PSQLException.class, sql -> assertThat(sql.getSQLState()).isEqualTo(state));
                        throw failure;
                    }
                    throw new AssertionError("native noneligible constraint violation required");
                }
                return IvrInboundResolveFixture.PASS;
            }),owner->owner,fixture.inbound.providers.decisions(),fixture.write());
            assertThatThrownBy(()->service.confirmIvrActivation(request)).isInstanceOfSatisfying(IvrInboundResolveException.class,failure->assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
            assertThat(attempts.get()).isEqualTo(1);assertThat(fixture.snapshot()).isEqualTo(before);
        }
        try (var fixture = new IvrActivationConfirmFixture()) {
            fixture.start(false); var request = fixture.original("unique");
            var results = race(fixture, request, request);
            assertThat(results).allMatch(Decision.class::isInstance); fixture.assertAccepted();
            assertThat(fixture.inbound.scalar("SELECT count(*) FROM ivr.ivr_decision WHERE purpose='ACTIVATION_NEXT_ACTION'")).isEqualTo("1");
            assertThat(fixture.inbound.scalar("SELECT (g.source_ref_id=t.trial_policy_version_id AND g.source_ref_id<>t.id)::text FROM entitlement_metering.trial_grant t JOIN entitlement_metering.entitlement_grant g ON g.id=t.entitlement_grant_id")).isEqualTo("true");
        }
    }
}
