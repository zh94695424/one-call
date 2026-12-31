package com.onecall.core.ivr.internal.callevent;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageSettlement;
import com.onecall.core.ivr.internal.callevent.IvrCallEventRepository.Event;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.Code;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

public final class DefaultIvrCallEventService implements IvrCallEventService {
    private final TransactionTemplate write;
    private final TransactionTemplate read;
    private final IvrInboundResolveRepository inbound;
    private final IvrCallEventRepository repository;
    private final IvrCallUsageSettlement usage;
    private final IvrCallEventCodec codec;
    private static final class EventRace extends RuntimeException { }
    public DefaultIvrCallEventService(TransactionTemplate write, TransactionTemplate read, IvrInboundResolveRepository inbound,
            IvrCallEventRepository repository, IvrCallUsageSettlement usage, IvrCallEventCodec codec) {
        this.write = write; this.read = read; this.inbound = inbound; this.repository = repository; this.usage = usage; this.codec = codec;
    }
    @Override public Receipt ingestIvrCallEvent(Invocation invocation) {
        IvrCallEventSemantics.validate(invocation);
        var received = new AtomicReference<Instant>(); var candidate = new AtomicReference<Event>();
        for (int attempt = 0; attempt < 2; attempt++) {
            try { return write.execute(status -> ingest(invocation, status, received, candidate)); }
            catch (EventRace race) { if (attempt == 1) throw IvrInboundResolveException.unavailable(); }
            catch (IvrInboundResolveException known) { throw known; }
            catch (RuntimeException failure) {
                if (candidate.get() != null) {
                    try {
                        Receipt recovered = read.execute(status -> recover(invocation, candidate.get()));
                        if (recovered != null) return recovered;
                    } catch (RuntimeException ignored) { }
                }
                throw IvrInboundResolveException.unavailable();
            }
        }
        throw IvrInboundResolveException.unavailable();
    }
    private Receipt ingest(Invocation invocation, TransactionStatus transaction, AtomicReference<Instant> received,
            AtomicReference<Event> candidate) {
        Witness witness = inbound.begin(false);
        try {
            if (received.get() == null) received.set(Objects.requireNonNull(inbound.time()));
            Optional<Event> first = repository.event(invocation.command().eventId(), witness);
            first.ifPresent(event -> matching(invocation, event));
            var parent = inbound.call(invocation.callId(), false);
            if (parent.isEmpty()) {
                var latest = repository.event(invocation.command().eventId(), witness);
                if (latest.isEmpty()) throw new IvrInboundResolveException(Code.CALL_UNKNOWN);
                matching(invocation, latest.get()); parent = inbound.call(invocation.callId(), false);
                if (parent.isEmpty()) throw IvrInboundResolveException.unavailable();
            }
            Call discovered = parent.get();
            if (discovered.callerHmac() != null) inbound.lock("ivr.caller:" + discovered.callerHmac());
            Session session = inbound.session(invocation.callId(), true).orElseThrow(IvrInboundResolveException::unavailable);
            Call call = inbound.call(invocation.callId(), true).orElseThrow(IvrInboundResolveException::unavailable);
            binding(invocation, discovered, session, call);
            var existing = repository.event(invocation.command().eventId(), witness);
            if (existing.isPresent()) { matching(invocation, existing.get()); return codec.receipt(existing.get()); }
            var command = invocation.command();
            if (command.eventType().equals("CALL_TERMINAL_RECONCILED")) {
                Event reference = repository.event((String) command.payload().get("resolvesUnknownEventId"), witness).orElseThrow(IvrCallEventSemantics::argument);
                codec.verify(reference);
                if (!reference.callId().equals(invocation.callId()) || !reference.eventType().equals("CALL_TERMINATION_UNKNOWN")
                        || !reference.status().equals("APPLIED")) throw IvrCallEventSemantics.argument();
            }
            var state = repository.state(invocation.callId(), witness);
            boolean ownerNeeded = Set.of("CALL_TERMINATED", "CALL_TERMINAL_RECONCILED", "CALL_TERMINATION_UNKNOWN", "OUTBOUND_NOT_STARTED").contains(command.eventType());
            var ownerWitness = ownerWitness(witness);
            var reservation = ownerNeeded ? usage.observe(invocation.callId(), call.subjectId(), ownerWitness) : null;
            if (command.eventType().equals("OUTBOUND_NOT_STARTED") && (reservation == null || command.payload().containsKey("reservationId")
                    && !reservation.reservationId().toString().equals(command.payload().get("reservationId")))) throw IvrCallEventSemantics.argument();
            boolean collision = command.sequenceNo() != null && repository.sequenceExists(invocation.callId(), command.sequenceNo(), witness);
            var proposal = collision ? IvrCallEventSemantics.quarantine("SEQUENCE_CONFLICT")
                    : IvrCallEventSemantics.propose(command, state, received.get(), reservation == null ? null : reservation.expiresAt(), reservation != null);
            if (proposal.terminal() && call.taskId() != null && reservation == null) throw IvrInboundResolveException.unavailable();
            Event event = codec.seal(invocation, collision ? null : command.sequenceNo(), received.get());
            if (proposal.terminal() && call.taskId() != null) repository.lockTask(call.taskId(), invocation.callId(), witness);
            Object savepoint = transaction.createSavepoint();
            try { repository.insert(event, witness); }
            catch (RuntimeException failure) {
                if (namedRace(failure)) {
                    transaction.rollbackToSavepoint(savepoint); transaction.releaseSavepoint(savepoint); throw new EventRace();
                }
                transaction.rollbackToSavepoint(savepoint); transaction.releaseSavepoint(savepoint); throw failure;
            }
            transaction.releaseSavepoint(savepoint);
            repository.apply(invocation.callId(), call.taskId(), state, proposal, received.get(), witness);
            IvrCallUsageSettlement.Outcome outcome = null;
            if (proposal.terminal() && reservation != null) {
                outcome = usage.settle(new IvrCallUsageSettlement.ValidatedTerminal(invocation.callId(), reservation.reservationId(), call.subjectId(),
                        "IVR_EVENT", command.eventId(), proposal.state().seconds(), command.occurredAt(), received.get(),
                        invocation.verified().serviceId(), invocation.traceId()), ownerWitness);
            } else if (!collision && reservation != null && command.eventType().equals("CALL_TERMINATION_UNKNOWN")
                    && (proposal.unknown() || state.status().equals("UNKNOWN") && "IGNORED".equals(proposal.status()))) {
                outcome = usage.observeUnknown(invocation.callId(), reservation.reservationId(), call.subjectId(), received.get(),
                        invocation.verified().serviceId(), invocation.traceId(), ownerWitness);
            }
            repository.finish(event, proposal, call.id(), invocation.verified().serviceId(), invocation.traceId(), witness);
            usage.publishOutbox(outcome, ownerWitness);
            repository.audit(event, proposal, call.id(), invocation.verified().serviceId(), invocation.traceId(), witness);
            usage.publishAudit(outcome, ownerWitness);
            var finalized = new Event(event.id(), event.callId(), event.eventId(), event.eventType(), event.sequenceNo(), event.occurredAt(),
                    event.receivedAt(), event.ciphertext(), event.source(), event.payloadSha256(), proposal.status(), proposal.reason(), 2);
            candidate.set(finalized);
            return codec.receipt(finalized);
        } finally { inbound.restore(witness); }
    }
    private Receipt recover(Invocation invocation, Event candidate) {
        Witness witness = inbound.begin(true);
        try {
            Event stored = repository.event(invocation.command().eventId(), witness).orElseThrow(IvrInboundResolveException::unavailable);
            matching(invocation, stored);
            if (!candidate.id().equals(stored.id()) || !candidate.receivedAt().equals(stored.receivedAt())
                    || !candidate.ciphertext().equals(stored.ciphertext()) || !candidate.status().equals(stored.status())
                    || !Objects.equals(candidate.reason(), stored.reason()) || !candidate.payloadSha256().equals(stored.payloadSha256())
                    || !Objects.equals(candidate.sequenceNo(), stored.sequenceNo()) || candidate.revision() != stored.revision())
                throw IvrInboundResolveException.unavailable();
            Call call = inbound.call(invocation.callId(), false).orElseThrow(IvrInboundResolveException::unavailable);
            Session session = inbound.session(invocation.callId(), false).orElseThrow(IvrInboundResolveException::unavailable);
            binding(invocation, call, session, call); return codec.receipt(stored);
        } finally { inbound.restore(witness); }
    }
    private void matching(Invocation invocation, Event stored) {
        Command original = codec.verify(stored);
        if (!invocation.callId().equals(stored.callId()) || !original.occurredAt().equals(invocation.command().occurredAt())
                || !IvrCallEventCodec.fingerprint(stored.callId(), original).equals(IvrCallEventCodec.fingerprint(invocation.callId(), invocation.command())))
            throw new IvrInboundResolveException(Code.EVENT_ID_CONFLICT);
    }
    private static void binding(Invocation invocation, Call discovered, Session session, Call call) {
        var verified = invocation.verified();
        if (!discovered.id().equals(call.id()) || !Objects.equals(discovered.callerHmac(), call.callerHmac())
                || !session.id().equals(call.sessionId()) || !verified.sessionId().equals(session.id())
                || !verified.callId().equals(session.callId()) || !verified.callId().equals(call.callId())
                || !verified.nodeId().equals(call.nodeId()) || !verified.nodeId().equals(session.nodeId())
                || !verified.protocolVersion().equals(call.protocolVersion()) || !verified.protocolVersion().equals(session.protocolVersion()))
            throw new IvrInboundResolveException(Code.FORBIDDEN);
    }
    private static IvrCallUsageSettlement.Witness ownerWitness(Witness witness) {
        return new IvrCallUsageSettlement.Witness(witness.login(), witness.pid(), witness.transactionId());
    }
    static boolean namedRace(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState())) {
                try {
                    Object server = cause.getClass().getMethod("getServerErrorMessage").invoke(cause);
                    return server != null && Set.of("uq_call_event_domain_id", "uq_call_event_sequence")
                            .contains(server.getClass().getMethod("getConstraint").invoke(server));
                } catch (ReflectiveOperationException unavailable) { return false; }
            }
        }
        return false;
    }
}
