package com.onecall.core.ivr.internal.customeroutboundtask;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.*;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskRepository.*;
import com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay;
import com.onecall.core.activation_consent.outboundtasklock.OutboundTaskActivationLock;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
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

}
