package com.onecall.core.ivr.internal.directauthorization;

import com.onecall.archtests.support.TrustedIvrTestProviders;
import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmRepository;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.*;
import org.springframework.transaction.support.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class IvrDirectAuthorizationServiceTests {
    private static final class Rig {
        final IvrInboundResolveRepository inbound = mock(IvrInboundResolveRepository.class);
        final IvrActivationConfirmRepository confirmations = mock(IvrActivationConfirmRepository.class);
        final IvrDirectAuthorizationRepository repository = mock(IvrDirectAuthorizationRepository.class);
        final IvrSubjectIdentity subjects = mock(IvrSubjectIdentity.class);
        final IvrCallUsageReservation usage = mock(IvrCallUsageReservation.class);
        final IvrInboundProviders.ApprovedInputs inputs = mock(IvrInboundProviders.ApprovedInputs.class);
        final TrustedIvrTestProviders providers = new TrustedIvrTestProviders();
        final IvrInboundDecisionCodec codec = new IvrInboundDecisionCodec(providers.decisions());
        final TransactionTemplate write = mock(TransactionTemplate.class), read = mock(TransactionTemplate.class);
        final TransactionStatus status = mock(TransactionStatus.class);
        final UUID sessionId = UUID.randomUUID(), subjectId = UUID.randomUUID(), bindingId = UUID.randomUUID(), balanceId = UUID.randomUUID();
        final IvrInboundResolveRepository.Witness witness = new IvrInboundResolveRepository.Witness("login", 1, 2);
        final Instant now = Instant.parse("2026-12-30T00:00:00Z");
        final String caller = IvrInboundProviders.required(providers.numbers().hmac("12345678"));
        final String access = IvrInboundProviders.required(providers.numbers().hmac("87654321"));
        final IvrInboundProviders.VerifiedFacts line = new IvrInboundProviders.VerifiedFacts(IvrInboundProviders.CallerObservation.TRUSTED,
                "12345678", "MOBILE", "87654321", "node", "INBOUND", UUID.randomUUID(), "call", "v1", "prompt");
        final IvrDirectAuthorizationService.Invocation request = new IvrDirectAuthorizationService.Invocation("call",
                new IvrDirectAuthorizationService.Command("event", "12345645", "prompt", "accept", "confirmed"),
                new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(line, sessionId, "12345645", "accept", "confirmed", true), UUID.randomUUID());
        final IvrInboundResolveRepository.Session session = new IvrInboundResolveRepository.Session(sessionId, "call", subjectId, true, caller,
                IvrInboundResolveSemantics.mask("87654321"), "node", "v1", "prompt", "RECEIVED", false);
        final IvrInboundResolveRepository.Call call = new IvrInboundResolveRepository.Call(UUID.randomUUID(), "call", sessionId, subjectId, caller,
                session.accessMask(), "node", "v1", "ACTIVE", null, null, 1, false);
        final IvrSubjectIdentity.Identity subject = new IvrSubjectIdentity.Identity(IvrSubjectIdentity.Status.ACTIVE, subjectId, bindingId, null, null);
        final AtomicReference<IvrDirectAuthorizationRepository.Frozen> frozen = new AtomicReference<>();
        final DefaultIvrDirectAuthorizationService service;
        Rig() {
            when(write.execute(any())).thenAnswer(invocation -> ((TransactionCallback<?>) invocation.getArgument(0)).doInTransaction(status));
            when(read.execute(any())).thenAnswer(invocation -> ((TransactionCallback<?>) invocation.getArgument(0)).doInTransaction(status));
            when(status.createSavepoint()).thenAnswer(invocation -> new Object());
            when(inbound.begin(anyBoolean())).thenReturn(witness);
            when(inbound.session(eq("call"), anyBoolean())).thenReturn(Optional.of(session));
            when(inbound.call(eq("call"), anyBoolean())).thenReturn(Optional.of(call));
            when(inbound.time()).thenReturn(now);
            when(subjects.discover(eq(caller), any())).thenReturn(subject);
            when(inbound.activation(subjectId)).thenReturn("ACTIVE");
            when(inbound.consent(eq(subjectId), any())).thenReturn(true);
            when(confirmations.decision("call")).thenReturn(Optional.empty());
            var configuration = new IvrInboundProviders.ApprovedConfiguration("prompt", "policy", "v1", "WEB",
                    new IvrCallUsageReservation.ApprovedInput("SOLE_ELIGIBLE", "v1", 30L, null, Duration.ofSeconds(20), null));
            when(inputs.current()).thenReturn(new IvrInboundProviders.Available<>(configuration));
            when(usage.preview(eq(subjectId), any(), any())).thenReturn(new IvrCallUsageReservation.Preview(IvrCallUsageReservation.Denial.NONE, balanceId, 100, now));
            when(usage.reserve(eq("call"), eq(subjectId), any(), any(), any())).thenReturn(new IvrCallUsageReservation.Reservation(IvrCallUsageReservation.Denial.NONE, UUID.randomUUID(), balanceId, 100, 30, now, now.plusSeconds(20)));
            when(repository.decision(eq("call"), any())).thenAnswer(invocation -> Optional.ofNullable(frozen.get()));
            doAnswer(invocation -> { frozen.set(new IvrDirectAuthorizationRepository.Frozen(invocation.getArgument(0), invocation.getArgument(1))); return null; })
                    .when(repository).freeze(any(), anyString(), any(), any(), any());
            origin(Action.ENTER_CALLEE);
            service = new DefaultIvrDirectAuthorizationService(write, read, inbound, confirmations, repository, subjects, usage, providers.numbers(), inputs, codec);
        }
        void origin(Action action) {
            var identity = new IvrInboundDecisionCodec.Identity(sessionId, caller, subjectId, bindingId, "INBOUND", "node", "v1");
            String fingerprint = IvrInboundResolveSemantics.fingerprint(new IvrInboundResolveService.Command("call", "INBOUND_RESOLVE", "v1", "prompt"), sessionId, caller, access, subjectId, bindingId, "INBOUND", "node");
            var decision = new Decision(UUID.randomUUID(), "call", action, CallerState.ACTIVE, TaskMatch.NONE,
                    action == Action.ENTER_CALLEE ? "NO_VALID_TASK" : "ACTIVATION_REQUIRED", 100, now, null, null, null, now, null);
            when(inbound.decision("call")).thenReturn(Optional.of(codec.seal(decision, identity, fingerprint)));
        }
        IvrDirectAuthorizationService.Invocation event(String event) {
            var command = request.command();
            return new IvrDirectAuthorizationService.Invocation("call", new IvrDirectAuthorizationService.Command(event, command.callee(), command.promptVersion(), command.confirmationKey(), command.confirmationContent()), request.confirmation(), UUID.randomUUID());
        }
        Decision run() { return service.authorizeIvrDirectOutbound(request); }
        void confirmed(Action action, String status, UUID confirmedSubject, Instant confirmedAt) {
            var old = session;
            when(inbound.session(eq("call"), anyBoolean())).thenReturn(Optional.of(new IvrInboundResolveRepository.Session(old.id(), old.callId(), old.subjectId(), old.trusted(), old.callerHmac(), old.accessMask(), old.nodeId(), old.protocolVersion(), old.promptVersion(), status, false)));
            when(confirmations.sessionState(sessionId)).thenReturn(new IvrActivationConfirmRepository.SessionState(confirmedSubject, confirmedAt, 2, null));
            var next = new Decision(UUID.randomUUID(), "call", "ACTIVATION_NEXT_ACTION", action, CallerState.ACTIVE, TaskMatch.NONE,
                    action == Action.ENTER_CALLEE ? "NO_VALID_TASK" : "CONFIRMATION_NOT_ALLOWED", 100, now, null, null, null, now, null);
            var stored = codec.sealConfirmation(next, new IvrInboundDecisionCodec.ConfirmationIdentity(sessionId, caller, subjectId, bindingId, "INBOUND", "node", "v1", line.serviceId(), confirmedSubject), "b".repeat(64));
            when(confirmations.decision("call")).thenReturn(Optional.of(new IvrActivationConfirmRepository.Frozen(stored, "confirmation-event")));
        }
        void callState(String state, boolean started, UUID task) {
            when(inbound.call(eq("call"), anyBoolean())).thenReturn(Optional.of(new IvrInboundResolveRepository.Call(call.id(), call.callId(), call.sessionId(), call.subjectId(), call.callerHmac(), call.accessMask(), call.nodeId(), call.protocolVersion(), state, task, started ? now : null, 1, false)));
        }
        IvrDirectAuthorizationService.Invocation callerless() {
            var facts = new IvrInboundProviders.VerifiedFacts(IvrInboundProviders.CallerObservation.VERIFIED_CALLERLESS, null, null, line.canonicalAccessNumber(), line.nodeId(), line.entryMode(), line.serviceId(), "call", "v1", "prompt");
            when(inbound.session(eq("call"), anyBoolean())).thenReturn(Optional.of(new IvrInboundResolveRepository.Session(sessionId, "call", null, false, null, session.accessMask(), "node", "v1", "prompt", "RECEIVED", true)));
            when(inbound.call(eq("call"), anyBoolean())).thenReturn(Optional.of(new IvrInboundResolveRepository.Call(call.id(), "call", sessionId, null, null, session.accessMask(), "node", "v1", "REJECTED", null, null, 1, true)));
            var origin = new Decision(UUID.randomUUID(), "call", Action.REJECT, CallerState.UNREGISTERED, TaskMatch.NONE, "CALLER_UNTRUSTED", 0, now, null, null, null, now, null);
            var identity = new IvrInboundDecisionCodec.Identity(sessionId, null, null, null, "INBOUND", "node", "v1");
            String fingerprint = IvrInboundResolveSemantics.fingerprint(new IvrInboundResolveService.Command("call", "INBOUND_RESOLVE", "v1", "prompt"), sessionId, null, access, null, null, "INBOUND", "node");
            when(inbound.decision("call")).thenReturn(Optional.of(codec.seal(origin, identity, fingerprint)));
            return new IvrDirectAuthorizationService.Invocation("call", request.command(), new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(facts, sessionId, "12345645", "accept", "confirmed", true), request.traceId());
        }
    }
    @Test void authorizesDirectInboundEnterCalleeOnce() {
        var rig = new Rig(); var result = rig.run();
        assertThat(result.action()).isNull(); assertThat(result.reasonCode()).isEqualTo("DIRECT_AUTHORIZED");
        assertThat(result.authorization().calleeNumber()).isEqualTo("12345645");
        verify(rig.usage).reserve(anyString(), any(), any(), any(), any());
        verify(rig.repository).freeze(any(), eq("event"), any(), any(), any());
        verify(rig.inbound, never()).tasks(anyString(), anyBoolean());
        assertThat(result.purpose()).isEqualTo("DIRECT_AUTHORIZATION"); assertThat(result.taskMatch()).isEqualTo(TaskMatch.NONE); assertThat(result.task()).isNull();
        assertThat(result.authorizedRecordingSeconds()).isEqualTo(30); assertThat(result.authorizationExpiresAt()).isEqualTo(rig.now.plusSeconds(20));
        verify(rig.subjects, never()).findOrCreate(any(), any()); noTaskEffects(rig);
    }
    @Test void authorizesConfirmedPostActivationEnterCalleeOnce() {
        var rig = new Rig(); rig.origin(Action.GUIDE_ACTIVATION);
        var old = rig.session;
        when(rig.inbound.session(eq("call"), anyBoolean())).thenReturn(Optional.of(new IvrInboundResolveRepository.Session(old.id(), old.callId(), old.subjectId(), old.trusted(), old.callerHmac(), old.accessMask(), old.nodeId(), old.protocolVersion(), old.promptVersion(), "CONFIRMED", false)));
        when(rig.confirmations.sessionState(rig.sessionId)).thenReturn(new IvrActivationConfirmRepository.SessionState(rig.subjectId, rig.now, 2, null));
        var next = new Decision(UUID.randomUUID(), "call", "ACTIVATION_NEXT_ACTION", Action.ENTER_CALLEE, CallerState.ACTIVE, TaskMatch.NONE, "NO_VALID_TASK", 100, rig.now, null, null, null, rig.now, null);
        var sealed = rig.codec.sealConfirmation(next, new IvrInboundDecisionCodec.ConfirmationIdentity(rig.sessionId, rig.caller, rig.subjectId, rig.bindingId, "INBOUND", "node", "v1", rig.line.serviceId(), rig.subjectId), "b".repeat(64));
        when(rig.confirmations.decision("call")).thenReturn(Optional.of(new IvrActivationConfirmRepository.Frozen(sealed, "confirmation-event")));
        assertThat(rig.run().action()).isNull();
        verify(rig.confirmations, never()).confirm(any(), any(), anyLong());
    }
    @Test void rejectsObsoleteContradictoryAndTaskBackedChains() {
        var rig = new Rig(); when(rig.repository.hasTask(any(), anyString(), any())).thenReturn(true);
        assertThat(rig.run().reasonCode()).isEqualTo("CONFIRMATION_NOT_ALLOWED"); verifyNoInteractions(rig.usage);
        var wrong = new Rig(); wrong.origin(Action.GUIDE_ACTIVATION);
        assertThat(wrong.run().reasonCode()).isEqualTo("CONFIRMATION_NOT_ALLOWED"); verifyNoInteractions(wrong.usage);
        for (String scenario : List.of("pending", "claimed", "linked", "late-refusal", "obsolete-enter", "missing-confirmation", "missing-subject", "missing-time", "wrong-subject", "unconfirmed")) {
            var candidate = new Rig();
            switch (scenario) {
                case "pending", "claimed" -> when(candidate.repository.hasTask(any(), anyString(), any())).thenReturn(true);
                case "linked" -> candidate.callState("ACTIVE", false, UUID.randomUUID());
                case "late-refusal" -> candidate.confirmed(Action.REJECT, "CONFIRMED", candidate.subjectId, candidate.now);
                case "obsolete-enter" -> candidate.confirmed(Action.ENTER_CALLEE, "CONFIRMED", candidate.subjectId, candidate.now);
                case "missing-confirmation" -> candidate.origin(Action.GUIDE_ACTIVATION);
                default -> {
                    candidate.origin(Action.GUIDE_ACTIVATION);
                    candidate.confirmed(Action.ENTER_CALLEE, scenario.equals("unconfirmed") ? "RECEIVED" : "CONFIRMED",
                            scenario.equals("missing-subject") ? null : scenario.equals("wrong-subject") ? UUID.randomUUID() : candidate.subjectId,
                            scenario.equals("missing-time") ? null : candidate.now);
                }
            }
            assertRefusal(candidate.run(), "CONFIRMATION_NOT_ALLOWED", Action.REJECT, CallerState.ACTIVE);
            verifyNoInteractions(candidate.usage); verify(candidate.inbound, never()).reject(any(), any(), anyString());
            noTaskEffects(candidate);
        }
    }
    @Test void replaysFirstResultBeforeFreshEligibilityChecks() {
        var rig = new Rig(); var result = rig.run(); clearInvocations(rig.usage, rig.inputs, rig.inbound);
        when(rig.inbound.activation(rig.subjectId)).thenReturn("SUSPENDED");
        assertThat(rig.service.authorizeIvrDirectOutbound(rig.event("another"))).isEqualTo(result);
        verifyNoInteractions(rig.usage, rig.inputs); verify(rig.inbound, never()).activation(any());
        assertThat(rig.frozen.get().sourceEventId()).isEqualTo("event");
        for (boolean refusal : List.of(false, true)) {
            var candidate = new Rig(); if (refusal) when(candidate.inbound.consent(any(), any())).thenReturn(false);
            var first = candidate.run(); var stored = candidate.frozen.get();
            clearInvocations(candidate.usage, candidate.inputs, candidate.inbound, candidate.repository);
            when(candidate.inbound.activation(any())).thenThrow(new AssertionError("fresh activation on replay"));
            when(candidate.inbound.time()).thenReturn(candidate.now.plusSeconds(600));
            for (var request : List.of(candidate.request, candidate.event("new-event"))) assertThat(candidate.service.authorizeIvrDirectOutbound(request)).isEqualTo(first);
            assertThat(candidate.frozen.get()).isSameAs(stored);
            verifyNoInteractions(candidate.usage, candidate.inputs); verify(candidate.inbound, never()).activation(any());
            verify(candidate.repository, never()).hasTask(any(), anyString(), any()); verify(candidate.repository, never()).freeze(any(), anyString(), any(), any(), any());
            noTaskEffects(candidate);
        }
    }
    @Test void conflictsOnChangedSemanticsWithoutReturningCallee() {
        var rig = new Rig(); rig.run();
        var changed = new IvrDirectAuthorizationService.Invocation("call", new IvrDirectAuthorizationService.Command("event", "12345646", "prompt", "accept", "confirmed"),
                new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(rig.line, rig.sessionId, "12345646", "accept", "confirmed", true), UUID.randomUUID());
        assertThatThrownBy(() -> rig.service.authorizeIvrDirectOutbound(changed)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
        verify(rig.usage).reserve(anyString(), any(), any(), any(), any());
        for (String field : List.of("caller", "access", "callee", "session", "call", "node", "protocol", "service", "prompt", "key", "content")) {
            var candidate = new Rig(); candidate.run(); var frozen = candidate.frozen.get(); clearInvocations(candidate.usage, candidate.repository);
            for (String event : List.of("event", "new-event")) assertThatThrownBy(() -> candidate.service.authorizeIvrDirectOutbound(changed(candidate, field, event)))
                    .as(field + "/" + event).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> {
                        assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH);
                        assertThat(failure.toString()).doesNotContain("12345645", "confirmed", candidate.caller, candidate.access);
                    });
            assertThat(candidate.frozen.get()).isSameAs(frozen); verifyNoInteractions(candidate.usage);
            verify(candidate.repository, never()).freeze(any(), anyString(), any(), any(), any());
        }
    }
    @Test void rechecksCurrentIdentityAndBindingRiskBeforeReplay() {
        var rig = new Rig(); rig.run(); when(rig.confirmations.hasOpenCurrentBindingRisk(any(), any())).thenReturn(true);
        assertThatThrownBy(rig::run).isInstanceOfSatisfying(IvrInboundResolveException.class,
                failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
        verify(rig.usage).reserve(anyString(), any(), any(), any(), any());
        for (String state : List.of("replaced", "revoked", "rebound", "absent", "OPEN", "CLEARED", "no-risk")) {
            var candidate = new Rig(); var first = candidate.run(); clearInvocations(candidate.usage, candidate.repository);
            if (state.equals("OPEN")) when(candidate.confirmations.hasOpenCurrentBindingRisk(any(), any())).thenReturn(true);
            else if (!state.equals("CLEARED") && !state.equals("no-risk")) when(candidate.subjects.discover(any(), any())).thenReturn(
                    new IvrSubjectIdentity.Identity(state.equals("revoked") ? IvrSubjectIdentity.Status.IVR_NUMBER_BINDING_DISABLED : state.equals("absent") ? IvrSubjectIdentity.Status.ABSENT : IvrSubjectIdentity.Status.ACTIVE,
                            state.equals("rebound") ? UUID.randomUUID() : candidate.subjectId, state.equals("replaced") ? UUID.randomUUID() : candidate.bindingId, null, null));
            if (state.equals("CLEARED") || state.equals("no-risk")) assertThat(candidate.run()).isEqualTo(first);
            else assertThatThrownBy(candidate::run).as(state).isInstanceOfSatisfying(IvrInboundResolveException.class,
                    failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SESSION_IDENTITY_MISMATCH));
            verifyNoInteractions(candidate.usage); verify(candidate.repository, never()).freeze(any(), anyString(), any(), any(), any());
        }
    }
    @Test void mapsEveryNormalDirectRefusalWithoutReservation() {
        for (String state : List.of("SUSPENDED", "INACTIVE")) {
            var rig = new Rig(); when(rig.inbound.activation(rig.subjectId)).thenReturn(state);
            assertThat(rig.run().reasonCode()).isEqualTo(state.equals("SUSPENDED") ? "ACTIVATION_SUSPENDED" : "ACTIVATION_REQUIRED");
            verifyNoInteractions(rig.usage);
        }
        var rig = new Rig(); when(rig.inbound.consent(any(), any())).thenReturn(false);
        assertThat(rig.run().reasonCode()).isEqualTo("CONSENT_REQUIRED"); verifyNoInteractions(rig.usage);
        var callerless = new Rig(); var noCaller = callerless.callerless();
        assertRefusal(callerless.service.authorizeIvrDirectOutbound(noCaller), "CALLER_UNTRUSTED", Action.REJECT, CallerState.UNREGISTERED); verifyNoInteractions(callerless.usage, callerless.subjects);
        var declined = new Rig(); var accepted = declined.request.confirmation();
        var falseAcceptance = new IvrDirectAuthorizationService.Invocation("call", declined.request.command(),
                new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(accepted.line(), accepted.sessionId(), accepted.canonicalCallee(), accepted.confirmationKey(), accepted.confirmationContent(), false), declined.request.traceId());
        assertRefusal(declined.service.authorizeIvrDirectOutbound(falseAcceptance), "CONFIRMATION_NOT_ALLOWED", Action.REJECT, CallerState.ACTIVE); verifyNoInteractions(declined.usage);
        for (String reason : List.of("CONFIRMATION_NOT_ALLOWED", "CALL_STATE_UNRESOLVED", "ACTIVATION_REQUIRED", "ACTIVATION_SUSPENDED", "CONSENT_REQUIRED", "ORGANIZATION_INACTIVE", "ACCOUNT_DISABLED", "CALL_IN_PROGRESS", "NO_AVAILABLE_ENTITLEMENT", "DATA_INTEGRITY")) {
            var candidate = new Rig();
            switch (reason) {
                case "CONFIRMATION_NOT_ALLOWED" -> when(candidate.repository.hasTask(any(), anyString(), any())).thenReturn(true);
                case "CALL_STATE_UNRESOLVED" -> candidate.callState("UNKNOWN", false, null);
                case "ACTIVATION_REQUIRED" -> when(candidate.inbound.activation(any())).thenReturn("INACTIVE");
                case "ACTIVATION_SUSPENDED" -> when(candidate.inbound.activation(any())).thenReturn("SUSPENDED");
                case "CONSENT_REQUIRED" -> when(candidate.inbound.consent(any(), any())).thenReturn(false);
                case "ORGANIZATION_INACTIVE", "ACCOUNT_DISABLED" -> when(candidate.repository.ownerDenial(any(), any())).thenReturn(reason);
                case "CALL_IN_PROGRESS" -> when(candidate.inbound.competing(eq("call"), any(), any())).thenReturn(true);
                default -> when(candidate.usage.preview(any(), any(), any())).thenReturn(new IvrCallUsageReservation.Preview(IvrCallUsageReservation.Denial.valueOf(reason), null, 0, candidate.now));
            }
            Action action = reason.equals("ACTIVATION_SUSPENDED") ? Action.REJECT_SUSPENDED : reason.equals("CALL_IN_PROGRESS") ? Action.REJECT_CALL_IN_PROGRESS : reason.equals("NO_AVAILABLE_ENTITLEMENT") ? Action.GUIDE_PURCHASE : Action.REJECT;
            CallerState state = reason.equals("ACTIVATION_SUSPENDED") ? CallerState.SUSPENDED : reason.equals("ACTIVATION_REQUIRED") ? CallerState.UNREGISTERED : CallerState.ACTIVE;
            assertRefusal(candidate.run(), reason, action, state); verify(candidate.usage, never()).reserve(anyString(), any(), any(), any(), any()); noTaskEffects(candidate);
            if (action == Action.GUIDE_PURCHASE || reason.equals("CONFIRMATION_NOT_ALLOWED"))
                verify(candidate.inbound, never()).reject(any(), any(), anyString());
            else verify(candidate.inbound).reject(any(), any(), eq(reason));
        }
    }
    @Test void excludesCurrentCallAndNeverMutatesUnresolvedCalls() {
        var rig = new Rig(); var call = rig.call;
        when(rig.inbound.call(eq("call"), anyBoolean())).thenReturn(Optional.of(new IvrInboundResolveRepository.Call(call.id(), call.callId(), call.sessionId(), call.subjectId(), call.callerHmac(), call.accessMask(), call.nodeId(), call.protocolVersion(), "UNKNOWN", null, null, 1, false)));
        assertThat(rig.run().reasonCode()).isEqualTo("CALL_STATE_UNRESOLVED"); verifyNoInteractions(rig.usage);
        verify(rig.inbound).competing(eq("call"), any(), any());
        for (String state : List.of("UNKNOWN", "ENDED", "FAILED", "STARTED", "TASK")) {
            var candidate = new Rig(); candidate.callState(state.equals("STARTED") || state.equals("TASK") ? "ACTIVE" : state, state.equals("STARTED"), state.equals("TASK") ? UUID.randomUUID() : null);
            assertThat(candidate.run().reasonCode()).isEqualTo(state.equals("TASK") ? "CONFIRMATION_NOT_ALLOWED" : "CALL_STATE_UNRESOLVED");
            verify(candidate.usage, never()).reserve(anyString(), any(), any(), any(), any()); noTaskEffects(candidate);
        }
    }
    @Test void checksCurrentOwnerConsentActivationAndEntitlement() {
        var rig = new Rig(); when(rig.repository.ownerDenial(any(), any())).thenReturn("ACCOUNT_DISABLED");
        assertThat(rig.run().reasonCode()).isEqualTo("ACCOUNT_DISABLED"); verifyNoInteractions(rig.usage);
        var unowned = new Rig(); assertThat(unowned.run().callerState()).isEqualTo(CallerState.ACTIVE);
        verify(unowned.inbound, never()).lock(startsWith("organization_access.membership:"));
        var input = org.mockito.ArgumentCaptor.forClass(IvrCallUsageReservation.ApprovedInput.class);
        verify(unowned.usage).preview(eq(unowned.subjectId), input.capture(), eq(new IvrCallUsageReservation.Witness("login", 1, 2)));
        assertThat(input.getValue().policyCode()).isEqualTo("SOLE_ELIGIBLE"); assertThat(input.getValue().selectedBalanceId()).isNull();
        verify(unowned.subjects, never()).findOrCreate(any(), any()); verify(unowned.repository).ownerDenial(eq(unowned.subject), eq(unowned.witness));
        verify(unowned.inbound).activation(unowned.subjectId); verify(unowned.inbound).consent(eq(unowned.subjectId), any());
    }
    @Test void rollsBackExpectedReservationDenialBeforeFreezingRefusal() {
        for (var denial : List.of(IvrCallUsageReservation.Denial.NO_AVAILABLE_ENTITLEMENT, IvrCallUsageReservation.Denial.DATA_INTEGRITY)) {
            var rig = new Rig(); when(rig.usage.reserve(anyString(), any(), any(), any(), any())).thenReturn(new IvrCallUsageReservation.Reservation(denial, null, null, 0, null, null, null));
            var result = rig.run(); assertThat(result.reservationId()).isNull(); assertThat(result.reasonCode()).isEqualTo(denial.name());
            var ordered = inOrder(rig.status, rig.usage, rig.repository);
            ordered.verify(rig.status).createSavepoint(); ordered.verify(rig.usage).reserve(anyString(), any(), any(), any(), any());
            ordered.verify(rig.status).rollbackToSavepoint(any()); ordered.verify(rig.status).releaseSavepoint(any());
            ordered.verify(rig.repository).freeze(any(), anyString(), any(), any(), any());
            if (denial == IvrCallUsageReservation.Denial.NO_AVAILABLE_ENTITLEMENT) {
                assertThat(result.action()).isEqualTo(Action.GUIDE_PURCHASE);
                verify(rig.inbound, never()).reject(any(), any(), anyString());
            } else {
                assertThat(result.action()).isEqualTo(Action.REJECT);
                verify(rig.inbound).reject(any(), any(), eq("DATA_INTEGRITY"));
            }
        }
    }
    @Test void rollsBackTechnicalFailuresAndRestoresRoles() {
        var rig = new Rig(); doThrow(new IllegalStateException("private-detail")).when(rig.repository).freeze(any(), anyString(), any(), any(), any());
        assertThatThrownBy(rig::run).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> {
            assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE); assertThat(failure.toString()).doesNotContain("private-detail");
        });
        verify(rig.inbound).restore(rig.witness);
        for (String fault : List.of("preview", "reserve", "cipher", "freeze", "witness", "restore")) {
            var candidate = new Rig(); var privateFailure = new IllegalStateException("private-detail-12345645");
            switch (fault) {
                case "preview" -> when(candidate.usage.preview(any(), any(), any())).thenThrow(privateFailure);
                case "reserve" -> when(candidate.usage.reserve(anyString(), any(), any(), any(), any())).thenThrow(privateFailure);
                case "cipher" -> when(candidate.inputs.current()).thenReturn(new IvrInboundProviders.Unavailable<>());
                case "freeze" -> doThrow(privateFailure).when(candidate.repository).freeze(any(), anyString(), any(), any(), any());
                case "witness" -> when(candidate.inbound.begin(anyBoolean())).thenThrow(privateFailure);
                case "restore" -> doThrow(privateFailure).when(candidate.inbound).restore(any());
            }
            assertThatThrownBy(candidate::run).as(fault).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> {
                assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE); assertThat(failure.toString()).doesNotContain("private-detail", "12345645");
            });
            verify(candidate.write).execute(any()); verifyNoInteractions(candidate.read);
            if (!fault.equals("witness")) verify(candidate.inbound).restore(candidate.witness);
            noTaskEffects(candidate);
        }
    }
    @Test void restartsOnlyNamedUniqueRacesOnce() {
        for (String constraint : List.of("uq_ivr_decision_call_purpose", "uq_ivr_decision_source", "uq_usage_reservation_call", "unrelated")) {
            var server = new org.postgresql.util.ServerErrorMessage("SERROR\0C23505\0Mfixture conflict\0n" + constraint + "\0\0");
            var sql = new org.postgresql.util.PSQLException(server);
            var scenario = new Rig(); var attempts = new java.util.concurrent.atomic.AtomicInteger();
            doAnswer(invocation -> {
                if (attempts.incrementAndGet() == 1) throw new org.jooq.exception.DataAccessException("fixture", sql);
                return null;
            }).when(scenario.repository).freeze(any(), anyString(), any(), any(), any());
            var ownerFailure = new Rig();
            when(ownerFailure.usage.reserve(anyString(), any(), any(), any(), any())).thenThrow(new org.jooq.exception.DataAccessException("fixture", sql));
            assertThatThrownBy(ownerFailure::run).isInstanceOf(IvrInboundResolveException.class);
            verify(ownerFailure.write).execute(any()); verify(ownerFailure.usage).reserve(anyString(), any(), any(), any(), any());
            boolean retry = constraint.startsWith("uq_ivr_decision_");
            assertThat(DefaultIvrDirectAuthorizationService.namedDecisionRace(sql)).isEqualTo(retry);
            if (retry) { assertThat(scenario.run().action()).isNull(); assertThat(attempts).hasValue(2); }
            else { assertThatThrownBy(scenario::run).isInstanceOf(IvrInboundResolveException.class); assertThat(attempts).hasValue(1); }
        }
        var rig = new Rig(); when(rig.usage.reserve(anyString(), any(), any(), any(), any())).thenThrow(new IllegalStateException("masked-owner-failure"));
        assertThatThrownBy(rig::run).isInstanceOf(IvrInboundResolveException.class);
        verify(rig.write).execute(any()); verify(rig.usage).reserve(anyString(), any(), any(), any(), any());
        assertThat(DefaultIvrDirectAuthorizationService.namedDecisionRace(new java.sql.SQLException("uq_ivr_decision_source", "23505"))).isFalse();
        assertThat(DefaultIvrDirectAuthorizationService.namedDecisionRace(new java.sql.SQLException("timeout", "57014"))).isFalse();
        var exhausted = new Rig(); var server = new org.postgresql.util.ServerErrorMessage("SERROR\0C23505\0Mconflict\0nuq_ivr_decision_source\0\0");
        doThrow(new org.jooq.exception.DataAccessException("private", new org.postgresql.util.PSQLException(server))).when(exhausted.repository).freeze(any(), anyString(), any(), any(), any());
        assertThatThrownBy(exhausted::run).isInstanceOf(IvrInboundResolveException.class);
        verify(exhausted.write, times(2)).execute(any()); verify(exhausted.usage, times(2)).reserve(anyString(), any(), any(), any(), any());
        verify(exhausted.inbound, times(2)).restore(exhausted.witness);
    }
    @Test void reconcilesOnlyProvenCommittedOriginalAfterLostAck() {
        var rig = new Rig(); doAnswer(invocation -> {
            ((TransactionCallback<?>) invocation.getArgument(0)).doInTransaction(rig.status);
            throw new TransactionSystemException("lost acknowledgement");
        }).when(rig.write).execute(any());
        assertThat(rig.run().decisionId()).isEqualTo(rig.frozen.get().stored().id());
        verify(rig.write).execute(any()); verify(rig.read).execute(any()); verify(rig.usage).reserve(anyString(), any(), any(), any(), any());
        for (String proof : List.of("before-callback", "absent", "source", "risk", "read-failure", "after-callback")) {
            var candidate = new Rig();
            doAnswer(invocation -> {
                if (!proof.equals("before-callback")) ((TransactionCallback<?>) invocation.getArgument(0)).doInTransaction(candidate.status);
                if (proof.equals("absent")) candidate.frozen.set(null);
                if (proof.equals("source")) candidate.frozen.set(new IvrDirectAuthorizationRepository.Frozen(candidate.frozen.get().stored(), "different-source"));
                if (proof.equals("risk")) when(candidate.confirmations.hasOpenCurrentBindingRisk(any(), any())).thenReturn(true);
                throw new TransactionSystemException("lost private acknowledgement");
            }).when(candidate.write).execute(any());
            if (proof.equals("read-failure")) doThrow(new TransactionSystemException("private-read")).when(candidate.read).execute(any());
            if (proof.equals("after-callback")) assertThat(candidate.run().decisionId()).isEqualTo(candidate.frozen.get().stored().id());
            else assertThatThrownBy(candidate::run).as(proof).isInstanceOfSatisfying(IvrInboundResolveException.class, failure -> {
                assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.SERVICE_UNAVAILABLE); assertThat(failure.toString()).doesNotContain("private", "12345645");
            });
            verify(candidate.write).execute(any()); verify(candidate.usage, times(proof.equals("before-callback") ? 0 : 1)).reserve(anyString(), any(), any(), any(), any());
        }
    }
    @Test void neverWritesTasksReceiptsProvidersOrSensitiveDiagnostics() {
        var rig = new Rig(); var result = rig.run();
        verify(rig.inbound, never()).expire(any()); verify(rig.inbound, never()).claim(any(), any()); verify(rig.inbound, never()).link(any(), any());
        verify(rig.confirmations, never()).begin(anyString(), anyString()); verify(rig.confirmations, never()).complete(any(), any());
        assertThat(result.toString()).doesNotContain("12345645"); assertThat(rig.frozen.get().stored().snapshot()).doesNotContain("12345645", "confirmed", "callerNumberHmac");
    }
    private void assertRefusal(Decision decision, String reason, Action action, CallerState state) {
        assertThat(decision.reasonCode()).isEqualTo(reason); assertThat(decision.action()).isEqualTo(action); assertThat(decision.callerState()).isEqualTo(state);
        assertThat(decision.taskMatch()).isEqualTo(TaskMatch.NONE); assertThat(decision.task()).isNull(); assertThat(decision.authorization()).isNull();
        assertThat(decision.reservationId()).isNull(); assertThat(decision.authorizedRecordingSeconds()).isNull(); assertThat(decision.authorizationExpiresAt()).isNull();
    }
    private void noTaskEffects(Rig rig) {
        verify(rig.inbound, never()).tasks(anyString(), anyBoolean()); verify(rig.inbound, never()).expire(any());
        verify(rig.inbound, never()).claim(any(), any()); verify(rig.inbound, never()).link(any(), any());
        verify(rig.confirmations, never()).confirm(any(), any(), anyLong()); verify(rig.confirmations, never()).begin(anyString(), anyString());
        verify(rig.confirmations, never()).complete(any(), any());
    }
    private IvrDirectAuthorizationService.Invocation changed(Rig rig, String field, String event) {
        var line = rig.line; String callee = field.equals("callee") ? "12345646" : "12345645";
        String call = field.equals("call") ? "other" : "call", prompt = field.equals("prompt") ? "other" : "prompt";
        String key = field.equals("key") ? "other" : "accept", content = field.equals("content") ? "other" : "confirmed";
        var facts = new IvrInboundProviders.VerifiedFacts(line.observation(), field.equals("caller") ? "12345679" : line.canonicalCaller(), line.numberType(),
                field.equals("access") ? "87699921" : line.canonicalAccessNumber(), field.equals("node") ? "other" : line.nodeId(), line.entryMode(),
                field.equals("service") ? UUID.randomUUID() : line.serviceId(), call, field.equals("protocol") ? "v2" : line.protocolVersion(), prompt);
        return new IvrDirectAuthorizationService.Invocation(call, new IvrDirectAuthorizationService.Command(event, callee, prompt, key, content),
                new IvrDirectAuthorizationProviders.VerifiedDirectAuthorization(facts, field.equals("session") ? UUID.randomUUID() : rig.sessionId, callee, key, content, true), UUID.randomUUID());
    }
}
