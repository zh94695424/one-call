package com.onecall.core.entitlement_metering.internal.operationspolicy;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.*;
import com.onecall.core.operations_iam.employeeauthority.EmployeeAuthorityReadPort;
import com.onecall.core.operations_iam.employeeauthority.EmployeeAuthorityReadPort.EmployeeAuthoritySnapshot;
import com.onecall.core.operations_iam.employeeauthority.EmployeeAuthorityReadPort.TransactionWitness;
import java.sql.SQLException;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.*;

class OperationsTrialPolicyCommandTests {
    final TransactionTemplate transaction=mock(TransactionTemplate.class);
    final EmployeeAuthorityReadPort authority=mock(EmployeeAuthorityReadPort.class);
    final TrialPolicyWriteRepository repository=mock(TrialPolicyWriteRepository.class);
    final UUID employee=new UUID(49,1), policy=new UUID(49,2);
    final Caller caller=new Caller(employee,new UUID(49,3));
    final TransactionWitness witness=new TransactionWitness("login",10,20);
    final CreateCommand create=new CreateCommand(1,60,1,"prompt-α-😀","a".repeat(64),caller);
    final ReplaceCommand replace=new ReplaceCommand(policy,1,60,1,"prompt-α-😀","a".repeat(64),caller);
    final PublishCommand publish=new PublishCommand(policy,null,1,caller);
    final DisableCommand disable=new DisableCommand(policy,2,caller);
    final TrialPolicyDraft draft=new TrialPolicyDraft(policy,"FIRST-TRIAL",1,60,1,false,null,1,"a".repeat(64));
    final TrialPolicyState state=new TrialPolicyState(policy,"FIRST-TRIAL",1,60,1,true,2,java.time.Instant.EPOCH,policy);
    final DefaultOperationsTrialPolicyCommand command=new DefaultOperationsTrialPolicyCommand(transaction,authority,repository);
    final List<SimpleTransactionStatus> statuses=new ArrayList<>();
    @BeforeEach void setup() {
        when(transaction.execute(any())).thenAnswer(invocation -> { var status=new SimpleTransactionStatus(); statuses.add(status); TransactionCallback<?> callback=invocation.getArgument(0); return callback.doInTransaction(status); });
        when(repository.begin()).thenReturn(witness);
        when(authority.read(employee,witness)).thenReturn(new EmployeeAuthoritySnapshot(employee,"ACTIVE","ADMIN",1));
        when(repository.create(create,false)).thenReturn(new CreateResult(draft,true)); when(repository.replace(replace,false)).thenReturn(draft);
        when(repository.publish(publish,false)).thenReturn(state); when(repository.disable(disable,false)).thenReturn(state);
    }
    void failure(Runnable action,Code code) { assertThatThrownBy(action::run).isInstanceOfSatisfying(Failure.class,known -> assertThat(known.code()).isEqualTo(code)); }
    RuntimeException sql(String state) { return new org.jooq.exception.DataAccessException("PRIVATE",new SQLException("PRIVATE",state)); }
    @Test void allFourCommandsRequireTwoFreshAdminReads() { command.create(create); command.replace(replace); command.publish(publish); command.disable(disable); verify(authority,times(8)).read(employee,witness); verify(repository,times(4)).restore(witness); }
    @Test void exactRoleResetAndWitnessOrderSurroundsCampaignLock() { command.create(create); var order=inOrder(repository,authority); order.verify(repository).begin(); order.verify(authority).read(employee,witness); order.verify(repository).entitlementRole(witness); order.verify(repository).lockCampaign(witness); order.verify(repository).returnToLogin(witness); order.verify(authority).read(employee,witness); order.verify(repository).entitlementRole(witness); order.verify(repository).create(create,false); order.verify(repository).restore(witness); }
    @Test void opsAndDisabledAuthorityCannotReachOwnerDml() { for(String[] pair:List.of(new String[]{"ACTIVE","OPS"},new String[]{"DISABLED","ADMIN"})) { when(authority.read(employee,witness)).thenReturn(new EmployeeAuthoritySnapshot(employee,pair[0],pair[1],1)); failure(() -> command.create(create),Code.FORBIDDEN); } verify(repository,never()).create(any(),anyBoolean()); assertThat(statuses).allMatch(SimpleTransactionStatus::isRollbackOnly); }
    @Test void revocationWhileWaitingIsRecheckedBeforeOwnerRead() { when(authority.read(employee,witness)).thenReturn(new EmployeeAuthoritySnapshot(employee,"ACTIVE","ADMIN",1),new EmployeeAuthoritySnapshot(employee,"ACTIVE","OPS",2)); failure(() -> command.publish(publish),Code.FORBIDDEN); verify(repository).lockCampaign(witness); verify(repository).returnToLogin(witness); verify(repository,never()).publish(any(),anyBoolean()); }
    @Test void missingMalformedAndUnavailableAuthorityFailClosed() { for(EmployeeAuthoritySnapshot value:Arrays.asList(null,new EmployeeAuthoritySnapshot(employee,"UNKNOWN","ADMIN",1),new EmployeeAuthoritySnapshot(employee,"ACTIVE","OWNER",1),new EmployeeAuthoritySnapshot(employee,"ACTIVE","ADMIN",0),new EmployeeAuthoritySnapshot(policy,"ACTIVE","ADMIN",1))) { when(authority.read(employee,witness)).thenReturn(value); failure(() -> command.create(create),Code.SERVICE_UNAVAILABLE); } when(authority.read(employee,witness)).thenThrow(new EmployeeAuthorityReadPort.Failure(EmployeeAuthorityReadPort.Code.SERVICE_UNAVAILABLE,"40001")); failure(() -> command.create(create),Code.SERVICE_UNAVAILABLE); verify(repository,never()).create(any(),anyBoolean()); }
    @Test void invalidPortMetadataFailsBeforeTransactionAndAuthority() { failure(() -> command.create(new CreateCommand(1,60,1," ",create.contentSha256(),caller)),Code.VALIDATION_FAILED); failure(() -> command.replace(new ReplaceCommand(policy,1,60,1,create.promptVersion(),"A".repeat(64),caller)),Code.VALIDATION_FAILED); failure(() -> command.publish(new PublishCommand(policy,null,0,caller)),Code.VALIDATION_FAILED); verifyNoInteractions(transaction,authority,repository); }
    @Test void untrustedCallerCannotStartOwnerTransaction() { failure(() -> command.create(new CreateCommand(1,60,1,create.promptVersion(),create.contentSha256(),null)),Code.UNAUTHENTICATED); verifyNoInteractions(transaction,authority,repository); }
    @Test void currentStateReplaysAndDomainFailuresPassThroughWithoutRecovery() { when(repository.create(create,false)).thenReturn(new CreateResult(draft,false)); assertThat(command.create(create).created()).isFalse(); for(Code code:List.of(Code.TRIAL_POLICY_DRAFT_CONFLICT,Code.TRIAL_POLICY_DRAFT_STALE_VIEW,Code.NOT_FOUND)) { doThrow(new Failure(code)).when(repository).replace(replace,false); failure(() -> command.replace(replace),code); } verify(repository,never()).replace(any(),eq(true)); }
    @Test void publicationAndDisableExpectedStateErrorsRemainDistinct() { for(Code code:List.of(Code.NOT_FOUND,Code.TRIAL_POLICY_PUBLICATION_CONFLICT,Code.TRIAL_POLICY_STALE_VIEW)) { doThrow(new Failure(code)).when(repository).publish(publish,false); doThrow(new Failure(code)).when(repository).disable(disable,false); failure(() -> command.publish(publish),code); failure(() -> command.disable(disable),code); } verify(repository,never()).publish(any(),eq(true)); verify(repository,never()).disable(any(),eq(true)); }
    @Test void uniqueSerializationAndCommitLossHaveOneNoWriteRecovery() {
        for(String sqlstate:List.of("23505","40001","08006")) for(boolean resolved:List.of(true,false)) {
            reset(repository); when(repository.begin()).thenReturn(witness);
            doThrow(sql(sqlstate)).when(repository).create(create,false);
            if(resolved) {
                when(repository.create(create,true)).thenReturn(new CreateResult(draft,false));
                assertThat(command.create(create).created()).isFalse();
            } else {
                doThrow(new Failure(Code.SERVICE_UNAVAILABLE)).when(repository).create(create,true);
                failure(() -> command.create(create),Code.SERVICE_UNAVAILABLE);
            }
            verify(repository).create(create,false); verify(repository).create(create,true);
            verify(repository,times(2)).lockCampaign(witness);
            verify(repository,times(sqlstate.equals("08006")?1:0)).quarantine();
        }
    }
    @Test void initialLockTimeoutIsConflictButRecoveryTimeoutIsUnavailable() { doThrow(sql("55P03")).when(repository).create(create,false); failure(() -> command.create(create),Code.TRIAL_POLICY_DRAFT_CONFLICT); doThrow(sql("55P03")).when(repository).publish(publish,false); failure(() -> command.publish(publish),Code.TRIAL_POLICY_PUBLICATION_CONFLICT); doThrow(sql("40001")).when(repository).create(create,false); doThrow(sql("55P03")).when(repository).create(create,true); failure(() -> command.create(create),Code.SERVICE_UNAVAILABLE); verify(repository,times(1)).create(create,true); }
    @Test void failuresRollbackAndCleanupCannotProduceSuccess() { doThrow(new IllegalStateException("PRIVATE")).when(repository).replace(replace,false); failure(() -> command.replace(replace),Code.INTERNAL); assertThat(statuses.getFirst().isRollbackOnly()).isTrue(); doThrow(TrialPolicyWriteSemantics.unavailable()).when(repository).restore(witness); failure(() -> command.create(create),Code.SERVICE_UNAVAILABLE); verify(repository,never()).create(any(),eq(true)); }
}
