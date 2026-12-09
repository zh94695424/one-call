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
}
