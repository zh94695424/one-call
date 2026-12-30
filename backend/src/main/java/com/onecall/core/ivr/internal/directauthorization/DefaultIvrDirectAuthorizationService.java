package com.onecall.core.ivr.internal.directauthorization;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmRepository;
import com.onecall.core.ivr.internal.inboundresolve.IvrCallActionSelector;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundDecisionCodec;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Call;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Session;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.Witness;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemantics;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

public final class DefaultIvrDirectAuthorizationService implements IvrDirectAuthorizationService {
    private static final class Restart extends RuntimeException { }
    private static final class DecisionRace extends RuntimeException { }
    private final TransactionTemplate write;
    private final TransactionTemplate read;
    private final IvrInboundResolveRepository inbound;
    private final IvrActivationConfirmRepository confirmations;
    private final IvrDirectAuthorizationRepository repository;
    private final IvrSubjectIdentity subjects;
    private final IvrCallUsageReservation usage;
    private final IvrInboundProviders.NumberIndex numbers;
    private final IvrInboundProviders.ApprovedInputs inputs;
    private final IvrInboundDecisionCodec codec;

    public DefaultIvrDirectAuthorizationService(TransactionTemplate write, TransactionTemplate read,
            IvrInboundResolveRepository inbound, IvrActivationConfirmRepository confirmations,
            IvrDirectAuthorizationRepository repository, IvrSubjectIdentity subjects, IvrCallUsageReservation usage,
            IvrInboundProviders.NumberIndex numbers, IvrInboundProviders.ApprovedInputs inputs, IvrInboundDecisionCodec codec) {
        this.write = write; this.read = read; this.inbound = inbound; this.confirmations = confirmations;
        this.repository = repository; this.subjects = subjects; this.usage = usage;
        this.numbers = numbers; this.inputs = inputs; this.codec = codec;
    }
    @Override public Decision authorizeIvrDirectOutbound(Invocation invocation) {
        IvrDirectAuthorizationSemantics.validate(invocation);
        var line = invocation.confirmation().line();
        String caller = line.observation() == IvrInboundProviders.CallerObservation.TRUSTED ? hmac(line.canonicalCaller()) : null;
        String access = hmac(line.canonicalAccessNumber());
        String callee = IvrDirectAuthorizationSemantics.normalizeCallee(invocation.command().callee());
        String fingerprint = IvrDirectAuthorizationSemantics.fingerprint(invocation, caller, access, hmac(callee));
        var candidate = new AtomicReference<IvrDirectAuthorizationRepository.Frozen>();
        for (int attempt = 0; attempt < 2; attempt++) {
            candidate.set(null);
            try {
                return Objects.requireNonNull(write.execute(status -> execute(invocation, caller, access, callee, fingerprint, status, false, candidate)));
            } catch (TransactionException uncertain) {
                if (candidate.get() == null) throw IvrInboundResolveException.unavailable();
                try { return Objects.requireNonNull(read.execute(status -> execute(invocation, caller, access, callee, fingerprint, status, true, candidate))); }
                catch (RuntimeException inconclusive) { throw IvrInboundResolveException.unavailable(); }
            } catch (RuntimeException failure) {
                if (attempt == 0 && (failure instanceof Restart || failure instanceof DecisionRace)) continue;
                if (failure instanceof IvrInboundResolveException known) throw known;
                throw IvrInboundResolveException.unavailable();
            }
        }
        throw IvrInboundResolveException.unavailable();
    }
    private Decision execute(Invocation invocation, String caller, String access, String callee, String fingerprint,
            TransactionStatus status, boolean readOnly, AtomicReference<IvrDirectAuthorizationRepository.Frozen> candidate) {
        Witness witness = inbound.begin(readOnly);
        try {
            var subject = identity(caller, witness);
            Session session = inbound.session(invocation.callId(), !readOnly).orElseThrow(IvrInboundResolveException::conflict);
            Call call = inbound.call(invocation.callId(), !readOnly).orElseThrow(IvrInboundResolveException::conflict);
            parents(invocation, caller, subject, session, call);
            var line = invocation.confirmation().line();
            UUID bindingId = subject == null ? null : subject.bindingId();
            var origin = inbound.decision(invocation.callId()).orElseThrow(IvrInboundResolveException::unavailable);
            String expectedOrigin = IvrInboundResolveSemantics.fingerprint(new IvrInboundResolveService.Command(invocation.callId(),
                    "INBOUND_RESOLVE", session.protocolVersion(), session.promptVersion()), session.id(), caller, access,
                    session.subjectId(), bindingId, line.entryMode(), session.nodeId());
            if (!expectedOrigin.equals(origin.fingerprint())) throw IvrInboundResolveException.conflict();
            var originDecision = codec.open(origin, new IvrInboundDecisionCodec.Identity(session.id(), caller, session.subjectId(),
                    bindingId, line.entryMode(), session.nodeId(), session.protocolVersion()));
            if (caller != null) {
                var current = subjects.discover(caller, subjectWitness(witness));
                if (!Objects.equals(subject, current)) throw new Restart();
                if (confirmations.hasOpenCurrentBindingRisk(bindingId, witness)) throw IvrInboundResolveException.conflict();
            }
            var identity = new IvrInboundDecisionCodec.DirectIdentity(session.id(), caller, session.subjectId(), bindingId,
                    line.entryMode(), session.nodeId(), session.protocolVersion(), line.serviceId());
            var frozen = repository.decision(invocation.callId(), witness);
            if (frozen.isPresent()) {
                var first = frozen.get();
                if (!fingerprint.equals(first.stored().fingerprint())) throw IvrInboundResolveException.conflict();
                Decision result = codec.openDirect(first.stored(), identity);
                if (readOnly) {
                    var expected = candidate.get();
                    if (expected == null || !expected.sourceEventId().equals(first.sourceEventId())
                            || !expected.stored().fingerprint().equals(first.stored().fingerprint())
                            || !expected.stored().ciphertext().equals(first.stored().ciphertext())
                            || expected.stored().keyVersion() != first.stored().keyVersion()
                            || !expected.stored().sha256().equals(first.stored().sha256())
                            || !result.equals(codec.openDirect(expected.stored(), identity))) throw IvrInboundResolveException.unavailable();
                }
                return result;
            }
            if (readOnly) throw IvrInboundResolveException.unavailable();
            if (!Objects.equals(session.promptVersion(), invocation.command().promptVersion())) throw IvrInboundResolveException.unavailable();
            if (subject != null) {
                if (subject.ownerOrganizationId() != null) inbound.lock("organization_access.organization:" + subject.ownerOrganizationId());
                if (subject.ownerAccountId() != null) inbound.lock("customer_iam.account:" + subject.ownerAccountId());
            }
            String ownerDenial = repository.ownerDenial(subject, witness);
            boolean task = call.taskId() != null || repository.hasTask(caller, invocation.callId(), witness);
            boolean chain = validChain(invocation, subject, session, originDecision, witness);
            String activation = subject == null ? null : inbound.activation(subject.subjectId());
            boolean owned = subject != null && (subject.ownerAccountId() != null || subject.ownerOrganizationId() != null);
            CallerState callerState = "SUSPENDED".equals(activation) ? CallerState.SUSPENDED : "ACTIVE".equals(activation)
                    ? CallerState.ACTIVE : owned ? CallerState.INACTIVE : CallerState.UNREGISTERED;
            Decision result;
            if (caller == null) {
                result = refusal(invocation, Action.REJECT, "CALLER_UNTRUSTED", CallerState.UNREGISTERED, inbound.time());
            } else if (!chain || !invocation.confirmation().confirmationAccepted() || task) {
                result = refusal(invocation, Action.REJECT, "CONFIRMATION_NOT_ALLOWED", callerState, inbound.time());
            } else {
                var configuration = IvrInboundProviders.required(inputs.current());
                if (configuration.authorization() == null || !Objects.equals(configuration.promptVersion(), session.promptVersion()))
                    throw IvrInboundResolveException.unavailable();
                boolean consent = subject != null && inbound.consent(subject.subjectId(), configuration);
                boolean competing = inbound.competing(invocation.callId(), caller, session.subjectId());
                boolean unresolved = !"ACTIVE".equals(call.status()) || call.startedAt() != null;
                if (caller != null && !Objects.equals(subject, subjects.discover(caller, subjectWitness(witness)))) throw new Restart();
                if (repository.hasTask(caller, invocation.callId(), witness)) {
                    result = refusal(invocation, Action.REJECT, "CONFIRMATION_NOT_ALLOWED", callerState, inbound.time());
                } else {
                    var selected = new IvrCallActionSelector().selectDirect(new IvrCallActionSelector.DirectContext(inbound, usage, witness,
                            session.subjectId(), caller != null, owned, activation, consent, competing, unresolved, ownerDenial,
                            invocation.callId(), configuration.authorization()), status);
                    var selection = selected.selection();
                    var reservation = selected.reservation();
                    var preview = selected.preview();
                    Instant now = inbound.time();
                    result = new Decision(UUID.randomUUID(), invocation.callId(), "DIRECT_AUTHORIZATION", selection.action(), selection.callerState(),
                            TaskMatch.NONE, selection.reason(), reservation != null ? reservation.availableUnits() : preview == null ? 0 : preview.availableUnits(),
                            reservation != null ? reservation.balanceAsOf() : preview == null ? now : preview.balanceAsOf(),
                            reservation == null ? null : reservation.reservationId(), reservation == null ? null : reservation.authorizedUnits(),
                            reservation == null ? null : reservation.authorizationExpiresAt(), now, null, reservation == null ? null : new Authorization(callee));
                }
            }
            if (result.action() != null && Set.of(Action.REJECT, Action.REJECT_CALL_IN_PROGRESS, Action.REJECT_SUSPENDED).contains(result.action())
                    && !"CONFIRMATION_NOT_ALLOWED".equals(result.reasonCode())) inbound.reject(session, call, result.reasonCode());
            var stored = codec.sealDirect(result, identity, fingerprint);
            Object recovery = status.createSavepoint();
            try { repository.freeze(stored, invocation.command().eventId(), line.serviceId(), invocation.traceId(), witness); }
            catch (RuntimeException failure) {
                if (namedDecisionRace(failure)) {
                    status.rollbackToSavepoint(recovery); status.releaseSavepoint(recovery);
                    throw new DecisionRace();
                }
                throw failure;
            }
            status.releaseSavepoint(recovery);
            candidate.set(new IvrDirectAuthorizationRepository.Frozen(stored, invocation.command().eventId()));
            return result;
        } finally { inbound.restore(witness); }
    }
    private IvrSubjectIdentity.Identity identity(String caller, Witness witness) {
        if (caller == null) return null;
        inbound.lock("ivr.caller:" + caller); inbound.lock("subject_number.number:" + caller);
        var subject = subjects.discover(caller, subjectWitness(witness));
        if (subject == null || subject.status() != IvrSubjectIdentity.Status.ACTIVE || subject.subjectId() == null || subject.bindingId() == null)
            throw IvrInboundResolveException.conflict();
        inbound.lock("subject_number.subject:" + subject.subjectId());
        if (!subject.equals(subjects.discover(caller, subjectWitness(witness)))) throw new Restart();
        return subject;
    }
    private boolean validChain(Invocation invocation, IvrSubjectIdentity.Identity subject, Session session, Decision origin, Witness witness) {
        var next = confirmations.decision(invocation.callId());
        if (origin.action() == Action.ENTER_CALLEE) return next.isEmpty() && !"CONFIRMED".equals(session.status());
        if (origin.action() != Action.GUIDE_ACTIVATION || next.isEmpty() || subject == null || !"CONFIRMED".equals(session.status())) return false;
        var state = confirmations.sessionState(session.id());
        if (!Objects.equals(subject.subjectId(), state.confirmedSubjectId()) || state.confirmedAt() == null) return false;
        var line = invocation.confirmation().line();
        var decision = codec.openConfirmation(next.get().stored(), new IvrInboundDecisionCodec.ConfirmationIdentity(session.id(), session.callerHmac(),
                subject.subjectId(), subject.bindingId(), line.entryMode(), session.nodeId(), session.protocolVersion(), line.serviceId(), subject.subjectId()));
        return decision.action() == Action.ENTER_CALLEE;
    }
    private static void parents(Invocation invocation, String caller, IvrSubjectIdentity.Identity subject, Session session, Call call) {
        var line = invocation.confirmation().line();
        UUID subjectId = subject == null ? null : subject.subjectId();
        if (!session.id().equals(invocation.confirmation().sessionId()) || !Objects.equals(session.subjectId(), subjectId)
                || !Objects.equals(session.callerHmac(), caller) || session.trusted() != (caller != null)
                || !session.callId().equals(invocation.callId()) || !session.nodeId().equals(line.nodeId())
                || !session.protocolVersion().equals(line.protocolVersion()) || !session.accessMask().equals(IvrInboundResolveSemantics.mask(line.canonicalAccessNumber()))
                || !call.sessionId().equals(session.id()) || !call.callId().equals(session.callId()) || !Objects.equals(call.subjectId(), subjectId)
                || !Objects.equals(call.callerHmac(), caller) || !call.nodeId().equals(session.nodeId())
                || !call.protocolVersion().equals(session.protocolVersion()) || !call.accessMask().equals(session.accessMask())) throw IvrInboundResolveException.conflict();
        if (caller == null && (!session.callerlessShape() || !call.callerlessShape() || call.taskId() != null || call.startedAt() != null))
            throw IvrInboundResolveException.conflict();
    }
    private static Decision refusal(Invocation invocation, Action action, String reason, CallerState caller, Instant now) {
        return new Decision(UUID.randomUUID(), invocation.callId(), "DIRECT_AUTHORIZATION", action, caller, TaskMatch.NONE, reason, 0, now, null, null, null, now, null);
    }
    private String hmac(String canonical) {
        try {
            String value = IvrInboundProviders.required(numbers.hmac(canonical));
            if (!value.matches("[0-9a-f]{64}")) throw IvrInboundResolveException.unavailable();
            return value;
        } catch (RuntimeException failure) { throw IvrInboundResolveException.unavailable(); }
    }
    private static IvrSubjectIdentity.Witness subjectWitness(Witness witness) {
        return new IvrSubjectIdentity.Witness(witness.login(), witness.pid(), witness.transactionId());
    }
    static boolean namedDecisionRace(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState())) {
                try {
                    Object server = cause.getClass().getMethod("getServerErrorMessage").invoke(cause);
                    return server != null && Set.of("uq_ivr_decision_call_purpose", "uq_ivr_decision_source")
                            .contains(server.getClass().getMethod("getConstraint").invoke(server));
                } catch (ReflectiveOperationException unavailable) { return false; }
            }
        }
        return false;
    }
}
