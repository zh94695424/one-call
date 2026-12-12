package com.onecall.core.ivr.internal.customeroutboundtask;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.*;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskRepository.*;
import com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay;
import com.onecall.core.activation_consent.outboundtasklock.OutboundTaskActivationLock;
import java.sql.SQLException;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.*;

class CustomerOutboundCallTaskServiceTests {
    private final OutboundCallTaskRepository repository = mock(OutboundCallTaskRepository.class);
    private final OutboundTaskBindingDisplay displays = mock(OutboundTaskBindingDisplay.class);
    private final OutboundTaskActivationLock activations = mock(OutboundTaskActivationLock.class);
    private final OutboundTaskPhoneCipher cipher = mock(OutboundTaskPhoneCipher.class);
    private final UUID account = UUID.randomUUID(), binding = UUID.randomUUID(), subject = UUID.randomUUID();
    private final Caller caller = new Caller(account, "WEB", "PERSONAL", null);
    private final CreateCommand command = new CreateCommand(binding, "123456", "EVIDENCE_CALL", null, "key");
    private final Instant time = Instant.parse("2026-12-08T00:00:00Z");
    private DefaultCustomerOutboundCallTaskService service() {
        var template = mock(TransactionTemplate.class);
        when(template.execute(any())).thenAnswer(invocation -> ((TransactionCallback<?>) invocation.getArgument(0)).doInTransaction(new SimpleTransactionStatus()));
        return service(template);
    }
    private DefaultCustomerOutboundCallTaskService service(TransactionTemplate template) {
        when(repository.begin(anyBoolean())).thenReturn(new Witness("task_fixture", 1, 2));
        var row = new Binding(binding, subject, "a".repeat(64), "ACTIVE", true);
        when(repository.discoverBinding(binding)).thenReturn(Optional.of(row)); when(repository.readBinding(binding)).thenReturn(Optional.of(row));
        when(repository.readSubject(subject)).thenReturn(Optional.of(new Subject(subject, account, null)));
        when(repository.findLive(anyString(), any())).thenReturn(List.of());
        when(repository.findCreateIdentity(any(), anyString())).thenReturn(Optional.empty());
        when(repository.databaseTime()).thenReturn(time);
        when(activations.lock(eq(subject), any())).thenReturn(Optional.of(new OutboundTaskActivationLock.Activation(subject, UUID.randomUUID(), "ACTIVE", 1)));
        when(displays.read(eq(binding), eq(subject), eq(account), isNull(), any())).thenReturn(Optional.of(new OutboundTaskBindingDisplay.Display(binding, subject, "123***45")));
        String envelope = "v1.k." + Base64.getUrlEncoder().withoutPadding().encodeToString(new byte[34]);
        when(cipher.seal(any(), any(), any())).thenReturn(new OutboundTaskProviderResult.Available<>(new OutboundTaskPhoneCipher.SealedPhone(envelope)));
        when(cipher.open(any(), any(), any())).thenAnswer(invocation -> new OutboundTaskProviderResult.Available<>("123456".getBytes()));
        return new DefaultCustomerOutboundCallTaskService(template, template, repository, displays, activations, cipher, new OutboundTaskDisplaySettings("400***12"));
    }
    @Test void createsOnePendingTaskAndOneCreatedFactAfterAuthorityChecks() {
        var service = service(); Task task = task("PENDING", caller);
        when(repository.insertPending(eq(command), eq(caller), any(), anyString(), anyString(), eq("123*56"))).thenReturn(task);
        var result = service.create(command, caller);
        assertThat(result.replayed()).isFalse(); assertThat(result.task().taskId()).isEqualTo(task.taskId());
        var ordered = inOrder(repository, activations, cipher);
        ordered.verify(repository).lockCaller("a".repeat(64)); ordered.verify(repository).lockNumber("a".repeat(64)); ordered.verify(repository).lockSubject(subject);
        ordered.verify(activations).lock(eq(subject), any()); ordered.verify(repository).authorizeWorkspace(caller);
        ordered.verify(repository).findCompetingCall("a".repeat(64), subject);
        ordered.verify(cipher).seal(any(), any(), any()); ordered.verify(repository).insertPending(any(), any(), any(), anyString(), anyString(), anyString()); ordered.verify(repository).appendCreated(task);
        verify(repository).restore(any());
    }
    @Test void checksActivationAndCompetingCallBeforeCreateReplay() {
        var service = service();
        when(activations.lock(eq(subject), any())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.create(command, caller)).hasMessage("ACTIVATION_NOT_ACTIVE");
        verify(repository, never()).findCreateIdentity(any(), any());
        when(activations.lock(eq(subject), any())).thenReturn(Optional.of(new OutboundTaskActivationLock.Activation(subject, UUID.randomUUID(), "ACTIVE", 1)));
        when(repository.findCompetingCall(any(), any())).thenReturn(true);
        assertThatThrownBy(() -> service.create(command, caller)).hasMessage("OUTBOUND_CALL_IN_PROGRESS");
        verify(repository, never()).findCreateIdentity(any(), any()); verifyNoInteractions(cipher);
        for (boolean missingCaller : List.of(true, false)) {
            reset(repository, displays, activations, cipher);
            var manager = mock(PlatformTransactionManager.class);
            var first = new SimpleTransactionStatus();
            var second = new SimpleTransactionStatus();
            when(manager.getTransaction(any())).thenReturn(first, second).thenThrow(new AssertionError("third transaction"));
            var retrying = service(new TransactionTemplate(manager));
            Task original = task("PENDING", caller);
            Task discovered = new Task(original.id(), original.taskId(), binding,
                    missingCaller ? subject : UUID.randomUUID(), account, null, account,
                    missingCaller ? "b".repeat(64) : original.hmac(), original.mask(), original.businessType(),
                    original.status(), null, 30, original.expiresAt(), original.key(), original.fingerprint(), time);
            when(repository.findLive("a".repeat(64), subject)).thenReturn(List.of(), List.of(discovered), List.of(), List.of(discovered));
            assertThatThrownBy(() -> retrying.create(command, caller)).hasMessage("SERVICE_UNAVAILABLE");
            verify(manager, times(2)).getTransaction(any());
            verify(manager).rollback(first); verify(manager).rollback(second); verify(manager, never()).commit(any());
            verify(repository, times(2)).begin(false);
            verify(repository, times(2)).lockCaller("a".repeat(64));
            verify(repository, times(2)).lockCaller(anyString());
            verify(repository, times(4)).findLive("a".repeat(64), subject);
            var order = inOrder(manager, repository);
            order.verify(manager).getTransaction(any()); order.verify(repository).begin(false);
            order.verify(repository).findLive("a".repeat(64), subject); order.verify(repository).lockCaller("a".repeat(64));
            order.verify(repository).findLive("a".repeat(64), subject); order.verify(repository).restore(any());
            order.verify(manager).rollback(first); order.verify(manager).getTransaction(any());
            order.verify(repository).begin(false); order.verify(repository).findLive("a".repeat(64), subject);
            order.verify(repository).lockCaller("a".repeat(64)); order.verify(repository).findLive("a".repeat(64), subject);
            order.verify(repository).restore(any()); order.verify(manager).rollback(second); order.verifyNoMoreInteractions();
            verify(repository, never()).lockNumber(anyString()); verify(repository, never()).lockSubject(any());
            verify(repository, never()).lockTask(any()); verify(repository, never()).expirePending(any());
            verify(repository, never()).replacePending(any(), any());
            verify(repository, never()).insertPending(any(), any(), any(), any(), any(), any());
            verify(repository, never()).insertPending(any(), any(), any(), any(), any(), any(), any());
            verify(repository, never()).appendCreated(any()); verify(repository, never()).appendReplaced(any(), any());
            verifyNoInteractions(activations, displays, cipher);
        }
    }
    @Test void replaysOriginalIdentityWithoutRenewalWriteOrSecondSeal() {
        var service = service();
        for (String status : List.of("PENDING", "CANCELLED", "EXPIRED", "CLAIMED", "COMPLETED", "FAILED")) {
            Task task = task(status, caller);
            when(repository.findCreateIdentity(caller, "key")).thenReturn(Optional.of(task));
            var result = service.create(command, caller);
            assertThat(result.replayed()).isTrue(); assertThat(result.task().expiresAt()).isEqualTo(task.expiresAt());
        }
        verifyNoInteractions(cipher); verify(repository, never()).insertPending(any(), any(), any(), any(), any(), any()); verify(repository, never()).appendCreated(any());
        for (String constraint : List.of("uq_outbound_task_idempotency", "uq_outbound_task_live_caller")) {
            for (boolean replay : constraint.equals("uq_outbound_task_idempotency") ? List.of(true, false) : List.of(false)) {
                reset(repository, displays, activations, cipher);
                var manager = mock(PlatformTransactionManager.class);
                var first = new SimpleTransactionStatus();
                var second = new SimpleTransactionStatus();
                var events = new ArrayList<String>();
                when(manager.getTransaction(any())).thenAnswer(invocation -> {
                    events.add("begin");
                    assertThat(events.stream().filter("begin"::equals).count()).isLessThanOrEqualTo(2);
                    return events.size() == 1 ? first : second;
                });
                doAnswer(invocation -> { events.add("rollback"); return null; }).when(manager).rollback(any());
                doAnswer(invocation -> { events.add("commit"); return null; }).when(manager).commit(any());
                var recovering = service(new TransactionTemplate(manager));
                Task original = task("PENDING", caller);
                when(repository.findCreateIdentity(caller, "key")).thenReturn(Optional.empty(), replay ? Optional.of(original) : Optional.empty());
                var unique = new CreateUniqueFailure(constraint, () -> {
                    verify(manager).rollback(first); verify(repository).restore(any());
                    verify(repository, times(1)).begin(false); verify(manager, times(1)).getTransaction(any());
                    verify(cipher, times(1)).seal(any(), any(), any()); verify(cipher, times(1)).open(any(), any(), any());
                    events.add("classify");
                });
                when(repository.insertPending(eq(command), eq(caller), any(), anyString(), anyString(), anyString()))
                        .thenThrow(new IllegalStateException(unique));
                if (replay) {
                    var result = recovering.create(command, caller);
                    assertThat(result.replayed()).isTrue(); assertThat(result.task().taskId()).isEqualTo(original.taskId());
                    assertThat(result.task().expiresAt()).isEqualTo(original.expiresAt());
                    verify(manager).commit(second);
                } else {
                    assertThatThrownBy(() -> recovering.create(command, caller)).hasMessage("OUTBOUND_TASK_CONFLICT");
                    verify(manager).rollback(second); verify(manager, never()).commit(any());
                }
                assertThat(events).containsExactly("begin", "rollback", "classify", "begin", replay ? "commit" : "rollback");
                verify(manager, times(2)).getTransaction(any()); verify(repository, times(2)).begin(false);
                verify(repository, times(2)).findCreateIdentity(caller, "key");
                verify(repository, times(1)).insertPending(any(), any(), any(), any(), any(), any());
                verify(repository, never()).insertPending(any(), any(), any(), any(), any(), any(), any());
                verify(cipher, times(1)).seal(any(), any(), any());
                verify(cipher, times(1)).open(eq(new OutboundTaskPhoneCipher.SealedPhone(
                        "v1.k." + Base64.getUrlEncoder().withoutPadding().encodeToString(new byte[34]))),
                        eq(OutboundTaskPhoneCipher.Purpose.PHONE_NUMBER), eq(OutboundTaskPhoneCipher.DataClass.D06));
                verify(repository, never()).expirePending(any()); verify(repository, never()).replacePending(any(), any());
                verify(repository, never()).appendCreated(any()); verify(repository, never()).appendReplaced(any(), any());
                var order = inOrder(manager, repository);
                order.verify(manager).getTransaction(any()); order.verify(repository).begin(false);
                order.verify(repository).insertPending(any(), any(), any(), any(), any(), any());
                order.verify(repository).restore(any()); order.verify(manager).rollback(first);
                order.verify(manager).getTransaction(any()); order.verify(repository).begin(false);
                order.verify(repository).findCreateIdentity(caller, "key"); order.verify(repository).restore(any());
                if (replay) order.verify(manager).commit(second); else order.verify(manager).rollback(second);
                order.verifyNoMoreInteractions();
            }
        }
    }
    @Test void concealsForeignTaskAndNeverFallsBackToLatest() {
        var service = service();
        when(repository.discoverTask("missing", caller)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.get("missing", caller)).hasMessage("NOT_FOUND");
        Task foreign = task("PENDING", new Caller(UUID.randomUUID(), "WEB", "PERSONAL", null));
        when(repository.discoverTask("foreign", caller)).thenReturn(Optional.of(foreign));
        assertThatThrownBy(() -> service.get("foreign", caller)).hasMessage("NOT_FOUND");
        verify(repository, never()).findCreateIdentity(any(), any()); verifyNoInteractions(cipher);
    }
    private Task task(String status, Caller owner) {
        return new Task(UUID.randomUUID(), "legacy-task-id", binding, subject, owner.accountId(), null, owner.accountId(), "a".repeat(64), "123*56", "EVIDENCE_CALL", status, null, 30, time.plusSeconds(30), "key", OutboundCallTaskSemantics.fingerprint(command, caller, subject, "a".repeat(64)), time);
    }
    @Test void replacesOnlyCompatiblePendingSlotWithTwoAtomicFacts() {
        var service = service();
        Task old = task("PENDING", caller), next = task("PENDING", caller);
        Task terminated = new Task(old.id(), old.taskId(), binding, subject, account, null, account, old.hmac(), old.mask(), old.businessType(), "REPLACED", "TASK_REPLACED", 30, old.expiresAt(), old.key(), old.fingerprint(), old.createdAt(), 2, time);
        var changed = new CreateCommand(binding, "123456", null, "metadata", "fresh");
        // The new request uses the fixture callee; the old stored fingerprint represents a different callee.
        old = new Task(old.id(), old.taskId(), binding, subject, account, null, account, old.hmac(), old.mask(), old.businessType(), "PENDING", null, 30, old.expiresAt(), old.key(), "b".repeat(64), old.createdAt());
        when(repository.findLive(anyString(), any())).thenReturn(List.of(old));
        when(repository.lockTask(old)).thenReturn(Optional.of(old));
        when(repository.replacePending(old, caller)).thenReturn(Optional.of(terminated));
        when(repository.insertPending(eq(changed), eq(caller), any(), anyString(), anyString(), anyString(), eq(time))).thenReturn(next);
        assertThat(service.create(changed, caller).replayed()).isFalse();
        var order = inOrder(repository, displays);
        order.verify(repository).lockTask(old); order.verify(repository).databaseTime();
        order.verify(displays).read(any(), any(), any(), any(), any());
        order.verify(repository).replacePending(old, caller);
        order.verify(repository).insertPending(eq(changed), eq(caller), any(), anyString(), anyString(), anyString(), eq(time));
        order.verify(repository).appendReplaced(terminated, next); order.verify(repository).appendCreated(next);
        clearInvocations(repository, cipher);
        Task equivalent = task("PENDING", caller);
        when(repository.findLive(anyString(), any())).thenReturn(List.of(equivalent)); when(repository.lockTask(equivalent)).thenReturn(Optional.of(equivalent));
        assertThatThrownBy(() -> service.create(changed, caller)).hasMessage("OUTBOUND_TASK_CONFLICT");
        verify(repository, never()).replacePending(any(), any()); verify(repository, never()).expirePending(any()); verifyNoInteractions(cipher);
        for (Task denied : List.of(task("CLAIMED", caller), task("PENDING", new Caller(UUID.randomUUID(), "WEB", "PERSONAL", null)))) {
            when(repository.findLive(anyString(), any())).thenReturn(List.of(denied)); when(repository.lockTask(denied)).thenReturn(Optional.of(denied));
            assertThatThrownBy(() -> service.create(changed, caller)).hasMessage("OUTBOUND_TASK_CONFLICT");
        }
        verify(repository, never()).replacePending(any(), any());
    }
    @Test void expiresStalePendingOnlyForFreshExplicitRequest() {
        var service = service(); Task initial = task("PENDING", caller);
        Task stale = new Task(initial.id(), initial.taskId(), binding, subject, account, null, account, initial.hmac(), initial.mask(), "EVIDENCE_CALL", "PENDING", null, 30, time, "old", initial.fingerprint(), time.minusSeconds(30));
        when(repository.findCreateIdentity(caller, "key")).thenReturn(Optional.of(stale));
        assertThat(service.create(command, caller).task().status()).isEqualTo("EXPIRED");
        verify(repository, never()).expirePending(any()); verify(repository, never()).lockTask(any()); verifyNoInteractions(cipher);
        when(repository.findCreateIdentity(caller, "key")).thenReturn(Optional.empty());
        when(repository.findLive(anyString(), any())).thenReturn(List.of(stale)); when(repository.lockTask(stale)).thenReturn(Optional.of(stale));
        when(repository.expirePending(stale)).thenReturn(Optional.of(stale));
        when(repository.insertPending(eq(command), eq(caller), any(), anyString(), anyString(), anyString())).thenReturn(initial);
        assertThat(service.create(command, caller).replayed()).isFalse();
        var order = inOrder(repository); order.verify(repository).lockTask(stale); order.verify(repository).databaseTime();
        order.verify(repository).expirePending(stale); order.verify(repository).insertPending(any(), any(), any(), anyString(), anyString(), anyString()); order.verify(repository).appendCreated(initial);
        verify(repository, never()).appendReplaced(any(), any());
    }

    @Test void resolvesCancelIdentityBeforeNonPendingClassification() {
        var service = service();
        var cancel = new CancelCommand("legacy-task-id", null, "cancel-key");
        String fingerprint = OutboundCallTaskSemantics.cancellationFingerprint(cancel, caller);
        Task original = task("PENDING", caller);
        for (String state : List.of("PENDING", "CLAIMED", "REPLACED", "COMPLETED", "FAILED", "EXPIRED", "CANCELLED")) {
            Task current = cancelTask(original, state, null, null);
            when(repository.discoverTask(cancel.taskId(), caller)).thenReturn(Optional.of(current));
            when(repository.lockTask(current, caller)).thenReturn(Optional.of(current));
            when(repository.findCancelIdentity(caller, cancel.idempotencyKey())).thenReturn(Optional.of(new CancelIdentity(UUID.randomUUID(), "other", fingerprint)));
            assertThatThrownBy(() -> service.cancel(cancel, caller)).hasMessage("OUTBOUND_TASK_CONFLICT");
            when(repository.findCancelIdentity(caller, cancel.idempotencyKey())).thenReturn(Optional.empty());
            if (!state.equals("PENDING")) assertThatThrownBy(() -> service.cancel(cancel, caller)).hasMessage("OUTBOUND_TASK_NOT_CANCELLABLE");
        }
        for (String state : List.of("CANCELLED", "CLAIMED", "EXPIRED")) {
            Task associated = cancelTask(original, state, "cancel-key", fingerprint);
            when(repository.discoverTask(cancel.taskId(), caller)).thenReturn(Optional.of(associated));
            when(repository.lockTask(associated, caller)).thenReturn(Optional.of(associated));
            when(repository.findCancelIdentity(caller, "cancel-key")).thenReturn(Optional.of(new CancelIdentity(original.id(), original.taskId(), fingerprint)));
            assertThatThrownBy(() -> service.cancel(new CancelCommand(cancel.taskId(), "changed", "cancel-key"), caller)).hasMessage("OUTBOUND_TASK_CONFLICT");
            assertThatThrownBy(() -> service.cancel(new CancelCommand(cancel.taskId(), null, "different"), caller)).hasMessage("OUTBOUND_TASK_CONFLICT");
            if (state.equals("CANCELLED")) assertThat(service.cancel(cancel, caller).status()).isEqualTo("CANCELLED");
            else assertThatThrownBy(() -> service.cancel(cancel, caller)).hasMessage("SERVICE_UNAVAILABLE");
        }
        verify(repository, never()).cancelPending(any(), any(), anyString(), anyString());
        verify(repository, never()).appendCancelled(any()); verifyNoInteractions(cipher);
        Task pending = cancelTask(original, "PENDING", null, null), cancelled = cancelTask(original, "CANCELLED", "cancel-key", fingerprint);
        when(repository.discoverTask(cancel.taskId(), caller)).thenReturn(Optional.of(pending));
        when(repository.lockTask(pending, caller)).thenReturn(Optional.of(pending));
        when(repository.findCancelIdentity(caller, "cancel-key")).thenReturn(Optional.empty());
        when(repository.cancelPending(pending, caller, "cancel-key", fingerprint)).thenReturn(Optional.of(cancelled));
        assertThat(service.cancel(cancel, caller).status()).isEqualTo("CANCELLED");
        verify(repository).appendCancelled(cancelled); verifyNoInteractions(cipher, activations);
    }
    @Test void returnsExpectedExpiryDenialAfterCommitAndNeverResendsAmbiguousMutation() {
        var manager = mock(PlatformTransactionManager.class);
        var status = new SimpleTransactionStatus();
        when(manager.getTransaction(any())).thenReturn(status);
        var service = service(new TransactionTemplate(manager));
        Task initial = task("PENDING", caller);
        Task overdue = new Task(initial.id(), initial.taskId(), binding, subject, account, null, account, initial.hmac(), initial.mask(), initial.businessType(), "PENDING", null, 30, time, "key", initial.fingerprint(), time.minusSeconds(30));
        var cancel = new CancelCommand(overdue.taskId(), null, "cancel-key");
        when(repository.discoverTask(cancel.taskId(), caller)).thenReturn(Optional.of(overdue));
        when(repository.lockTask(overdue, caller)).thenReturn(Optional.of(overdue));
        when(repository.expirePending(overdue, caller)).thenReturn(Optional.of(overdue));
        assertThatThrownBy(() -> service.cancel(cancel, caller)).hasMessage("OUTBOUND_TASK_NOT_CANCELLABLE");
        verify(manager).commit(status); verify(manager, never()).rollback(any()); verify(repository, never()).appendCancelled(any());
        for (RuntimeException failure : List.of(new IllegalStateException("SQL SECRET"), new NullPointerException("PHONE SECRET"),
                new org.jooq.exception.DataAccessException("SQL SECRET"), new org.springframework.transaction.CannotCreateTransactionException("SQL SECRET"),
                new IllegalStateException(new SQLException("SQL SECRET", "42501")))) {
            clearInvocations(repository, manager);
            when(repository.cancelPending(eq(overdue), eq(caller), anyString(), anyString())).thenThrow(failure);
            String expected = failure instanceof NullPointerException || failure.getClass() == IllegalStateException.class && failure.getCause() == null ? "INTERNAL" : "SERVICE_UNAVAILABLE";
            assertThatThrownBy(() -> service.cancel(cancel, caller)).hasMessage(expected).hasNoCause();
            verify(manager).rollback(status); verify(manager, never()).commit(any());
            verify(repository, times(1)).begin(false); verify(repository, times(1)).cancelPending(any(), any(), anyString(), anyString());
        }
        clearInvocations(repository, manager);
        when(repository.cancelPending(eq(overdue), eq(caller), anyString(), anyString())).thenReturn(Optional.empty());
        doThrow(new org.springframework.transaction.TransactionSystemException("response lost")).when(manager).commit(status);
        assertThatThrownBy(() -> service.cancel(cancel, caller)).hasMessage("SERVICE_UNAVAILABLE");
        verify(repository, times(1)).begin(false); verify(repository, times(1)).expirePending(overdue, caller); verifyNoInteractions(cipher);
    }
    private Task cancelTask(Task original, String status, String key, String fingerprint) {
        return new Task(original.id(), original.taskId(), binding, subject, account, null, account, original.hmac(), original.mask(), original.businessType(), status,
                status.equals("CANCELLED") ? "TASK_CANCELLED" : null, original.ttl(), original.expiresAt(), original.key(), original.fingerprint(), original.createdAt(), 1,
                status.equals("PENDING") ? null : time, key, fingerprint);
    }
    public static final class CreateUniqueFailure extends SQLException {
        private final CreateUniqueServerError server;
        private final Runnable beforeClassification;
        CreateUniqueFailure(String constraint, Runnable beforeClassification) {
            super("synthetic unique violation", "23505");
            this.server = new CreateUniqueServerError(constraint);
            this.beforeClassification = beforeClassification;
        }
        public CreateUniqueServerError getServerErrorMessage() {
            beforeClassification.run();
            return server;
        }
    }
    public record CreateUniqueServerError(String constraint) {
        public String getConstraint() { return constraint; }
    }
}
