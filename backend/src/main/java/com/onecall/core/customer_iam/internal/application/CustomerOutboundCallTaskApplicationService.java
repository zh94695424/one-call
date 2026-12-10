package com.onecall.core.customer_iam.internal.application;

import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService;
import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.*;
import com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException;
import com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException.Code;
import org.springframework.beans.factory.ObjectProvider;

public final class CustomerOutboundCallTaskApplicationService {
    private final ObjectProvider<CustomerOutboundCallTaskService> owners;
    public CustomerOutboundCallTaskApplicationService(ObjectProvider<CustomerOutboundCallTaskService> owners) { this.owners = owners; }
    public void requireContext(TrustedCustomerCaller caller) { caller(caller); }
    public CreateResult create(TrustedCustomerCaller caller, CreateCommand command) { return owner().create(command, caller(caller)); }
    public TaskView get(TrustedCustomerCaller caller, String taskId) { return owner().get(taskId, caller(caller)); }
    public TaskView cancel(TrustedCustomerCaller caller, CancelCommand command) { return owner().cancel(command, caller(caller)); }
    private CustomerOutboundCallTaskService owner() {
        try { return owners.getObject(); }
        catch (RuntimeException failure) { throw new OutboundCallTaskException(Code.SERVICE_UNAVAILABLE); }
    }
    private static Caller caller(TrustedCustomerCaller caller) {
        if (caller == null || caller.accountId() == null || caller.channel() == null || caller.selectedWorkspace() == null
                || caller.selectedWorkspace().workspaceType() == null
                || (caller.selectedWorkspace().workspaceType() == CustomerContext.WorkspaceType.PERSONAL)
                != (caller.selectedWorkspace().organizationId() == null)) throw new OutboundCallTaskException(Code.SERVICE_UNAVAILABLE);
        return new Caller(caller.accountId(), caller.channel().name(), caller.selectedWorkspace().workspaceType().name(), caller.selectedWorkspace().organizationId());
    }
}
