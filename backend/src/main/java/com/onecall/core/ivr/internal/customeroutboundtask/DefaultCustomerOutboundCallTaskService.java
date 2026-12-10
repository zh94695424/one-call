package com.onecall.core.ivr.internal.customeroutboundtask;

import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService;
import com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException;
import com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException.Code;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskRepository.*;
import com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay;
import com.onecall.core.activation_consent.outboundtasklock.OutboundTaskActivationLock;
import java.time.Instant;
import java.util.*;
import java.util.function.Supplier;
import org.springframework.transaction.support.TransactionTemplate;

public final class DefaultCustomerOutboundCallTaskService implements CustomerOutboundCallTaskService {
    private final TransactionTemplate write;
    private final TransactionTemplate read;
    private final OutboundCallTaskRepository repository;
    private final OutboundTaskBindingDisplay displays;
    private final OutboundTaskActivationLock activations;
    private final OutboundTaskPhoneCipher cipher;
    private final OutboundTaskDisplaySettings settings;
    public DefaultCustomerOutboundCallTaskService(TransactionTemplate write, TransactionTemplate read,
            OutboundCallTaskRepository repository, OutboundTaskBindingDisplay displays,
            OutboundTaskActivationLock activations, OutboundTaskPhoneCipher cipher, OutboundTaskDisplaySettings settings) {
        this.write = write; this.read = read; this.repository = repository; this.displays = displays;
        this.activations = activations; this.cipher = cipher; this.settings = settings;
    }
    @Override public CreateResult create(CreateCommand command, Caller caller) {
        requireCaller(caller);
        OutboundCallTaskSemantics.validate(command);
        dependencies();
        try {
            try { return transaction(write, false, witness -> createDecision(command, caller, witness, true)); }
            catch (MissingCandidateKeys retry) {
                // Rollback released every lock; rediscover and reacquire in order exactly once.
                return transaction(write, false, witness -> createDecision(command, caller, witness, true));
            }
        }
        catch (OutboundCallTaskException known) { throw known; }
        catch (RuntimeException failure) {
            if (outboxConflict(failure)) throw error(Code.OUTBOUND_TASK_CONFLICT);
            if (knownCreateUnique(failure)) {
                try { return transaction(write, false, witness -> createDecision(command, caller, witness, false)); }
                catch (OutboundCallTaskException known) { throw known; }
                catch (RuntimeException unavailable) { throw classify(unavailable); }
            }
            throw classify(failure);
        }
    }
    private static final class MissingCandidateKeys extends RuntimeException {}
    private CreateResult createDecision(CreateCommand command, Caller caller, Witness witness, boolean insert) {
        var discovered = repository.discoverBinding(command.callerBindingId());
        if (discovered.isEmpty()) { repository.authorizeWorkspace(caller); throw error(Code.FORBIDDEN); }
        Binding binding = discovered.get();
        var callers = new TreeSet<String>(); callers.add(binding.hmac());
        var subjects = new TreeSet<UUID>(Comparator.comparing(UUID::toString)); subjects.add(binding.subjectId());
        for (var task : repository.findLive(binding.hmac(), binding.subjectId())) { callers.add(task.hmac()); subjects.add(task.subjectId()); }
        callers.forEach(repository::lockCaller);
        requireHeld(binding, callers, subjects);
        callers.forEach(repository::lockNumber);
        subjects.forEach(repository::lockSubject);
        requireHeld(binding, callers, subjects);
        var activation = dependency(() -> activations.lock(binding.subjectId(), new OutboundTaskActivationLock.Witness(witness.login(), witness.pid(), witness.transactionId())));
        repository.readSubject(binding.subjectId());
        repository.readBinding(binding.id());
        repository.authorizeWorkspace(caller);
        Binding current = repository.readBinding(binding.id()).orElseThrow(() -> error(Code.FORBIDDEN));
        if (!current.subjectId().equals(binding.subjectId()) || !current.hmac().equals(binding.hmac())) throw error(Code.SERVICE_UNAVAILABLE);
        Subject subject = repository.readSubject(binding.subjectId()).orElseThrow(() -> error(Code.FORBIDDEN));
        if (!owned(subject, caller) || !"ACTIVE".equals(current.status()) || !current.verified()) throw error(Code.FORBIDDEN);
        if (activation == null || activation.isPresent() && !binding.subjectId().equals(activation.get().subjectId())) throw error(Code.SERVICE_UNAVAILABLE);
        if (activation.isEmpty() || !"ACTIVE".equals(activation.get().status())) throw error(Code.ACTIVATION_NOT_ACTIVE);
        if (repository.findCompetingCall(binding.hmac(), binding.subjectId())) throw error(Code.OUTBOUND_CALL_IN_PROGRESS);
        String fingerprint = OutboundCallTaskSemantics.fingerprint(command, caller, binding.subjectId(), binding.hmac());
        var prior = repository.findCreateIdentity(caller, command.idempotencyKey());
        if (prior.isPresent()) {
            Task task = prior.get();
            if (!scoped(task, caller) || !fingerprint.equals(task.fingerprint())) throw error(Code.OUTBOUND_TASK_CONFLICT);
            return new CreateResult(project(task, caller, witness), true);
        }
        if (!insert) throw error(Code.OUTBOUND_TASK_CONFLICT);
        var candidates = repository.findLive(binding.hmac(), binding.subjectId());
        for (Task candidate : candidates)
            if (!callers.contains(candidate.hmac()) || !subjects.contains(candidate.subjectId())) throw new MissingCandidateKeys();
        var locked = new ArrayList<Task>();
        for (Task candidate : candidates.stream().sorted(Comparator.comparing(task -> task.id().toString())).toList())
            locked.add(repository.lockTask(candidate).orElseThrow(() -> error(Code.OUTBOUND_TASK_CONFLICT)));
        Instant decision = repository.databaseTime();
        var stale = new ArrayList<Task>();
        Task replacement = null;
        for (Task candidate : locked) {
            if ("PENDING".equals(candidate.status()) && !candidate.expiresAt().isAfter(decision)) { stale.add(candidate); continue; }
            if (!"PENDING".equals(candidate.status()) || replacement != null
                    || !OutboundCallTaskSemantics.replacementCompatible(candidate, command, caller, binding.subjectId(), binding.hmac()))
                throw error(Code.OUTBOUND_TASK_CONFLICT);
            if (candidate.fingerprint() == null || !candidate.fingerprint().matches("[0-9a-f]{64}")) throw error(Code.SERVICE_UNAVAILABLE);
            if (fingerprint.equals(candidate.fingerprint())) throw error(Code.OUTBOUND_TASK_CONFLICT);
            replacement = candidate;
        }
        String maskedCaller = display(binding.id(), subject, witness);
        String normalized = OutboundCallTaskSemantics.normalize(command.callee());
        String envelope = OutboundCallTaskSemantics.seal(normalized, cipher);
        for (Task candidate : stale) expireExact(candidate);
        Task replaced = null;
        if (replacement != null) {
            var winning = repository.replacePending(replacement, caller);
            if (winning.isPresent()) {
                replaced = winning.get();
                if (!"REPLACED".equals(replaced.status()) || replaced.terminalAt() == null) throw error(Code.SERVICE_UNAVAILABLE);
            } else {
                Task currentTask = repository.readLockedTask(replacement).orElseThrow(() -> error(Code.OUTBOUND_TASK_CONFLICT));
                if (!"PENDING".equals(currentTask.status()) || currentTask.revision() != replacement.revision()
                        || currentTask.expiresAt().isAfter(repository.databaseTime())) throw error(Code.OUTBOUND_TASK_CONFLICT);
                expireExact(currentTask);
            }
        }
        Task task = replaced == null
                ? repository.insertPending(command, caller, binding, fingerprint, envelope, OutboundCallTaskSemantics.mask(normalized))
                : repository.insertPending(command, caller, binding, fingerprint, envelope, OutboundCallTaskSemantics.mask(normalized), replaced.terminalAt());
        if (replaced != null) repository.appendReplaced(replaced, task);
        repository.appendCreated(task);
        return new CreateResult(view(task, maskedCaller, repository.databaseTime()), false);
    }
    private void expireExact(Task candidate) {
        if (repository.expirePending(candidate).isEmpty()) {
            Task current = repository.readLockedTask(candidate).orElseThrow(() -> error(Code.OUTBOUND_TASK_CONFLICT));
            if (!"EXPIRED".equals(current.status())) throw error(Code.OUTBOUND_TASK_CONFLICT);
        }
    }
    private void requireHeld(Binding binding, Set<String> callers, Set<UUID> subjects) {
        for (var task : repository.findLive(binding.hmac(), binding.subjectId()))
            if (!callers.contains(task.hmac()) || !subjects.contains(task.subjectId())) throw new MissingCandidateKeys();
    }
    @Override public TaskView get(String taskId, Caller caller) {
        requireCaller(caller);
        if (taskId == null || !taskId.matches("[A-Za-z0-9._~-]{1,64}") || taskId.equals(".") || taskId.equals("..")) throw error(Code.NOT_FOUND);
        dependencies();
        try {
            return transaction(read, true, witness -> {
                var discovered = repository.discoverTask(taskId, caller);
                if (discovered.isEmpty()) { repository.authorizeWorkspace(caller); throw error(Code.NOT_FOUND); }
                Task task = discovered.get();
                repository.lockCaller(task.hmac()); repository.lockNumber(task.hmac()); repository.lockSubject(task.subjectId());
                repository.readSubject(task.subjectId()); repository.readBinding(task.bindingId());
                repository.authorizeWorkspace(caller);
                Task current = repository.discoverTask(taskId, caller).orElseThrow(() -> error(Code.NOT_FOUND));
                if (!task.id().equals(current.id()) || !task.hmac().equals(current.hmac()) || !task.subjectId().equals(current.subjectId())) throw error(Code.SERVICE_UNAVAILABLE);
                return project(current, caller, witness);
            });
        } catch (OutboundCallTaskException known) { throw known; }
        catch (RuntimeException failure) { throw classify(failure); }
    }
    private record CancelOutcome(TaskView view, boolean expired) { }
    @Override public TaskView cancel(CancelCommand command, Caller caller) {
        requireCaller(caller);
        OutboundCallTaskSemantics.validate(command);
        dependencies();
        CancelOutcome outcome;
        try {
            outcome = transaction(write, false, witness -> {
                var discovered = repository.discoverTask(command.taskId(), caller);
                if (discovered.isEmpty()) { repository.authorizeWorkspace(caller); throw error(Code.NOT_FOUND); }
                Task candidate = discovered.get();
                repository.lockCaller(candidate.hmac()); repository.lockNumber(candidate.hmac()); repository.lockSubject(candidate.subjectId());
                repository.readSubject(candidate.subjectId()); repository.readBinding(candidate.bindingId());
                repository.authorizeWorkspace(caller);
                Task current = repository.lockTask(candidate, caller).orElseThrow(() -> error(Code.NOT_FOUND));
                if (!candidate.id().equals(current.id()) || !candidate.hmac().equals(current.hmac())
                        || !candidate.subjectId().equals(current.subjectId())) throw error(Code.SERVICE_UNAVAILABLE);
                project(current, caller, witness);
                return cancelDecision(current, command, caller, witness, true);
            });
        } catch (OutboundCallTaskException known) { throw known; }
        catch (RuntimeException failure) {
            if (knownCancelUnique(failure) || outboxConflict(failure)) throw error(Code.OUTBOUND_TASK_CONFLICT);
            throw classify(failure);
        }
        if (outcome == null) throw error(Code.SERVICE_UNAVAILABLE);
        if (outcome.expired()) throw error(Code.OUTBOUND_TASK_NOT_CANCELLABLE);
        return outcome.view();
    }
    private CancelOutcome cancelDecision(Task task, CancelCommand command, Caller caller, Witness witness, boolean retry) {
        String fingerprint = OutboundCallTaskSemantics.cancellationFingerprint(command, caller);
        var identity = repository.findCancelIdentity(caller, command.idempotencyKey());
        if (identity.isPresent() && (!task.id().equals(identity.get().id()) || !task.taskId().equals(identity.get().taskId())))
            throw error(Code.OUTBOUND_TASK_CONFLICT);
        if ((task.cancelKey() == null) != (task.cancelFingerprint() == null)) throw error(Code.SERVICE_UNAVAILABLE);
        if (task.cancelKey() != null) {
            if (!task.cancelKey().equals(command.idempotencyKey()) || !task.cancelFingerprint().equals(fingerprint))
                throw error(Code.OUTBOUND_TASK_CONFLICT);
            if (!"CANCELLED".equals(task.status()) || identity.isEmpty() || !fingerprint.equals(identity.get().fingerprint()))
                throw error(Code.SERVICE_UNAVAILABLE);
            return new CancelOutcome(project(task, caller, witness), false);
        }
        if (identity.isPresent()) throw error(Code.SERVICE_UNAVAILABLE);
        if (!"PENDING".equals(task.status())) throw error(Code.OUTBOUND_TASK_NOT_CANCELLABLE);
        var cancelled = repository.cancelPending(task, caller, command.idempotencyKey(), fingerprint);
        if (cancelled.isPresent()) {
            Task result = cancelled.get();
            if (!"CANCELLED".equals(result.status()) || !command.idempotencyKey().equals(result.cancelKey())
                    || !fingerprint.equals(result.cancelFingerprint()) || result.terminalAt() == null) throw error(Code.SERVICE_UNAVAILABLE);
            repository.appendCancelled(result);
            return new CancelOutcome(project(result, caller, witness), false);
        }
        Task current = repository.discoverTask(command.taskId(), caller).orElseThrow(() -> error(Code.NOT_FOUND));
        if (!task.id().equals(current.id()) || !task.hmac().equals(current.hmac()) || !task.subjectId().equals(current.subjectId()))
            throw error(Code.SERVICE_UNAVAILABLE);
        if (current.cancelKey() == null && current.cancelFingerprint() == null && "PENDING".equals(current.status())
                && !current.expiresAt().isAfter(repository.databaseTime())) {
            var expired = repository.expirePending(current, caller);
            if (expired.isPresent()) return new CancelOutcome(null, true);
            current = repository.discoverTask(command.taskId(), caller).orElseThrow(() -> error(Code.NOT_FOUND));
            if (!task.id().equals(current.id()) || !task.hmac().equals(current.hmac()) || !task.subjectId().equals(current.subjectId()))
                throw error(Code.SERVICE_UNAVAILABLE);
        }
        if (!retry) throw error(Code.SERVICE_UNAVAILABLE);
        return cancelDecision(current, command, caller, witness, false);
    }
    private static boolean knownCancelUnique(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState())) {
                try {
                    Object server = cause.getClass().getMethod("getServerErrorMessage").invoke(cause);
                    return "uq_outbound_task_cancel_idempotency".equals(server.getClass().getMethod("getConstraint").invoke(server));
                } catch (ReflectiveOperationException unavailable) { return false; }
            }
        }
        return false;
    }
    private TaskView project(Task task, Caller caller, Witness witness) {
        if (!scoped(task, caller)) throw error(Code.NOT_FOUND);
        Subject subject = repository.readSubject(task.subjectId()).orElseThrow(() -> error(Code.NOT_FOUND));
        if (!owned(subject, caller)) throw error(Code.NOT_FOUND);
        Binding binding = repository.readBinding(task.bindingId()).orElseThrow(() -> error(Code.NOT_FOUND));
        if (!binding.subjectId().equals(task.subjectId()) || !binding.hmac().equals(task.hmac())) throw error(Code.SERVICE_UNAVAILABLE);
        return view(task, display(task.bindingId(), subject, witness), repository.databaseTime());
    }
    private String display(UUID bindingId, Subject subject, Witness witness) {
        var result = dependency(() -> displays.read(bindingId, subject.id(), subject.ownerAccountId(), subject.ownerOrganizationId(),
                new OutboundTaskBindingDisplay.Witness(witness.login(), witness.pid(), witness.transactionId())));
        if (result == null || result.isEmpty() || !bindingId.equals(result.get().bindingId()) || !subject.id().equals(result.get().subjectId())) throw error(Code.SERVICE_UNAVAILABLE);
        return OutboundTaskDisplaySettings.validateMask(result.get().maskedCaller());
    }
    static TaskView view(Task task, String maskedCaller, Instant time, String access) {
        if (task.expiresAt() == null || task.ttl() < 1 || task.status() == null || time == null) throw error(Code.SERVICE_UNAVAILABLE);
        boolean expired = "PENDING".equals(task.status()) && !task.expiresAt().isAfter(time);
        return new TaskView(task.taskId(), expired ? "EXPIRED" : task.status(), OutboundTaskDisplaySettings.validateMask(maskedCaller),
                OutboundTaskDisplaySettings.validateMask(task.mask()), OutboundTaskDisplaySettings.validateMask(access), task.ttl(), time,
                task.expiresAt(), expired ? "TASK_EXPIRED" : task.reason());
    }
    private TaskView view(Task task, String maskedCaller, Instant time) { return view(task, maskedCaller, time, settings.validated()); }
    private <T> T transaction(TransactionTemplate template, boolean readOnly, java.util.function.Function<Witness, T> action) {
        return template.execute(status -> {
            Witness witness = repository.begin(readOnly);
            RuntimeException primary = null;
            try { return action.apply(witness); }
            catch (RuntimeException failure) { primary = failure; throw failure; }
            finally {
                try { repository.restore(witness); }
                catch (RuntimeException failure) { status.setRollbackOnly(); if (primary == null) throw failure; }
            }
        });
    }
    private void dependencies() {
        if (displays == null || activations == null || cipher == null || cipher instanceof OutboundTaskUnavailableProviders.UnavailableCipher || settings == null) throw error(Code.SERVICE_UNAVAILABLE);
        settings.validated();
    }
    private static boolean owned(Subject subject, Caller caller) {
        return caller.organizationId() == null ? caller.accountId().equals(subject.ownerAccountId()) && subject.ownerOrganizationId() == null
                : subject.ownerAccountId() == null && caller.organizationId().equals(subject.ownerOrganizationId());
    }
    private static boolean scoped(Task task, Caller caller) {
        return caller.accountId().equals(task.creator()) && (caller.organizationId() == null
                ? caller.accountId().equals(task.ownerAccountId()) && task.ownerOrganizationId() == null
                : task.ownerAccountId() == null && caller.organizationId().equals(task.ownerOrganizationId()));
    }
    public static void requireCaller(Caller caller) {
        if (caller == null || caller.accountId() == null || caller.channel() == null || !Set.of("WEB", "MINIAPP").contains(caller.channel())
                || !("PERSONAL".equals(caller.workspaceType()) && caller.organizationId() == null
                || "ORGANIZATION".equals(caller.workspaceType()) && caller.organizationId() != null)) throw error(Code.SERVICE_UNAVAILABLE);
    }
    private static boolean outboxConflict(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof java.sql.SQLException sql && "P0001".equals(sql.getSQLState())) {
                try {
                    Object server = cause.getClass().getMethod("getServerErrorMessage").invoke(cause);
                    return "OUTBOX_DEDUPE_CONFLICT".equals(server.getClass().getMethod("getMessage").invoke(server));
                } catch (ReflectiveOperationException unavailable) { return false; }
            }
        }
        return false;
    }
    private static boolean knownCreateUnique(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState())) {
                try {
                    Object server = cause.getClass().getMethod("getServerErrorMessage").invoke(cause);
                    Object constraint = server.getClass().getMethod("getConstraint").invoke(server);
                    return Set.of("uq_outbound_task_idempotency", "uq_outbound_task_live_caller").contains(constraint);
                } catch (ReflectiveOperationException unavailable) { return false; }
            }
        }
        return false;
    }
    private static OutboundCallTaskException error(Code code) { return new OutboundCallTaskException(code); }
    private static <T> T dependency(Supplier<T> action) {
        try { return action.get(); }
        catch (RuntimeException failure) { throw error(Code.SERVICE_UNAVAILABLE); }
    }
    private static OutboundCallTaskException classify(RuntimeException failure) {
        if (failure instanceof MissingCandidateKeys) return error(Code.SERVICE_UNAVAILABLE);
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof java.sql.SQLException || cause instanceof org.jooq.exception.DataAccessException
                    || cause instanceof org.springframework.dao.DataAccessException
                    || cause instanceof org.springframework.transaction.TransactionException)
                return error(Code.SERVICE_UNAVAILABLE);
        }
        return error(Code.INTERNAL);
    }
}
