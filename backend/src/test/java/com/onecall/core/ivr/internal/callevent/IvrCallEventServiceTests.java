package com.onecall.core.ivr.internal.callevent;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageSettlement;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;
import static com.onecall.core.ivr.internal.callevent.IvrCallEventSemanticsTests.*;

class IvrCallEventServiceTests {
    static final class Fixture {
        final TransactionTemplate write = mock(TransactionTemplate.class), read = mock(TransactionTemplate.class);
        final TransactionStatus transaction = mock(TransactionStatus.class);
        final IvrInboundResolveRepository inbound = mock(IvrInboundResolveRepository.class);
        final IvrCallEventRepository repository = mock(IvrCallEventRepository.class);
        final IvrCallUsageSettlement owner = mock(IvrCallUsageSettlement.class);
        final IvrCallEventProviders.EventPayloadCipher cipher = mock(IvrCallEventProviders.EventPayloadCipher.class);
        final Witness witness = new Witness("login", 42, 100);
        final IvrCallEventService.Invocation invocation = invocation(command("CALL_HEARTBEAT", null, 0, Map.of()));
        final Call call = new Call(UUID.randomUUID(), "call", invocation.verified().sessionId(), UUID.randomUUID(), "a".repeat(64), "mask", "node", "v1", "ACTIVE", null, null, 1, false);
        final DefaultIvrCallEventService service = new DefaultIvrCallEventService(write, read, inbound, repository, owner, new IvrCallEventCodec(cipher));
        Fixture() {
            doAnswer(answer -> ((TransactionCallback<?>) answer.getArgument(0)).doInTransaction(transaction)).when(write).execute(any());
            doAnswer(answer -> ((TransactionCallback<?>) answer.getArgument(0)).doInTransaction(transaction)).when(read).execute(any());
            when(inbound.begin(anyBoolean())).thenReturn(witness); when(inbound.time()).thenReturn(TIME);
            when(repository.event(anyString(), eq(witness))).thenReturn(Optional.empty());
            when(inbound.call(eq("call"), anyBoolean())).thenReturn(Optional.of(call));
            when(inbound.session(eq("call"), anyBoolean())).thenReturn(Optional.of(new Session(call.sessionId(), "call", call.subjectId(), true, call.callerHmac(), "mask", "node", "v1", "prompt", "RECEIVED", false)));
            when(repository.state("call", witness)).thenReturn(state());
            when(cipher.seal(any(), any())).thenReturn(new IvrInboundProviders.Available<>("v1.fixture.body"));
            when(transaction.createSavepoint()).thenReturn(new Object());
        }
        IvrCallEventRepository.Event stored(String status, String reason) {
            var event = new IvrCallEventCodec(cipher).seal(invocation, 1, TIME);
            return new IvrCallEventRepository.Event(event.id(), event.callId(), event.eventId(), event.eventType(), 1, TIME, TIME, event.ciphertext(), event.source(), event.payloadSha256(), status, reason, 2);
        }
    }
    @Test void validatesBeforeStartingAnyWrite() {
        var fixture = new Fixture(); assertThatThrownBy(() -> fixture.service.ingestIvrCallEvent(null)).isInstanceOf(IvrInboundResolveException.class);
        verifyNoInteractions(fixture.write, fixture.repository, fixture.owner, fixture.cipher);
    }
    @Test void checksKnownParentAndTrustedBinding() {
        var global = new Fixture(); var known = global.stored("IGNORED", "HEARTBEAT_IGNORED");
        var other = new IvrCallEventService.Invocation("unknown", global.invocation.command(), new IvrCallEventProviders.VerifiedEvent(
                global.invocation.verified().serviceId(), "unknown", global.invocation.verified().sessionId(), "node", "v1",
                new IvrCallEventProviders.EnvelopeAuthenticated()), global.invocation.traceId(), global.invocation.originalBody());
        when(global.repository.event("event", global.witness)).thenReturn(Optional.of(known)); clearInvocations(global.cipher);
        assertThatThrownBy(() -> global.service.ingestIvrCallEvent(other)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.EVENT_ID_CONFLICT));
        verify(global.inbound, never()).call(anyString(), anyBoolean()); verifyNoInteractions(global.cipher, global.owner);
        var fixture = new Fixture(); when(fixture.inbound.call("call", false)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> fixture.service.ingestIvrCallEvent(fixture.invocation)).isInstanceOfSatisfying(IvrInboundResolveException.class,
                failure -> assertThat(failure.code()).isEqualTo(IvrInboundResolveException.Code.CALL_UNKNOWN));
        verifyNoInteractions(fixture.cipher, fixture.owner);
    }
    @Test void replaysBeforeTransitionOrExpiryWork() {
        for (String status : List.of("APPLIED", "IGNORED", "QUARANTINED")) {
            var candidate = new Fixture();
            var receipt = candidate.stored(status, status.equals("APPLIED") ? null : status.equals("IGNORED") ? "HEARTBEAT_IGNORED" : "CONTRADICTORY_FACT");
            clearInvocations(candidate.cipher);
            when(candidate.cipher.seal(any(), any())).thenThrow(new IllegalStateException("must not seal"));
            when(candidate.repository.event("event", candidate.witness)).thenReturn(Optional.empty(), Optional.of(receipt));
            assertThat(candidate.service.ingestIvrCallEvent(candidate.invocation).processingStatus()).isEqualTo(status);
            verifyNoInteractions(candidate.cipher, candidate.owner);
            verify(candidate.repository, never()).insert(any(), any());
        }
        var fixture = new Fixture(); var stored = fixture.stored("IGNORED", "HEARTBEAT_IGNORED"); clearInvocations(fixture.cipher);
        when(fixture.repository.event("event", fixture.witness)).thenReturn(Optional.of(stored));
        assertThat(fixture.service.ingestIvrCallEvent(fixture.invocation).receivedAt()).isEqualTo(TIME);
        verifyNoInteractions(fixture.cipher, fixture.owner); verify(fixture.repository, never()).state(anyString(), any());
        var ordered = inOrder(fixture.inbound, fixture.repository); ordered.verify(fixture.inbound).begin(false); ordered.verify(fixture.inbound).time();
        ordered.verify(fixture.repository).event("event", fixture.witness); ordered.verify(fixture.inbound).call("call", false);
        ordered.verify(fixture.inbound).lock("ivr.caller:" + "a".repeat(64)); ordered.verify(fixture.inbound).session("call", true); ordered.verify(fixture.inbound).call("call", true);
        ordered.verify(fixture.repository).event("event", fixture.witness);
    }
    @Test void quarantinesSequenceAndLegConflicts() {
        var fixture = new Fixture(); when(fixture.repository.sequenceExists("call", 1, fixture.witness)).thenReturn(true);
        assertThat(fixture.service.ingestIvrCallEvent(fixture.invocation).reasonCode()).isEqualTo("SEQUENCE_CONFLICT");
        var capture = org.mockito.ArgumentCaptor.forClass(IvrCallEventRepository.Event.class); verify(fixture.repository).insert(capture.capture(), eq(fixture.witness));
        assertThat(capture.getValue().sequenceNo()).isNull(); assertThat(capture.getValue().source()).contains("\"sequenceNo\":1");
    }
    @Test void convergesTerminalTaskAndOwnerAtomically() {
        var fixture = new Fixture(); var request = invocation(command("CALL_TERMINATED", null, 10, terminal()));
        when(fixture.owner.observe(eq("call"), any(), any())).thenReturn(new IvrCallUsageSettlement.Observation(UUID.randomUUID(), "call", fixture.call.subjectId(), UUID.randomUUID(), 30, "HELD", TIME, 0, null, 1));
        assertThat(fixture.service.ingestIvrCallEvent(request).processingStatus()).isEqualTo("APPLIED");
        verify(fixture.owner).settle(any(), any()); verify(fixture.repository).finish(any(), any(), eq(fixture.call.id()), any(), any(), eq(fixture.witness));
        var publication = inOrder(fixture.repository, fixture.owner);
        publication.verify(fixture.owner).settle(any(), any());
        publication.verify(fixture.repository).finish(any(), any(), any(), any(), any(), any());
        publication.verify(fixture.owner).publishOutbox(any(), any());
        publication.verify(fixture.repository).audit(any(), any(), any(), any(), any(), any());
        publication.verify(fixture.owner).publishAudit(any(), any());
        verify(fixture.inbound).restore(fixture.witness);
    }
    @Test void keepsUnknownOccupiedUntilValidReconciliation() {
        var fixture = new Fixture(); var request = invocation(command("CALL_TERMINATION_UNKNOWN", null, 1, Map.of("reasonCode", "LINE_OUTCOME_UNKNOWN")));
        when(fixture.owner.observe(eq("call"), any(), any())).thenReturn(new IvrCallUsageSettlement.Observation(UUID.randomUUID(), "call", fixture.call.subjectId(), UUID.randomUUID(), 30, "HELD", TIME, 0, null, 1));
        assertThat(fixture.service.ingestIvrCallEvent(request).processingStatus()).isEqualTo("APPLIED");
        verify(fixture.owner).observeUnknown(eq("call"), any(), any(), eq(TIME), any(), any(), any()); verify(fixture.owner, never()).settle(any(), any());
    }
    @Test void usesOriginalBackendReceiveTimeForExpiry() {
        var fixture = new Fixture(); fixture.service.ingestIvrCallEvent(fixture.invocation);
        verify(fixture.inbound, times(1)).time(); verify(fixture.repository).apply(eq("call"), isNull(), any(), any(), eq(TIME), eq(fixture.witness));
    }
    @Test void boundsNamedRacesAndReadOnlyCommitRecovery() {
        assertThat(DefaultIvrCallEventService.namedRace(new java.sql.SQLException("uq_call_event_domain_id", "23505"))).isFalse();
        var fixture = new Fixture(); doThrow(new IllegalStateException("private failure")).when(fixture.repository).insert(any(), any());
        assertThatThrownBy(() -> fixture.service.ingestIvrCallEvent(fixture.invocation)).isInstanceOf(IvrInboundResolveException.class);
        verify(fixture.write, times(1)).execute(any()); verify(fixture.transaction).rollbackToSavepoint(any()); verify(fixture.inbound).restore(fixture.witness);
        for (String constraint : List.of("uq_call_event_domain_id", "uq_call_event_sequence")) {
            var retry = new Fixture();
            var failure = new org.postgresql.util.PSQLException(new org.postgresql.util.ServerErrorMessage(
                    "SERROR\u0000C23505\u0000n" + constraint + "\u0000Mduplicate\u0000\u0000"));
            doThrow(new org.springframework.dao.DuplicateKeyException("duplicate", failure)).when(retry.repository).insert(any(), any());
            assertThatThrownBy(() -> retry.service.ingestIvrCallEvent(retry.invocation)).isInstanceOf(IvrInboundResolveException.class);
            verify(retry.write, times(2)).execute(any()); verify(retry.cipher, times(2)).seal(any(), any());
            verify(retry.transaction, times(2)).rollbackToSavepoint(any()); verify(retry.transaction, times(2)).releaseSavepoint(any());
            verify(retry.inbound, times(2)).restore(retry.witness); verify(retry.repository, never()).apply(any(), any(), any(), any(), any(), any());
            verifyNoInteractions(retry.read);
            var winner = new Fixture(); var stored = winner.stored("IGNORED", "HEARTBEAT_IGNORED"); clearInvocations(winner.cipher);
            when(winner.repository.event("event", winner.witness)).thenReturn(Optional.empty(), Optional.empty(), Optional.of(stored));
            doThrow(new org.springframework.dao.DuplicateKeyException("duplicate", failure)).when(winner.repository).insert(any(), any());
            assertThat(winner.service.ingestIvrCallEvent(winner.invocation).receivedAt()).isEqualTo(TIME);
            verify(winner.write, times(2)).execute(any()); verify(winner.cipher, times(1)).seal(any(), any());
            verify(winner.transaction).rollbackToSavepoint(any()); verify(winner.repository, never()).apply(any(), any(), any(), any(), any(), any());
        }
        var recovered = new Fixture(); var winner = new java.util.concurrent.atomic.AtomicReference<IvrCallEventRepository.Event>();
        doAnswer(answer -> { var event = (IvrCallEventRepository.Event) answer.getArgument(0);
            winner.set(new IvrCallEventRepository.Event(event.id(), event.callId(), event.eventId(), event.eventType(), event.sequenceNo(), event.occurredAt(),
                    event.receivedAt(), event.ciphertext(), event.source(), event.payloadSha256(), "IGNORED", "HEARTBEAT_IGNORED", 2)); return null;
        }).when(recovered.repository).finish(any(), any(), any(), any(), any(), any());
        when(recovered.repository.event(anyString(), any())).thenAnswer(answer -> Optional.ofNullable(winner.get()));
        doAnswer(answer -> { ((TransactionCallback<?>) answer.getArgument(0)).doInTransaction(recovered.transaction); throw new IllegalStateException("lost acknowledgement"); })
                .when(recovered.write).execute(any());
        assertThat(recovered.service.ingestIvrCallEvent(recovered.invocation).processingStatus()).isEqualTo("IGNORED");
        verify(recovered.read).execute(any()); verify(recovered.inbound).begin(true); verify(recovered.cipher).seal(any(), any());
        verify(recovered.repository).insert(any(), any()); verify(recovered.inbound, times(2)).restore(recovered.witness);
    }
}
