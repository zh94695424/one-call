package com.onecall.core.ivr.internal.activationconfirm;

import com.onecall.core.activation_consent.ivrconfirmation.IvrActivationConfirmation;
import com.onecall.core.entitlement_metering.ivractivationtrial.IvrActivationTrial;
import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher;
import com.onecall.core.ivr.internal.inboundresolve.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

public final class DefaultIvrActivationConfirmService implements IvrActivationConfirmService {
    private final TransactionTemplate write;
    private final TransactionTemplate read;
    private final IvrInboundResolveRepository inbound;
    private final IvrActivationConfirmRepository repository;
    private final IvrSubjectIdentity subjects;
    private final IvrActivationConfirmation activations;
    private final IvrActivationTrial trial;
    private final IvrCallUsageReservation usage;
    private final OutboundTaskPhoneCipher phones;
    private final IvrInboundProviders.NumberIndex numbers;
    private final IvrInboundProviders.ApprovedInputs inputs;
    private final IvrInboundDecisionCodec codec;
    private static final class Restart extends RuntimeException { }
    public DefaultIvrActivationConfirmService(TransactionTemplate write, TransactionTemplate read,
            IvrInboundResolveRepository inbound, IvrActivationConfirmRepository repository, IvrSubjectIdentity subjects,
            IvrActivationConfirmation activations, IvrActivationTrial trial, IvrCallUsageReservation usage,
            OutboundTaskPhoneCipher phones, IvrInboundProviders.NumberIndex numbers, IvrInboundProviders.ApprovedInputs inputs,
            IvrInboundDecisionCodec codec) {
        this.write = write; this.read = read; this.inbound = inbound; this.repository = repository; this.subjects = subjects;
        this.activations = activations; this.trial = trial; this.usage = usage; this.phones = phones;
        this.numbers = numbers; this.inputs = inputs; this.codec = codec;
    }
    @Override public Decision confirmIvrActivation(Invocation invocation) {
        IvrActivationConfirmSemantics.validate(invocation);
        String caller = invocation.confirmation().line().observation() == IvrInboundProviders.CallerObservation.TRUSTED
                ? hmac(invocation.confirmation().line().canonicalCaller()) : null;
        String access = hmac(invocation.confirmation().line().canonicalAccessNumber());
        for (int attempt = 0; attempt < 2; attempt++) {
            var completed = new AtomicReference<IvrActivationConfirmRepository.Frozen>();
            try {
                return Objects.requireNonNull(write.execute(status -> execute(invocation, caller, access, status, false, completed)));
            } catch (TransactionException uncertain) {
                if (completed.get() == null) throw IvrInboundResolveException.unavailable();
                try { return Objects.requireNonNull(read.execute(status -> execute(invocation, caller, access, status, true, completed))); }
                catch (RuntimeException inconclusive) { throw IvrInboundResolveException.unavailable(); }
            } catch (RuntimeException failure) {
                if (attempt == 0 && (failure instanceof Restart || uniqueRace(failure))) continue;
                if (failure instanceof IvrInboundResolveException known) throw known;
                throw IvrInboundResolveException.unavailable();
            }
        }
        throw IvrInboundResolveException.unavailable();
    }
    private Decision execute(Invocation invocation, String caller, String access, TransactionStatus status,
            boolean readOnly, AtomicReference<IvrActivationConfirmRepository.Frozen> completed) {
        Witness witness = inbound.begin(readOnly);
        Object restartSavepoint = null;
        try {
            if (!readOnly) restartSavepoint = status.createSavepoint();
            IvrSubjectIdentity.Identity subject = null;
            if (caller != null) {
                inbound.lock("ivr.caller:" + caller);
                inbound.lock("subject_number.number:" + caller);
                subject = subjects.discover(caller, subjectWitness(witness));
                if (subject == null || subject.status() != IvrSubjectIdentity.Status.ACTIVE || subject.subjectId() == null || subject.bindingId() == null) throw IvrInboundResolveException.conflict();
                inbound.lock("subject_number.subject:" + subject.subjectId());
                var current = subjects.discover(caller, subjectWitness(witness));
                if (!subject.equals(current)) throw new Restart();
            }
            Session session = inbound.session(invocation.callId(), !readOnly).orElseThrow(IvrInboundResolveException::conflict);
            Call call = inbound.call(invocation.callId(), !readOnly).orElseThrow(IvrInboundResolveException::conflict);
            var head = subject == null || readOnly ? null : activations.lockServiceActivation(subject.subjectId(), activationWitness(witness));
            verifyParents(invocation, caller, subject, session, call);
            var sessionState = repository.sessionState(session.id());
            if (sessionState.confirmedSubjectId() != null && !Objects.equals(session.subjectId(), sessionState.confirmedSubjectId())) throw IvrInboundResolveException.conflict();
            var original = inbound.decision(invocation.callId()).orElseThrow(IvrInboundResolveException::unavailable);
            var originalCommand = new IvrInboundResolveService.Command(invocation.callId(), "INBOUND_RESOLVE", session.protocolVersion(), session.promptVersion());
            String originalFingerprint = IvrInboundResolveSemantics.fingerprint(originalCommand, session.id(), caller, access,
                    session.subjectId(), subject == null ? null : subject.bindingId(), invocation.confirmation().line().entryMode(), session.nodeId());
            if (!originalFingerprint.equals(original.fingerprint())) throw IvrInboundResolveException.conflict();
            var origin = codec.open(original, new IvrInboundDecisionCodec.Identity(session.id(), caller, session.subjectId(),
                    subject == null ? null : subject.bindingId(), invocation.confirmation().line().entryMode(), session.nodeId(), session.protocolVersion()));
            if (subject != null && repository.hasOpenCurrentBindingRisk(subject.bindingId(), witness)) throw IvrInboundResolveException.conflict();
            String fingerprint = IvrActivationConfirmSemantics.fingerprint(invocation, session.subjectId(), subject == null ? null : subject.bindingId(), caller, access);
            var identity = new IvrInboundDecisionCodec.ConfirmationIdentity(session.id(), caller, session.subjectId(),
                    subject == null ? null : subject.bindingId(), invocation.confirmation().line().entryMode(), session.nodeId(), session.protocolVersion(),
                    invocation.confirmation().line().serviceId(), invocation.confirmation().confirmedSubjectId());
            if (readOnly) {
                var candidate = completed.get();
                var frozen = repository.decision(invocation.callId()).orElseThrow(IvrInboundResolveException::unavailable);
                if (candidate == null || !invocation.command().eventId().equals(frozen.sourceEventId())
                        || !candidate.stored().id().equals(frozen.stored().id()) || !candidate.stored().sha256().equals(frozen.stored().sha256())
                        || !fingerprint.equals(frozen.stored().fingerprint())) throw IvrInboundResolveException.unavailable();
                verifyPrompt(invocation, session);
                return codec.openConfirmation(frozen.stored(), identity);
            }
            var discovered = caller == null ? List.<Candidate>of() : inbound.tasks(caller, false);
            lockAccess(discovered, subject);
            var receipt = repository.begin(invocation.command().eventId(), fingerprint);
            if ("CONFLICT".equals(receipt.outcome())) throw IvrInboundResolveException.conflict();
            var frozen = repository.decision(invocation.callId());
            if ("REPLAY".equals(receipt.outcome())) {
                var stored = frozen.orElseThrow(IvrInboundResolveException::unavailable).stored();
                if (!"ACTIVATION_CONFIRMATION".equals(receipt.resultType()) || !stored.id().equals(receipt.resultId())
                        || !Objects.equals(stored.sha256(), receipt.sha256()) || receipt.snapshot() == null
                        || !tools.jackson.databind.json.JsonMapper.builder().build().readTree(receipt.snapshot()).equals(
                                tools.jackson.databind.json.JsonMapper.builder().build().readTree(stored.snapshot()))) throw IvrInboundResolveException.unavailable();
                if (!fingerprint.equals(stored.fingerprint())) throw IvrInboundResolveException.conflict();
                verifyPrompt(invocation, session);
                return codec.openConfirmation(stored, identity);
            }
            if (!"NEW".equals(receipt.outcome())) throw IvrInboundResolveException.unavailable();
            if (frozen.isPresent()) {
                if (!fingerprint.equals(frozen.get().stored().fingerprint())) throw IvrInboundResolveException.conflict();
                verifyPrompt(invocation, session);
                Decision replay = codec.openConfirmation(frozen.get().stored(), identity);
                repository.complete(receipt, frozen.get().stored());
                return replay;
            }
            if ("CONFIRMED".equals(session.status()) || sessionState.confirmedAt() != null || sessionState.confirmedSubjectId() != null) throw IvrInboundResolveException.unavailable();
            verifyPrompt(invocation, session);
            CallerState callerState = head != null && "SUSPENDED".equals(head.status()) ? CallerState.SUSPENDED
                    : head != null && "ACTIVE".equals(head.status()) ? CallerState.ACTIVE
                    : subject != null && (subject.ownerAccountId() != null || subject.ownerOrganizationId() != null) ? CallerState.INACTIVE : CallerState.UNREGISTERED;
            Decision result;
            if (subject == null || origin.action() != Action.GUIDE_ACTIVATION || !"RECEIVED".equals(session.status())
                    || !"1".equals(invocation.confirmation().confirmationKey())) result = refusal(invocation, Action.REJECT, "CONFIRMATION_NOT_ALLOWED", callerState);
            else if (inbound.competing(invocation.callId(), caller, subject.subjectId())) result = refusal(invocation, Action.REJECT_CALL_IN_PROGRESS, "CALL_IN_PROGRESS", callerState);
            else if (!"ACTIVE".equals(call.status()) || call.startedAt() != null || call.taskId() != null) result = refusal(invocation, Action.REJECT, "CONFIRMATION_NOT_ALLOWED", callerState);
            else if (callerState == CallerState.SUSPENDED) result = refusal(invocation, Action.REJECT_SUSPENDED, "ACTIVATION_SUSPENDED", callerState);
            else {
                var command = invocation.command();
                var accepted = activations.recordActivationConfirmation(new IvrActivationConfirmation.Confirmation(command.eventId(), invocation.callId(), session.id(), subject.subjectId(),
                        invocation.confirmation().confirmedSubjectId(), session.promptVersion(), command.policyCode(), command.policyVersion(), command.promptVersion(), command.contentSha256(), command.decision(),
                        invocation.confirmation().confirmationKey(), invocation.confirmation().confirmationContent()), head, activationWitness(witness));
                if (accepted == null || accepted.outcome() == null) throw IvrInboundResolveException.unavailable();
                if (accepted.outcome() == IvrActivationConfirmation.Outcome.CONSENT_REQUIRED) {
                    repository.guide(session.id(), sessionState.revision());
                    result = refusal(invocation, Action.GUIDE_ACTIVATION, "CONSENT_REQUIRED", callerState);
                } else if (accepted.outcome() == IvrActivationConfirmation.Outcome.CONFIRMATION_NOT_ALLOWED)
                    result = refusal(invocation, Action.REJECT, "CONFIRMATION_NOT_ALLOWED", callerState);
                else {
                    if (accepted.consentRecordId() == null || accepted.confirmationAnchorId() == null || !"ACTIVE".equals(accepted.activationStatus())
                            || accepted.activationRevision() == null || accepted.trialPolicyVersionId() == null) throw IvrInboundResolveException.unavailable();
                    var issued = trial.issueFirstTrial(new IvrActivationTrial.TrialCommand(subject.subjectId(), accepted.trialPolicyVersionId(), command.eventId(), trialFingerprint(invocation, subject.subjectId(), accepted.trialPolicyVersionId())),
                            new IvrActivationTrial.Witness(witness.login(), witness.pid(), witness.transactionId()));
                    if (issued == null) throw IvrInboundResolveException.unavailable();
                    Object savepoint = status.createSavepoint();
                    var configuration = IvrInboundProviders.required(inputs.current());
                    var tasks = inbound.tasks(caller, true);
                    if (!sameAccessKeys(discovered, tasks)) throw new Restart();
                    final Call capturedCall = call;
                    var selected = new IvrCallActionSelector().select(new IvrCallActionSelector.Context(IvrCallActionSelector.Mode.POST_ACTIVATION,
                            inbound, usage, phones, witness, subject.subjectId(), subject.bindingId(), subject.ownerAccountId() != null || subject.ownerOrganizationId() != null,
                            caller, "ACTIVE", true, true, inbound.competing(invocation.callId(), caller, subject.subjectId()), false, tasks, configuration.authorization(),
                            selection -> capturedCall, (candidate, currentCall) -> inbound.claim(candidate, currentCall) && inbound.link(candidate, currentCall)), status, savepoint);
                    var selection = selected.selection();
                    var reservation = selected.reservation();
                    result = new Decision(UUID.randomUUID(), invocation.callId(), "ACTIVATION_NEXT_ACTION", selection.action(), selection.callerState(), selection.taskMatch(), selection.reason(),
                            reservation == null ? selected.preview().availableUnits() : reservation.availableUnits(), reservation == null ? selected.preview().balanceAsOf() : reservation.balanceAsOf(),
                            reservation == null ? null : reservation.reservationId(), reservation == null ? null : reservation.authorizedUnits(), reservation == null ? null : reservation.authorizationExpiresAt(), inbound.time(), selected.task());
                    repository.confirm(session.id(), subject.subjectId(), sessionState.revision());
                    if (reservation != null) inbound.appendClaim(selected.candidate(), invocation.callId(), reservation.reservationId());
                }
            }
            var stored = codec.sealConfirmation(result, identity, fingerprint);
            repository.freeze(stored, invocation.command().eventId(), invocation.confirmation().line().serviceId(), invocation.traceId());
            repository.complete(receipt, stored);
            completed.set(new IvrActivationConfirmRepository.Frozen(stored, invocation.command().eventId()));
            return result;
        } catch (RuntimeException failure) {
            if (restartSavepoint != null && uniqueRace(failure)) {
                status.rollbackToSavepoint(restartSavepoint);
                status.releaseSavepoint(restartSavepoint);
                status.setRollbackOnly();
            }
            throw failure;
        } finally { inbound.restore(witness); }
    }
    private Decision refusal(Invocation invocation, Action action, String reason, CallerState caller) {
        var at = inbound.time();
        return new Decision(UUID.randomUUID(), invocation.callId(), "ACTIVATION_NEXT_ACTION", action, caller, TaskMatch.NONE, reason, 0, at, null, null, null, at, null);
    }
    private void verifyPrompt(Invocation invocation, Session session) {
        if (!Objects.equals(session.promptVersion(), invocation.confirmation().line().promptVersion())) throw IvrInboundResolveException.unavailable();
    }
    private void verifyParents(Invocation invocation, String caller, IvrSubjectIdentity.Identity subject, Session session, Call call) {
        var line = invocation.confirmation().line();
        UUID subjectId = subject == null ? null : subject.subjectId();
        if (!session.id().equals(invocation.confirmation().sessionId()) || !Objects.equals(subjectId, session.subjectId())
                || !Objects.equals(subjectId, invocation.confirmation().confirmedSubjectId()) || !Objects.equals(caller, session.callerHmac())
                || session.trusted() != (caller != null) || !session.callId().equals(invocation.callId())
                || !session.nodeId().equals(line.nodeId()) || !session.protocolVersion().equals(line.protocolVersion())
                || !session.accessMask().equals(IvrInboundResolveSemantics.mask(line.canonicalAccessNumber()))
                || !call.sessionId().equals(session.id()) || !call.callId().equals(session.callId()) || !Objects.equals(call.subjectId(), subjectId)
                || !Objects.equals(call.callerHmac(), caller) || !call.nodeId().equals(session.nodeId())
                || !call.protocolVersion().equals(session.protocolVersion()) || !call.accessMask().equals(session.accessMask())) throw IvrInboundResolveException.conflict();
        if (caller == null && (!session.callerlessShape() || !call.callerlessShape() || call.taskId() != null || call.startedAt() != null)) throw IvrInboundResolveException.conflict();
    }
    private String hmac(String number) {
        try {
            String value = IvrInboundProviders.required(numbers.hmac(IvrInboundResolveSemantics.normalize(number)));
            if (!value.matches("[0-9a-f]{64}")) throw IvrInboundResolveException.unavailable();
            return value;
        } catch (RuntimeException failure) { throw IvrInboundResolveException.unavailable(); }
    }
    private static IvrSubjectIdentity.Witness subjectWitness(Witness witness) { return new IvrSubjectIdentity.Witness(witness.login(), witness.pid(), witness.transactionId()); }
    private static IvrActivationConfirmation.Witness activationWitness(Witness witness) { return new IvrActivationConfirmation.Witness(witness.login(), witness.pid(), witness.transactionId()); }
    private void lockAccess(List<Candidate> tasks, IvrSubjectIdentity.Identity subject) {
        var organizations = new TreeSet<String>(); var memberships = new TreeSet<String>(); var accounts = new TreeSet<String>();
        if (subject != null) { if (subject.ownerOrganizationId() != null) organizations.add(subject.ownerOrganizationId().toString()); if (subject.ownerAccountId() != null) accounts.add(subject.ownerAccountId().toString()); }
        for (var task : tasks) {
            if (task.ownerOrganizationId() != null) { organizations.add(task.ownerOrganizationId().toString()); memberships.add(task.ownerOrganizationId() + ":" + task.creatorId()); }
            accounts.add(task.creatorId().toString()); if (task.ownerAccountId() != null) accounts.add(task.ownerAccountId().toString());
        }
        organizations.forEach(value -> inbound.lock("organization_access.organization:" + value));
        memberships.forEach(value -> inbound.lock("organization_access.membership:" + value));
        accounts.forEach(value -> inbound.lock("customer_iam.account:" + value));
    }
    private static boolean sameAccessKeys(List<Candidate> before, List<Candidate> after) {
        return before.stream().map(task -> Arrays.asList(task.id(), task.creatorId(), task.ownerOrganizationId(), task.ownerAccountId())).toList()
                .equals(after.stream().map(task -> Arrays.asList(task.id(), task.creatorId(), task.ownerOrganizationId(), task.ownerAccountId())).toList());
    }
    private static String trialFingerprint(Invocation invocation, UUID subjectId, UUID policyId) {
        var fields = new TreeMap<String, Object>();
        fields.put("callId", invocation.callId()); fields.put("sessionId", invocation.confirmation().sessionId()); fields.put("confirmedSubjectId", subjectId);
        fields.put("policyVersionId", policyId); fields.put("policyCode", invocation.command().policyCode()); fields.put("policyVersion", invocation.command().policyVersion());
        fields.put("promptVersion", invocation.command().promptVersion()); fields.put("sourceActionDomain", "IVR_CONFIRM"); fields.put("sourceActionEventId", invocation.command().eventId());
        return OutboundCallTaskSemantics.sha256(OutboundCallTaskSemantics.canonical(fields));
    }
    private static boolean uniqueRace(Throwable failure) {
        for (Throwable current = failure; current != null; current = current.getCause()) {
            if (current instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState())) {
                try {
                    Object server = current.getClass().getMethod("getServerErrorMessage").invoke(current);
                    Object name = server.getClass().getMethod("getConstraint").invoke(server);
                    return Set.of("uq_ivr_decision_call_purpose", "uq_service_activation_subject", "uq_consent_event", "uq_activation_transition_action", "uq_activation_transition_revision", "uq_trial_grant_subject", "uq_trial_grant_source").contains(name);
                } catch (ReflectiveOperationException unavailable) { return false; }
            }
        }
        return false;
    }
}
