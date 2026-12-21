package com.onecall.core.ivr.internal.inboundresolve;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskProviderResult;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemantics.*;
import com.onecall.core.subject_number.ivrinbound.IvrSubjectIdentity;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

public final class DefaultIvrInboundResolveService implements IvrInboundResolveService {
    private final TransactionTemplate write;
    private final TransactionTemplate read;
    private final IvrInboundResolveRepository repository;
    private final IvrSubjectIdentity subjects;
    private final IvrCallUsageReservation usage;
    private final OutboundTaskPhoneCipher phones;
    private final IvrInboundProviders.NumberIndex numbers;
    private final IvrInboundProviders.ApprovedInputs inputs;
    private final IvrInboundDecisionCodec codec;

    public DefaultIvrInboundResolveService(TransactionTemplate write, TransactionTemplate read,
            IvrInboundResolveRepository repository, IvrSubjectIdentity subjects, IvrCallUsageReservation usage,
            OutboundTaskPhoneCipher phones, IvrInboundProviders.NumberIndex numbers,
            IvrInboundProviders.ApprovedInputs inputs, IvrInboundDecisionCodec codec) {
        this.write = write; this.read = read; this.repository = repository; this.subjects = subjects;
        this.usage = usage; this.phones = phones; this.numbers = numbers; this.inputs = inputs; this.codec = codec;
    }

    @Override public Decision resolve(Invocation invocation) {
        IvrInboundResolveSemantics.validate(invocation);
        boolean trusted = invocation.facts().observation() == IvrInboundProviders.CallerObservation.TRUSTED;
        String caller = trusted ? hmac(invocation.facts().canonicalCaller()) : null;
        String access = hmac(invocation.facts().canonicalAccessNumber());
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                return Objects.requireNonNull(write.execute(status -> execute(invocation, caller, access, status, false)));
            } catch (TransactionException uncertain) {
                // A transaction manager may have lost the commit acknowledgement. Never resend a write.
                try { return Objects.requireNonNull(read.execute(status -> execute(invocation, caller, access, status, true))); }
                catch (RuntimeException inconclusive) { throw IvrInboundResolveException.unavailable(); }
            } catch (RuntimeException failure) {
                if (attempt == 0 && (failure instanceof IdentityRestart || uniqueRace(failure))) continue;
                if (failure instanceof IvrInboundResolveException known) throw known;
                throw IvrInboundResolveException.unavailable();
            }
        }
        throw IvrInboundResolveException.unavailable();
    }
    private static final class IdentityRestart extends RuntimeException { }
    private static boolean uniqueRace(Throwable failure) {
        for (Throwable current = failure; current != null; current = current.getCause()) {
            if (current instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState())) {
                try {
                    Object server = current.getClass().getMethod("getServerErrorMessage").invoke(current);
                    Object name = server.getClass().getMethod("getConstraint").invoke(server);
                    return Set.of("uq_ivr_decision_call_purpose", "uq_inbound_session_call", "uq_call_record_call",
                            "uq_binding_active_number").contains(name);
                } catch (ReflectiveOperationException unavailable) { return false; }
            }
        }
        return false;
    }
    private Decision execute(Invocation invocation, String caller, String access, TransactionStatus status, boolean readOnly) {
        Witness witness = repository.begin(readOnly);
        if (caller != null && !readOnly) repository.lock("ivr.caller:" + caller);
        var stored = repository.decision(invocation.command().callId());
        if (stored.isPresent()) {
            Session session = repository.session(invocation.command().callId(), false).orElseThrow(IvrInboundResolveException::conflict);
            Call call = repository.call(invocation.command().callId(), false).orElseThrow(IvrInboundResolveException::conflict);
            IvrSubjectIdentity.Identity current = caller == null ? null : subjects.discover(caller, subjectWitness(witness));
            if (current != null && current.status() != IvrSubjectIdentity.Status.ACTIVE) throw IvrInboundResolveException.conflict();
            verifyParents(invocation, caller, current, session, call);
            String fingerprint = fingerprint(invocation, session, caller, access, current);
            if (!stored.get().fingerprint().equals(fingerprint)) throw IvrInboundResolveException.conflict();
            Decision result = codec.open(stored.get(), identity(invocation, session, caller, current));
            repository.restore(witness);
            return result;
        }
        if (readOnly) throw IvrInboundResolveException.unavailable();
        var configuration = IvrInboundProviders.required(inputs.current());
        IvrInboundResolveSemantics.text(configuration.promptVersion(), 64);
        if (invocation.command().promptVersion() != null && !invocation.command().promptVersion().equals(configuration.promptVersion()))
            throw IvrInboundResolveException.conflict();
        if (caller == null) return callerless(invocation, access, configuration, witness);
        String ciphertext = sealPhone(invocation.facts().canonicalCaller());
        repository.lock("subject_number.number:" + caller);
        var subject = subjects.findOrCreate(new IvrSubjectIdentity.ObservedNumber(invocation.facts().numberType(), ciphertext,
                caller, IvrInboundResolveSemantics.mask(invocation.facts().canonicalCaller())), subjectWitness(witness));
        if (subject.status() == IvrSubjectIdentity.Status.CONFLICT || subject.subjectId() == null) throw IvrInboundResolveException.unavailable();
        repository.lock("subject_number.subject:" + subject.subjectId());
        Session session = repository.session(invocation.command().callId(), true).orElse(null);
        Call call = repository.call(invocation.command().callId(), true).orElse(null);
        if (session != null) verifyParents(invocation, caller, subject, session, call);
        if (session == null && call != null) throw IvrInboundResolveException.conflict();
        if (session == null) session = repository.createSession(invocation, subject.subjectId(), ciphertext, caller, configuration.promptVersion());
        var reread = subjects.discover(caller, subjectWitness(witness));
        boolean binding = reread.status() == IvrSubjectIdentity.Status.ACTIVE
                && Objects.equals(subject.subjectId(), reread.subjectId()) && Objects.equals(subject.bindingId(), reread.bindingId());
        if (binding) subject = reread;
        String activation = repository.activation(subject.subjectId());
        boolean consent = repository.consent(subject.subjectId(), configuration);
        boolean competing = repository.competing(invocation.command().callId(), caller, subject.subjectId());
        boolean unresolved = call != null && (!"ACTIVE".equals(call.status()) || call.startedAt() != null || call.taskId() != null);
        var discovered = repository.tasks(caller, false);
        lockAccess(discovered);
        var tasks = repository.tasks(caller, true);
        if (!sameAccessKeys(discovered, tasks)) throw new IdentityRestart();
        boolean expired = false;
        var live = new ArrayList<Candidate>();
        for (Candidate task : tasks) {
            if ("PENDING".equals(task.status()) && repository.expire(task)) expired = true;
            else live.add(task);
        }
        Candidate candidate = live.size() == 1 ? live.getFirst() : null;
        String denial = candidate == null ? null : repository.access(candidate, subject.subjectId(), subject.bindingId());
        var preview = usage.preview(subject.subjectId(), configuration.authorization(), usageWitness(witness));
        var predicates = new Predicates(true, competing, unresolved, activation,
                subject.ownerAccountId() != null || subject.ownerOrganizationId() != null, consent, binding, denial,
                live.size() > 1, candidate == null ? null : candidate.status(), expired,
                preview.denial() == IvrCallUsageReservation.Denial.NONE ? null : preview.denial().name(), preview.availableUnits() > 0);
        Selection selection = IvrInboundResolveSemantics.select(predicates);
        if (call == null) call = repository.createCall(session, ciphertext, IvrInboundResolveSemantics.mask(invocation.facts().canonicalCaller()),
                terminal(selection.action()), selection.reason());
        IvrCallUsageReservation.Reservation reservation = null;
        if (selection.action() == Action.DIAL_TASK_CALLEE) {
            Object savepoint = status.createSavepoint();
            if (repository.claim(candidate, call) && repository.link(candidate, call))
                reservation = usage.reserve(call.callId(), subject.subjectId(), configuration.authorization(), preview, usageWitness(witness));
            if (reservation == null || reservation.denial() != IvrCallUsageReservation.Denial.NONE) {
                status.rollbackToSavepoint(savepoint);
                var remaining = repository.tasks(caller, false); // One bounded reread; never select a replacement.
                Call currentCall = repository.call(call.callId(), false).orElseThrow(IvrInboundResolveException::unavailable);
                Candidate original = null;
                for (Candidate observed : remaining) if (observed.id().equals(candidate.id())) original = observed;
                boolean contradiction = remaining.size() > 1 || currentCall.taskId() != null
                        || original != null && original.claimedCallId() != null;
                if (contradiction) selection = new Selection(Action.REJECT, "TASK_CONFLICT", selection.callerState(), TaskMatch.CONFLICT);
                else if (reservation != null) selection = new Selection(
                        reservation.denial() == IvrCallUsageReservation.Denial.NO_AVAILABLE_ENTITLEMENT ? Action.GUIDE_PURCHASE : Action.REJECT,
                        reservation.denial() == IvrCallUsageReservation.Denial.NO_AVAILABLE_ENTITLEMENT ? "NO_AVAILABLE_ENTITLEMENT" : "DATA_INTEGRITY",
                        selection.callerState(), TaskMatch.REJECTED);
                else if (original != null && remaining.size() == 1 && "PENDING".equals(original.status())
                        && !original.expiresAt().isAfter(repository.time()) && repository.expire(original)
                        && preview.denial() == IvrCallUsageReservation.Denial.NONE && preview.availableUnits() > 0)
                    selection = new Selection(Action.ENTER_CALLEE, "TASK_EXPIRED", selection.callerState(), TaskMatch.EXPIRED);
                else selection = new Selection(Action.REJECT, "TASK_UNAVAILABLE", selection.callerState(), TaskMatch.REJECTED);
                reservation = null;
            }
            status.releaseSavepoint(savepoint);
        }
        if (terminal(selection.action())) repository.reject(session, call, selection.reason());
        Task safeTask = candidate != null && denial == null && binding && consent && "ACTIVE".equals(activation) && !competing && !unresolved ? new Task(candidate.taskId(), candidate.businessType(), candidate.calleeMasked(),
                reservation == null ? null : openPhone(candidate.calleeCiphertext())) : null;
        Decision result = decision(invocation, selection, preview.availableUnits(), preview.balanceAsOf(), reservation, safeTask);
        var frozen = codec.seal(result, identity(invocation, session, caller, subject), fingerprint(invocation, session, caller, access, subject));
        repository.freeze(frozen);
        if (reservation != null) repository.appendClaim(candidate, call.callId(), reservation.reservationId());
        repository.audit(frozen, invocation.facts().serviceId(), invocation.traceId());
        repository.restore(witness);
        return result;
    }
    private Decision callerless(Invocation invocation, String access, IvrInboundProviders.ApprovedConfiguration configuration, Witness witness) {
        Session session = repository.session(invocation.command().callId(), true).orElse(null);
        Call call = repository.call(invocation.command().callId(), true).orElse(null);
        // A pre-existing callerless parent without its immutable result is never adopted.
        if (session != null || call != null) throw IvrInboundResolveException.conflict();
        session = repository.createSession(invocation, null, null, null, configuration.promptVersion());
        call = repository.createCall(session, null, null, true, "CALLER_UNTRUSTED");
        var selection = new Selection(Action.REJECT, "CALLER_UNTRUSTED", CallerState.UNREGISTERED, TaskMatch.NONE);
        Decision result = decision(invocation, selection, 0, repository.time(), null, null);
        var stored = codec.seal(result, identity(invocation, session, null, null), fingerprint(invocation, session, null, access, null));
        repository.freeze(stored);
        repository.audit(stored, invocation.facts().serviceId(), invocation.traceId());
        repository.restore(witness);
        return result;
    }
    private Decision decision(Invocation invocation, Selection selection, int available, Instant balanceAt,
            IvrCallUsageReservation.Reservation reservation, Task task) {
        return new Decision(UUID.randomUUID(), invocation.command().callId(), selection.action(), selection.callerState(), selection.taskMatch(),
                selection.reason(), reservation == null ? available : reservation.availableUnits(), reservation == null ? balanceAt : reservation.balanceAsOf(),
                reservation == null ? null : reservation.reservationId(), reservation == null ? null : reservation.authorizedUnits(),
                reservation == null ? null : reservation.authorizationExpiresAt(), repository.time(), task);
    }
    private static boolean terminal(Action action) { return Set.of(Action.REJECT, Action.REJECT_CALL_IN_PROGRESS, Action.REJECT_SUSPENDED).contains(action); }
    private void verifyParents(Invocation invocation, String caller, IvrSubjectIdentity.Identity subject, Session session, Call call) {
        UUID subjectId = subject == null ? null : subject.subjectId();
        if (!Objects.equals(caller, session.callerHmac()) || !Objects.equals(subjectId, session.subjectId())
                || session.trusted() != (caller != null) || !session.callId().equals(invocation.command().callId())
                || !session.nodeId().equals(invocation.facts().nodeId()) || !session.protocolVersion().equals(invocation.command().protocolVersion())
                || !session.accessMask().equals(IvrInboundResolveSemantics.mask(invocation.facts().canonicalAccessNumber()))
                || invocation.command().promptVersion() != null && !invocation.command().promptVersion().equals(session.promptVersion())) throw IvrInboundResolveException.conflict();
        if (call != null && (!call.sessionId().equals(session.id()) || !Objects.equals(call.subjectId(), subjectId)
                || !Objects.equals(call.callerHmac(), caller) || !call.callId().equals(session.callId()) || !call.nodeId().equals(session.nodeId())
                || !call.protocolVersion().equals(session.protocolVersion()) || !call.accessMask().equals(session.accessMask()))) throw IvrInboundResolveException.conflict();
        if (caller == null && (!"REJECTED".equals(session.status()) || call == null || !"REJECTED".equals(call.status())
                || call.taskId() != null || call.startedAt() != null || !session.callerlessShape() || !call.callerlessShape())) throw IvrInboundResolveException.conflict();
    }
    private String hmac(String number) {
        try {
            String value = IvrInboundProviders.required(numbers.hmac(IvrInboundResolveSemantics.normalize(number)));
            if (!value.matches("[0-9a-f]{64}")) throw IvrInboundResolveException.unavailable();
            return value;
        } catch (RuntimeException failure) { throw IvrInboundResolveException.unavailable(); }
    }
    private String sealPhone(String number) {
        byte[] plain = number.getBytes(StandardCharsets.UTF_8);
        byte[] opened = null;
        try {
            var sealed = phone(phones.seal(plain, OutboundTaskPhoneCipher.Purpose.PHONE_NUMBER, OutboundTaskPhoneCipher.DataClass.D06));
            if (sealed.envelope() == null || !sealed.envelope().matches("v1\\.[A-Za-z0-9._:/-]+\\.[A-Za-z0-9_-]+")) throw IvrInboundResolveException.unavailable();
            opened = phone(phones.open(sealed, OutboundTaskPhoneCipher.Purpose.PHONE_NUMBER, OutboundTaskPhoneCipher.DataClass.D06));
            if (!java.security.MessageDigest.isEqual(plain, opened)) throw IvrInboundResolveException.unavailable();
            return sealed.envelope();
        } finally { Arrays.fill(plain, (byte) 0); if (opened != null) Arrays.fill(opened, (byte) 0); }
    }
    private String openPhone(String ciphertext) {
        byte[] opened = null;
        try {
            opened = phone(phones.open(new OutboundTaskPhoneCipher.SealedPhone(ciphertext), OutboundTaskPhoneCipher.Purpose.PHONE_NUMBER, OutboundTaskPhoneCipher.DataClass.D06));
            if (opened.length > 128) throw IvrInboundResolveException.unavailable();
            String result = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(opened)).toString();
            if (!result.equals(IvrInboundResolveSemantics.normalize(result))) throw IvrInboundResolveException.unavailable();
            return result;
        } catch (java.nio.charset.CharacterCodingException failure) { throw IvrInboundResolveException.unavailable(); }
        finally { if (opened != null) Arrays.fill(opened, (byte) 0); }
    }
    private static <T> T phone(OutboundTaskProviderResult<T> result) {
        if (result instanceof OutboundTaskProviderResult.Available<T> available && available.value() != null) return available.value();
        throw IvrInboundResolveException.unavailable();
    }
    private static IvrSubjectIdentity.Witness subjectWitness(Witness witness) { return new IvrSubjectIdentity.Witness(witness.login(), witness.pid(), witness.transactionId()); }
    private static IvrCallUsageReservation.Witness usageWitness(Witness witness) { return new IvrCallUsageReservation.Witness(witness.login(), witness.pid(), witness.transactionId()); }
    private static IvrInboundDecisionCodec.Identity identity(Invocation invocation, Session session, String caller, IvrSubjectIdentity.Identity subject) {
        return new IvrInboundDecisionCodec.Identity(session.id(), caller, subject == null ? null : subject.subjectId(), subject == null ? null : subject.bindingId(),
                invocation.facts().entryMode(), session.nodeId(), session.protocolVersion());
    }
    private static String fingerprint(Invocation invocation, Session session, String caller, String access, IvrSubjectIdentity.Identity subject) {
        return IvrInboundResolveSemantics.fingerprint(invocation.command(), session.id(), caller, access, subject == null ? null : subject.subjectId(),
                subject == null ? null : subject.bindingId(), invocation.facts().entryMode(), invocation.facts().nodeId());
    }
    private void lockAccess(List<Candidate> tasks) {
        tasks.stream().map(Candidate::ownerOrganizationId).filter(Objects::nonNull).distinct().sorted(Comparator.comparing(UUID::toString))
                .forEach(id -> repository.lock("organization_access.organization:" + id));
        tasks.stream().filter(task -> task.ownerOrganizationId() != null)
                .map(task -> "organization_access.membership:" + task.ownerOrganizationId() + ":" + task.creatorId()).distinct().sorted().forEach(repository::lock);
        var accounts = new TreeSet<String>();
        for (var task : tasks) { accounts.add(task.creatorId().toString()); if (task.ownerAccountId() != null) accounts.add(task.ownerAccountId().toString()); }
        accounts.forEach(id -> repository.lock("customer_iam.account:" + id));
    }
    private static boolean sameAccessKeys(List<Candidate> before, List<Candidate> after) {
        // New earlier-rank keys cannot be acquired after a task row lock.
        return before.stream().map(task -> List.of(task.id(), task.creatorId(), task.ownerOrganizationId() == null ? "" : task.ownerOrganizationId(), task.ownerAccountId() == null ? "" : task.ownerAccountId())).toList()
                .equals(after.stream().map(task -> List.of(task.id(), task.creatorId(), task.ownerOrganizationId() == null ? "" : task.ownerOrganizationId(), task.ownerAccountId() == null ? "" : task.ownerAccountId())).toList());
    }
}
