package com.onecall.core.ivr.internal.activationconfirm;

import com.onecall.core.ivr.internal.inboundresolve.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class IvrActivationConfirmServiceTests {
    private String source() throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/activationconfirm/DefaultIvrActivationConfirmService.java")); }
    private void executesScenario(String scenario) {
        UUID subjectId = UUID.randomUUID(), bindingId = UUID.randomUUID(), sessionId = UUID.randomUUID(), callId = UUID.randomUUID();
        String caller = "a".repeat(64), access = "b".repeat(64), call = "call-open";
        var line = new IvrInboundProviders.VerifiedFacts(IvrInboundProviders.CallerObservation.TRUSTED, "1234567890", "MOBILE",
                "18005550100", "node", "PRIMARY", UUID.randomUUID(), call, "1", "prompt");
        var confirmation = new IvrActivationConfirmProviders.VerifiedConfirmation(line, sessionId, subjectId, "1", "c".repeat(64));
        var invocation = new IvrActivationConfirmService.Invocation(call, new IvrActivationConfirmService.Command("event", "policy", "1", "prompt", "c".repeat(64), "ACCEPT"), confirmation, UUID.randomUUID());
        var witness = new IvrInboundResolveRepository.Witness("login", 10, 20);
        var session = new IvrInboundResolveRepository.Session(sessionId, call, subjectId, true, caller,
                IvrInboundResolveSemantics.mask(line.canonicalAccessNumber()), "node", "1", "prompt", "RECEIVED", false);
        var parent = new IvrInboundResolveRepository.Call(callId, call, sessionId, subjectId, caller, session.accessMask(), "node", "1", "ACTIVE", null, null, 1, false);
        var originCommand = new IvrInboundResolveService.Command(call, "INBOUND_RESOLVE", "1", "prompt");
        String originFingerprint = IvrInboundResolveSemantics.fingerprint(originCommand, sessionId, caller, access, subjectId, bindingId, line.entryMode(), "node");
        var stored = new IvrInboundDecisionCodec.Stored(UUID.randomUUID(), call, sessionId, originFingerprint, "GUIDE_ACTIVATION", "ACTIVATION_REQUIRED",
                "{}", "ciphertext", "0".repeat(64), 1, null, java.time.Instant.EPOCH);
        var origin = new IvrInboundResolveService.Decision(UUID.randomUUID(), call, "INBOUND_RESOLVE", scenario.equals("forbidden") ? IvrInboundResolveService.Action.REJECT : IvrInboundResolveService.Action.GUIDE_ACTIVATION,
                IvrInboundResolveService.CallerState.ACTIVE, IvrInboundResolveService.TaskMatch.NONE, "ACTIVATION_REQUIRED", 0,
                java.time.Instant.EPOCH, null, null, null, java.time.Instant.EPOCH, null);
        var identity = new com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.Identity(
                com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.Status.ACTIVE, subjectId, bindingId, null, null);
        var inbound = mock(IvrInboundResolveRepository.class);
        var repository = mock(IvrActivationConfirmRepository.class);
        var subjects = mock(com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.class);
        var activations = mock(com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.class);
        var trial = mock(com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.class);
        var usage = mock(com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.class);
        var codec = mock(IvrInboundDecisionCodec.class);
        var write = mock(org.springframework.transaction.support.TransactionTemplate.class);
        var read = mock(org.springframework.transaction.support.TransactionTemplate.class);
        var status = mock(TransactionStatus.class);
        Object outerSavepoint = new Object(), savepoint = new Object();
        var savepoints = new java.util.concurrent.atomic.AtomicInteger();
        when(status.createSavepoint()).thenAnswer(ignored -> savepoints.getAndIncrement() % 2 == 0 ? outerSavepoint : savepoint);
        var attempts = new java.util.concurrent.atomic.AtomicInteger();
        when(write.execute(any())).thenAnswer(callable -> {
            attempts.incrementAndGet();
            if (scenario.equals("uncommitted")) throw new org.springframework.transaction.TransactionSystemException("private-ack");
            Object result = ((TransactionCallback<?>) callable.getArgument(0)).doInTransaction(status);
            if (scenario.startsWith("ack")) throw new org.springframework.transaction.TransactionSystemException("private-ack");
            return result;
        });
        when(read.execute(any())).thenAnswer(callable -> ((TransactionCallback<?>) callable.getArgument(0)).doInTransaction(status));
        when(inbound.begin(false)).thenReturn(witness);
        when(inbound.begin(true)).thenReturn(witness);
        when(inbound.session(call, true)).thenReturn(Optional.of(session));
        when(inbound.session(call, false)).thenReturn(Optional.of(session));
        when(inbound.call(call, true)).thenReturn(Optional.of(parent));
        when(inbound.call(call, false)).thenReturn(Optional.of(parent));
        when(inbound.decision(call)).thenReturn(Optional.of(stored));
        when(subjects.discover(caller, new com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.Witness("login", 10, 20))).thenReturn(identity);
        when(repository.sessionState(sessionId)).thenReturn(new IvrActivationConfirmRepository.SessionState(null, null, 1, null));
        when(repository.hasOpenCurrentBindingRisk(eq(bindingId), any())).thenReturn(scenario.endsWith("risk"));
        when(codec.open(eq(stored), any())).thenReturn(origin);
        String fingerprint = IvrActivationConfirmSemantics.fingerprint(invocation, subjectId, bindingId, caller, access);
        var confirmed = new IvrInboundDecisionCodec.Stored(UUID.randomUUID(), call, sessionId, scenario.startsWith("changed") || scenario.equals("payload-risk") ? "0".repeat(64) : fingerprint,
                "GUIDE_PURCHASE", "NO_AVAILABLE_ENTITLEMENT", "{}", "ciphertext", "0".repeat(64), 1, null, java.time.Instant.EPOCH);
        var replay = new IvrInboundResolveService.Decision(confirmed.id(), call, "ACTIVATION_NEXT_ACTION", IvrInboundResolveService.Action.GUIDE_PURCHASE,
                IvrInboundResolveService.CallerState.ACTIVE, IvrInboundResolveService.TaskMatch.NONE, "NO_AVAILABLE_ENTITLEMENT", 0,
                java.time.Instant.EPOCH, null, null, null, java.time.Instant.EPOCH, null);
        var frozen = new IvrActivationConfirmRepository.Frozen(confirmed, Set.of("ack-alias", "alias", "changed").contains(scenario) ? "other" : "event");
        var receipt = new IvrActivationConfirmRepository.Receipt(UUID.randomUUID(), 1, scenario.equals("replay") || scenario.equals("changed-replay") ? "REPLAY" : "NEW",
                "ACTIVATION_CONFIRMATION", confirmed.id(), "{}", confirmed.sha256());
        when(repository.begin(eq("event"), anyString())).thenReturn(receipt);
        var persisted = new java.util.concurrent.atomic.AtomicBoolean();
        when(repository.decision(call)).thenAnswer(ignored -> Set.of("replay", "alias", "changed", "changed-replay", "payload-risk").contains(scenario) || persisted.get() ? Optional.of(frozen) : Optional.empty());
        when(codec.openConfirmation(eq(confirmed), any())).thenReturn(replay);
        when(codec.sealConfirmation(any(), any(), anyString())).thenReturn(confirmed);
        doAnswer(ignored -> {
            if (scenario.startsWith("unique") && (scenario.equals("unique-bound") || attempts.get() == 1))
                throw new org.jooq.exception.DataAccessException("private-unique", new org.postgresql.util.PSQLException(
                        new org.postgresql.util.ServerErrorMessage("SERROR\0C23505\0Mduplicate\0nuq_ivr_decision_call_purpose\0\0")));
            if (scenario.startsWith("ack")) persisted.set(true);
            return null;
        }).when(repository).freeze(any(), anyString(), any(), any());
        var head = new com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.LockedActivation(subjectId, null, null, null);
        when(activations.lockServiceActivation(eq(subjectId), any())).thenReturn(head);
        when(activations.recordActivationConfirmation(any(), eq(head), any())).thenReturn(
                new com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.ConfirmationResult(
                        scenario.equals("consent") ? com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.Outcome.CONSENT_REQUIRED
                                : com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation.Outcome.ACCEPTED,
                        UUID.randomUUID(), UUID.randomUUID(), "ACTIVE", 2, UUID.randomUUID()));
        when(trial.issueFirstTrial(any(), any())).thenReturn(new com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial.TrialResult(
                "GRANTED", UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), java.time.Instant.EPOCH));
        when(usage.preview(any(), any(), any())).thenReturn(new com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.Preview(
                com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.Denial.NO_AVAILABLE_ENTITLEMENT, null, 0, java.time.Instant.EPOCH));
        var candidate = new IvrInboundResolveRepository.Candidate(UUID.randomUUID(), "task", bindingId, subjectId, null, null, UUID.randomUUID(),
                caller, "cipher", "***1234", "CONTACT", "PENDING", java.time.Instant.EPOCH.plusSeconds(3600), null, 1);
        if (scenario.equals("attempt")) {
            when(inbound.tasks(caller, false)).thenReturn(List.of(candidate)); when(inbound.tasks(caller, true)).thenReturn(List.of(candidate));
            when(inbound.claim(candidate, parent)).thenReturn(true); when(inbound.link(candidate, parent)).thenReturn(true);
            when(usage.preview(any(), any(), any())).thenReturn(new com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.Preview(
                    com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.Denial.NONE, UUID.randomUUID(), 100, java.time.Instant.EPOCH));
            when(usage.reserve(anyString(), any(), any(), any(), any())).thenReturn(new com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.Reservation(
                    com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.Denial.DATA_INTEGRITY, null, null, 0, null, java.time.Instant.EPOCH, null));
        }
        when(inbound.time()).thenReturn(java.time.Instant.EPOCH);
        if (scenario.equals("identity-risk")) when(inbound.session(call, true)).thenReturn(Optional.of(new IvrInboundResolveRepository.Session(
                sessionId, call, UUID.randomUUID(), true, caller, session.accessMask(), "node", "1", "prompt", "RECEIVED", false)));
        var service = new DefaultIvrActivationConfirmService(write, read, inbound,
                repository, subjects, activations, trial, usage, mock(com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher.class),
                number -> new IvrInboundProviders.Available<>("1234567890".equals(number) ? caller : access),
                () -> new IvrInboundProviders.Available<>(new IvrInboundProviders.ApprovedConfiguration("prompt", "policy", "1", "IVR", null)), codec);
        if (scenario.endsWith("risk") || Set.of("changed", "changed-replay", "unique-bound", "uncommitted", "ack-alias").contains(scenario)) {
            assertThatThrownBy(() -> service.confirmIvrActivation(invocation)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> assertThat(failure.code()).isEqualTo(scenario.endsWith("risk") || scenario.startsWith("changed")
                            ? IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH : IvrInboundResolveException.Code.SERVICE_UNAVAILABLE));
        } else {
            var observed = service.confirmIvrActivation(invocation);
            if (Set.of("replay", "alias", "ack").contains(scenario)) assertThat(observed).isSameAs(replay);
            else assertThat(observed.reasonCode()).isEqualTo(scenario.equals("consent") ? "CONSENT_REQUIRED"
                    : scenario.equals("forbidden") ? "CONFIRMATION_NOT_ALLOWED" : scenario.equals("attempt") ? "DATA_INTEGRITY" : "NO_AVAILABLE_ENTITLEMENT");
            if (scenario.equals("attempt")) assertThat(observed.reservationId()).isNull();
        }
        if (scenario.equals("uncommitted")) { verifyNoInteractions(read, repository, activations, trial, codec); return; }
        var order = inOrder(subjects, repository, codec, activations, trial, status);
        order.verify(subjects, times(2)).discover(caller, new com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity.Witness("login", 10, 20));
        if (scenario.equals("identity-risk")) { verify(repository, never()).hasOpenCurrentBindingRisk(any(), any()); verifyNoInteractions(codec); return; }
        order.verify(repository).hasOpenCurrentBindingRisk(bindingId, witness);
        if (scenario.endsWith("risk")) {
            verify(repository, never()).begin(anyString(), anyString()); verify(codec, never()).openConfirmation(any(), any());
            verify(trial, never()).issueFirstTrial(any(), any()); verify(activations, never()).recordActivationConfirmation(any(), any(), any()); return;
        }
        order.verify(repository).begin("event", fingerprint);
        if (Set.of("replay", "alias", "changed", "changed-replay").contains(scenario)) {
            verify(activations, never()).recordActivationConfirmation(any(), any(), any()); verifyNoInteractions(trial, usage);
            verify(repository, never()).freeze(any(), any(), any(), any());
            if (scenario.equals("alias")) { order.verify(codec).openConfirmation(eq(confirmed), any()); order.verify(repository).complete(receipt, confirmed); }
            if (scenario.equals("replay")) verify(repository, never()).complete(any(), any());
            if (scenario.startsWith("changed")) verify(codec, never()).openConfirmation(any(), any());
        } else if (!scenario.equals("forbidden")) {
            order.verify(activations).recordActivationConfirmation(any(), eq(head), any());
            if (scenario.equals("consent")) { verifyNoInteractions(trial, usage); verify(repository).guide(sessionId, 1); }
            else {
                order.verify(trial).issueFirstTrial(any(), any());
                order.verify(status).createSavepoint();
                order.verify(status).rollbackToSavepoint(savepoint);
                order.verify(status).releaseSavepoint(savepoint);
                order.verify(repository).confirm(sessionId, subjectId, 1);
                if (!scenario.startsWith("unique")) verify(status, never()).rollbackToSavepoint(outerSavepoint);
            }
        }
        if (!Set.of("replay", "alias", "changed", "changed-replay", "unique-bound").contains(scenario)) {
            order.verify(codec).sealConfirmation(any(), any(), eq(fingerprint));
            order.verify(repository).freeze(confirmed, "event", line.serviceId(), invocation.traceId());
            order.verify(repository).complete(receipt, confirmed);
        }
        assertThat(attempts.get()).isEqualTo(scenario.startsWith("unique") ? 2 : 1);
        if (scenario.startsWith("unique")) verify(status, times(scenario.equals("unique-bound") ? 2 : 1)).setRollbackOnly();
        if (scenario.startsWith("ack")) { verify(read).execute(any()); verify(inbound).begin(true); verify(activations, times(1)).recordActivationConfirmation(any(), any(), any()); }
        if (scenario.equals("attempt")) {
            var attemptOrder = inOrder(inbound, usage, status, repository);
            attemptOrder.verify(inbound).claim(candidate, parent); attemptOrder.verify(inbound).link(candidate, parent);
            attemptOrder.verify(usage).reserve(eq(call), eq(subjectId), any(), any(), any());
            attemptOrder.verify(status).rollbackToSavepoint(savepoint); attemptOrder.verify(repository).confirm(sessionId, subjectId, 1);
            verify(trial, times(1)).issueFirstTrial(any(), any()); verify(inbound, never()).appendClaim(any(), any(), any());
        }
    }
    @Test void replaysEventAndNewEventBeforeEveryMutableEffect() throws Exception {
        for (String scenario : List.of("risk", "payload-risk", "replay", "alias")) executesScenario(scenario);
        String source = source(); assertThat(source.indexOf("repository.hasOpenCurrentBindingRisk(")).isLessThan(source.indexOf("repository.begin("));
        assertThat(source.indexOf("if (frozen.isPresent())")).isLessThan(source.indexOf("activations.recordActivationConfirmation("));
        String replay = source.substring(source.indexOf("if (frozen.isPresent())"), source.indexOf("if (\"CONFIRMED\".equals"));
        assertThat(replay).contains("repository.complete(", "return replay;").doesNotContain("issueFirstTrial", "freeze(", "inputs.current");
    }
    @Test void rejectsChangedEventPayloadAndCurrentIdentity() throws Exception {
        for (String scenario : List.of("changed", "changed-replay", "identity-risk", "payload-risk")) executesScenario(scenario);
        String source = source(); assertThat(source).contains("fingerprint.equals(stored.fingerprint())", "fingerprint.equals(frozen.get().stored().fingerprint())", "verifyParents(", "subject.status() != IvrSubjectIdentity.Status.ACTIVE");
        assertThat(source.indexOf("verifyParents(")).isLessThan(source.indexOf("repository.hasOpenCurrentBindingRisk("));
        assertThat(source.indexOf("repository.hasOpenCurrentBindingRisk(")).isLessThan(source.indexOf("codec.openConfirmation("));
    }
    @Test void requiresOriginalGuidanceAndCurrentContent() throws Exception {
        executesScenario("forbidden"); executesScenario("consent");
        assertThat(source()).contains("origin.action() != Action.GUIDE_ACTIVATION", "\"RECEIVED\".equals(session.status())", "Outcome.CONSENT_REQUIRED", "repository.guide(", "\"CONFIRMATION_NOT_ALLOWED\"").doesNotContain("findOrCreate(");
        assertThatThrownBy(() -> IvrActivationConfirmSemantics.validate(null)).isInstanceOf(com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.class);
    }
    @Test void commitsConfirmationActivationTrialAndDecisionAtomically() throws Exception {
        executesScenario("accepted");
        String source = source(); var tokens = List.of("activations.recordActivationConfirmation(", "trial.issueFirstTrial(", "Object savepoint = status.createSavepoint()", "repository.confirm(", "codec.sealConfirmation(", "repository.freeze(", "repository.complete(receipt, stored)");
        int previous = -1; for (String token : tokens) { int offset = source.indexOf(token); assertThat(offset).as(token).isGreaterThan(previous); previous = offset; }
        assertThat(source).contains("write.execute(", "finally { inbound.restore(witness); }");
    }
    @Test void retainsActivationTrialAcrossExpectedAttemptDenial() throws Exception {
        executesScenario("attempt");
        String selector = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/inboundresolve/IvrCallActionSelector.java"));
        assertThat(selector).contains("Mode.POST_ACTIVATION", "attemptSavepoint", "status.rollbackToSavepoint(savepoint)", "reservation = null;").doesNotContain("catch (RuntimeException", "recordActivationConfirmation", "issueFirstTrial");
        assertThat(source()).contains("IvrCallActionSelector.Mode.POST_ACTIVATION", "repository.confirm(session.id()");
    }
    @Test void boundsUniqueRestartAndUncertainCommitRecovery() throws Exception {
        for (String scenario : List.of("unique", "unique-bound", "ack", "ack-alias", "uncommitted")) executesScenario(scenario);
        String source = source(); assertThat(source).contains("attempt < 2", "attempt == 0", "\"23505\".equals(sql.getSQLState())", "getConstraint", "catch (TransactionException uncertain)", "completed.get() == null", "read.execute(", "invocation.command().eventId().equals(frozen.sourceEventId())");
        String read = source.substring(source.indexOf("if (readOnly)"), source.indexOf("var discovered ="));
        assertThat(read).doesNotContain("repository.begin(", "repository.complete(", "issueFirstTrial(", "repository.freeze(");
    }
}
