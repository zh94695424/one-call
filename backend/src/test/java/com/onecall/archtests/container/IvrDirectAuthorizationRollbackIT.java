package com.onecall.archtests.container;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import com.onecall.core.ivr.internal.inboundresolve.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.transaction.support.*;
import static org.assertj.core.api.Assertions.*;

class IvrDirectAuthorizationRollbackIT {
    private void expected(IvrCallUsageReservation.Denial denial) throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("expected-denial");
            String balances = fixture.sql("SELECT jsonb_agg(to_jsonb(row))::text FROM entitlement_metering.entitlement_balance row");
            var service = fixture.customized(owner -> new IvrCallUsageReservation() {
                public Preview preview(java.util.UUID subject, ApprovedInput input, Witness witness) { return owner.preview(subject, input, witness); }
                public Reservation reserve(String call, java.util.UUID subject, ApprovedInput input, Preview preview, Witness witness) {
                    owner.reserve(call, subject, input, preview, witness);
                    return new Reservation(denial, null, null, 0, null, null, null);
                }
            }, fixture.inbound.providers.decisions(), fixture.activation.write());
            var result = service.authorizeIvrDirectOutbound(request);
            assertThat(result.reasonCode()).isEqualTo(denial.name()); assertThat(result.reservationId()).isNull();
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
            assertThat(fixture.sql("SELECT jsonb_agg(to_jsonb(row))::text FROM entitlement_metering.entitlement_balance row")).isEqualTo(balances);
            assertThat(fixture.sql("SELECT count(*) FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'")).isEqualTo("1");
            assertThat(result.action()).isEqualTo(denial == IvrCallUsageReservation.Denial.NO_AVAILABLE_ENTITLEMENT ? IvrInboundResolveService.Action.GUIDE_PURCHASE : IvrInboundResolveService.Action.REJECT);
            assertThat(result.task()).isNull(); assertThat(result.authorization()).isNull(); assertThat(result.authorizedRecordingSeconds()).isNull(); assertThat(result.authorizationExpiresAt()).isNull();
            assertThat(fixture.sql("SELECT count(*) FROM platform.outbox_event WHERE event_type='IVR_DIRECT_AUTHORIZATION_DECIDED'")).isEqualTo("1");
            assertThat(fixture.sql("SELECT count(*) FROM audit.audit_fact WHERE action_code='IVR_DIRECT_AUTHORIZATION'")).isEqualTo("1");
            assertThat(fixture.sql("SELECT response_snapshot::text FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'")).doesNotContain("ALLOCATION_", "12345645");
        }
    }
    private void sqlFailure(String table, String condition) throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("technical-failure");
            fixture.execute("CREATE FUNCTION public.pa57_fault() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN RAISE EXCEPTION 'private fixture failure'; END $$");
            fixture.execute("CREATE TRIGGER pa57_fault BEFORE INSERT ON " + table + " FOR EACH ROW " + condition + " EXECUTE FUNCTION public.pa57_fault()");
            String before = fixture.activation.snapshot(); var attempts = new AtomicInteger();
            var service = fixture.customized(owner -> new IvrCallUsageReservation() {
                public Preview preview(java.util.UUID subject, ApprovedInput input, Witness witness) { return owner.preview(subject, input, witness); }
                public Reservation reserve(String call, java.util.UUID subject, ApprovedInput input, Preview preview, Witness witness) { attempts.incrementAndGet(); return owner.reserve(call, subject, input, preview, witness); }
            }, fixture.inbound.providers.decisions(), fixture.activation.write());
            assertThatThrownBy(() -> service.authorizeIvrDirectOutbound(request)).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> {
                assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE); assertThat(failure.toString()).doesNotContain("private fixture failure", table);
            });
            assertThat(fixture.activation.snapshot()).isEqualTo(before); assertThat(attempts).hasValue(1);
            assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("0");
        }
    }
    @Test void expectedInsufficientReservationRollsBackAttemptThenFreezesRefusal() throws Exception { expected(IvrCallUsageReservation.Denial.NO_AVAILABLE_ENTITLEMENT); }
    @Test void expectedIntegrityDenialRollsBackAttemptThenFreezesRefusal() throws Exception { expected(IvrCallUsageReservation.Denial.DATA_INTEGRITY); }
    @Test void technicalReservationFailureRollsBackWholeTransaction() throws Exception { sqlFailure("entitlement_metering.usage_reservation", ""); }
    @Test void cipherFailureRollsBackReservationAndDecision() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("cipher-failure"); String before = fixture.activation.callFacts();
            var delegate = fixture.inbound.providers.decisions();
            var cipher = new IvrInboundProviders.DecisionCipher() {
                public IvrInboundProviders.Result<IvrInboundProviders.Envelope> seal(byte[] bytes, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) { return new IvrInboundProviders.Unavailable<>(); }
                public IvrInboundProviders.Result<byte[]> open(IvrInboundProviders.Envelope envelope, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) { return delegate.open(envelope, purpose, dataClass); }
            };
            assertThatThrownBy(() -> fixture.customized(owner -> owner, cipher, fixture.activation.write()).authorizeIvrDirectOutbound(request)).isInstanceOf(IvrInboundResolveException.class);
            assertThat(fixture.activation.callFacts()).isEqualTo(before);
        }
        for (String fault : java.util.List.of("open", "mismatch")) try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("cipher-" + fault); String before = fixture.activation.snapshot(); var delegate = fixture.inbound.providers.decisions();
            var cipher = new IvrInboundProviders.DecisionCipher() {
                public IvrInboundProviders.Result<IvrInboundProviders.Envelope> seal(byte[] bytes, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) { return delegate.seal(bytes, purpose, dataClass); }
                public IvrInboundProviders.Result<byte[]> open(IvrInboundProviders.Envelope envelope, IvrInboundProviders.Purpose purpose, IvrInboundProviders.DataClass dataClass) {
                    var bytes = IvrInboundProviders.required(delegate.open(envelope, purpose, dataClass));
                    if (new String(bytes, java.nio.charset.StandardCharsets.UTF_8).contains("DIRECT_AUTHORIZATION")) {
                        java.util.Arrays.fill(bytes, (byte) 0);
                        if (fault.equals("open")) return new IvrInboundProviders.Unavailable<>();
                    }
                    return new IvrInboundProviders.Available<>(bytes);
                }
            };
            assertThatThrownBy(() -> fixture.customized(owner -> owner, cipher, fixture.activation.write()).authorizeIvrDirectOutbound(request))
                    .isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
            assertThat(fixture.activation.snapshot()).isEqualTo(before);
        }
    }
    @Test void outboxFailureRollsBackBalanceReservationDecisionAndAudit() throws Exception { sqlFailure("platform.outbox_event", "WHEN (NEW.event_type='IVR_DIRECT_AUTHORIZATION_DECIDED')"); }
    @Test void auditFailureRollsBackBalanceReservationDecisionAndOutbox() throws Exception { sqlFailure("audit.audit_fact", "WHEN (NEW.action_code='IVR_DIRECT_AUTHORIZATION')"); }
    @Test void roleRestorationFailurePoisonsWholeTransaction() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("restore-failure"); String before = fixture.activation.callFacts();
            fixture.execute("CREATE FUNCTION public.pa57_fault() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN PERFORM 1/0; RETURN NEW; END $$");
            fixture.execute("CREATE TRIGGER pa57_fault BEFORE INSERT ON entitlement_metering.usage_reservation FOR EACH ROW EXECUTE FUNCTION public.pa57_fault()");
            assertThatThrownBy(() -> fixture.service().authorizeIvrDirectOutbound(request)).isInstanceOf(IvrInboundResolveException.class);
            assertThat(fixture.activation.callFacts()).isEqualTo(before);
            fixture.execute("DROP TRIGGER pa57_fault ON entitlement_metering.usage_reservation");
            assertThat(fixture.service().authorizeIvrDirectOutbound(request).action()).isNull();
        }
    }
    @Test void lostAckAfterCommitReturnsOnlyProvenOriginal() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("lost-ack"); var attempts = new AtomicInteger();
            var lost = new TransactionTemplate() {
                @Override public <Value> Value execute(TransactionCallback<Value> callback) {
                    attempts.incrementAndGet(); fixture.activation.write().execute(callback); throw new TransactionSystemException("lost committed acknowledgement");
                }
            };
            var result = fixture.customized(owner -> owner, fixture.inbound.providers.decisions(), lost).authorizeIvrDirectOutbound(request);
            assertThat(result.action()).isNull(); assertThat(attempts).hasValue(1);
            assertThat(fixture.sql("SELECT id FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'")).isEqualTo(result.decisionId().toString());
        }
    }
    @Test void lostAckBeforeCommitOrFailedProofReturnsUnavailable() throws Exception {
        for (String proof : java.util.List.of("risk", "connection", "source", "hash")) {
            try (var fixture = new IvrDirectAuthorizationFixture()) {
                fixture.start(true); var request = fixture.initial("lost-proof"); var attempts = new AtomicInteger();
                if (proof.equals("source") || proof.equals("hash")) {
                    fixture.execute("CREATE FUNCTION public.pa57_bad_proof() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN "
                            + (proof.equals("source") ? "NEW.source_event_id='different-source';" : "NEW.response_sha256=repeat('0',64);") + " RETURN NEW; END $$");
                    fixture.execute("CREATE TRIGGER pa57_bad_proof BEFORE INSERT ON ivr.ivr_decision FOR EACH ROW WHEN (NEW.purpose='DIRECT_AUTHORIZATION') EXECUTE FUNCTION public.pa57_bad_proof()");
                }
                var lost = new TransactionTemplate() {
                    @Override public <Value> Value execute(TransactionCallback<Value> callback) {
                        attempts.incrementAndGet(); fixture.activation.write().execute(callback);
                        if (proof.equals("risk")) {
                            try { fixture.activation.risk("CONFLICT", true); }
                            catch (Exception failure) { throw new AssertionError(failure); }
                        } else if (proof.equals("connection")) ((com.zaxxer.hikari.HikariDataSource) fixture.activation.source()).close();
                        throw new TransactionSystemException("lost committed acknowledgement");
                    }
                };
                assertThatThrownBy(() -> fixture.customized(owner -> owner, fixture.inbound.providers.decisions(), lost).authorizeIvrDirectOutbound(request))
                        .isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
                assertThat(attempts).hasValue(1);
                assertThat(fixture.sql("SELECT count(*) FROM ivr.ivr_decision WHERE purpose='DIRECT_AUTHORIZATION'")).isEqualTo("1");
                assertThat(fixture.sql("SELECT count(*) FROM entitlement_metering.usage_reservation")).isEqualTo("1");
            }
        }
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.initial("lost-before"); String before = fixture.activation.callFacts(); var attempts = new AtomicInteger();
            var lost = new TransactionTemplate() {
                @Override public <Value> Value execute(TransactionCallback<Value> callback) {
                    attempts.incrementAndGet(); fixture.activation.write().execute(status -> { Value value = callback.doInTransaction(status); status.setRollbackOnly(); return value; });
                    throw new TransactionSystemException("lost uncommitted acknowledgement");
                }
            };
            assertThatThrownBy(() -> fixture.customized(owner -> owner, fixture.inbound.providers.decisions(), lost).authorizeIvrDirectOutbound(request)).isInstanceOf(IvrInboundResolveException.class);
            assertThat(fixture.activation.callFacts()).isEqualTo(before); assertThat(attempts).hasValue(1);
        }
    }
    @Test void readOnlyReplayAndNewEventNeverCreateRecoveryArtifacts() throws Exception {
        try (var fixture = new IvrDirectAuthorizationFixture()) {
            fixture.start(true); var request = fixture.postActivation("read-only-replay"); var first = fixture.service().authorizeIvrDirectOutbound(request); String before = fixture.activation.snapshot();
            assertThat(fixture.service().authorizeIvrDirectOutbound(fixture.change(request, "new-event", "12345645"))).isEqualTo(first);
            assertThat(fixture.activation.snapshot()).isEqualTo(before);
        }
    }
}
