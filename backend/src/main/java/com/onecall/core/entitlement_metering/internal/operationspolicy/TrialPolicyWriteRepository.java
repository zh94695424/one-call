package com.onecall.core.entitlement_metering.internal.operationspolicy;

import static com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.*;
import com.onecall.core.operations_iam.employeeauthority.EmployeeAuthorityReadPort.TransactionWitness;

interface TrialPolicyWriteRepository {
    TransactionWitness begin();
    void entitlementRole(TransactionWitness witness);
    void lockCampaign(TransactionWitness witness);
    void returnToLogin(TransactionWitness witness);
    void restore(TransactionWitness witness);
    void quarantine();
    CreateResult create(CreateCommand command, boolean recovery);
    TrialPolicyDraft replace(ReplaceCommand command, boolean recovery);
    TrialPolicyState publish(PublishCommand command, boolean recovery);
    TrialPolicyState disable(DisableCommand command, boolean recovery);
}
