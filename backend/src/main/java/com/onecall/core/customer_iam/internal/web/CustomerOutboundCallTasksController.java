package com.onecall.core.customer_iam.internal.web;

import com.onecall.core.customer_iam.internal.application.CustomerContextException;
import com.onecall.core.customer_iam.internal.application.CustomerOutboundCallTaskApplicationService;
import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.CreateCommand;
import com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.CancelCommand;
import com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException;
import com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException.Code;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.security.Principal;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("web")
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class CustomerOutboundCallTasksController {
    private final ObjectProvider<CustomerOutboundCallTaskApplicationService> services;
    private final CustomerProblemWriter problems;
    private final CustomerOutboundCallTaskJsonBinder binder = new CustomerOutboundCallTaskJsonBinder();
    public CustomerOutboundCallTasksController(@Qualifier("customerOutboundCallTaskApplicationService") ObjectProvider<CustomerOutboundCallTaskApplicationService> services, CustomerProblemWriter problems) {
        this.services = services; this.problems = problems;
    }
    @PostMapping(path = "/api/v1/customer/outbound-call-tasks", produces = "application/json")
    public CustomerOutboundCallTaskDtos.Task create(Principal principal, HttpServletRequest request, HttpServletResponse response) {
        if (!(principal instanceof CustomerRequestPrincipal customer)) throw new OutboundCallTaskException(Code.UNAUTHENTICATED);
        CustomerOutboundCallTaskDtos.CreateRequest body;
        try { body = binder.bind(request.getInputStream().readNBytes(8193)); }
        catch (IllegalArgumentException invalid) { throw new OutboundCallTaskException(Code.VALIDATION_FAILED); }
        catch (IOException unavailable) { throw new OutboundCallTaskException(Code.SERVICE_UNAVAILABLE); }
        var result = service().create(customer.caller(), new CreateCommand(body.callerBindingId(), body.callee(), body.businessType(), body.clientReference(), CustomerBoundaryFilter.idempotencyKey(request)));
        response.setStatus(result.replayed() ? 200 : 201);
        return CustomerOutboundCallTaskDtos.Task.from(result.task());
    }
    @GetMapping(path = "/api/v1/customer/outbound-call-tasks/{taskId}", produces = "application/json")
    public CustomerOutboundCallTaskDtos.Task get(@PathVariable("taskId") String taskId, Principal principal) {
        if (!(principal instanceof CustomerRequestPrincipal customer)) throw new OutboundCallTaskException(Code.UNAUTHENTICATED);
        return CustomerOutboundCallTaskDtos.Task.from(service().get(customer.caller(), taskId));
    }
    private CustomerOutboundCallTaskApplicationService service() {
        try { return services.getObject(); }
        catch (RuntimeException failure) { throw new OutboundCallTaskException(Code.SERVICE_UNAVAILABLE); }
    }
    @PostMapping(path = "/api/v1/customer/outbound-call-tasks/{taskId}/cancellations", produces = "application/json")
    public CustomerOutboundCallTaskDtos.Task cancel(@PathVariable("taskId") String taskId, Principal principal, HttpServletRequest request) {
        if (!(principal instanceof CustomerRequestPrincipal customer)) throw new OutboundCallTaskException(Code.UNAUTHENTICATED);
        CustomerOutboundCallTaskDtos.CancelRequest body;
        try { body = binder.bindCancellation(request.getInputStream().readNBytes(8193)); }
        catch (IllegalArgumentException invalid) { throw new OutboundCallTaskException(Code.VALIDATION_FAILED); }
        catch (IOException unavailable) { throw new OutboundCallTaskException(Code.SERVICE_UNAVAILABLE); }
        return CustomerOutboundCallTaskDtos.Task.from(service().cancel(customer.caller(),
                new CancelCommand(taskId, body.clientReference(), CustomerBoundaryFilter.idempotencyKey(request))));
    }
    @ExceptionHandler(OutboundCallTaskException.class)
    public void known(OutboundCallTaskException failure, HttpServletRequest request, HttpServletResponse response) throws IOException { problems.write(response, failure.code(), CustomerBoundaryFilter.trace(request)); }
    @ExceptionHandler(CustomerContextException.class)
    public void knownContext(CustomerContextException failure, HttpServletRequest request, HttpServletResponse response) throws IOException { problems.write(response, failure.code(), CustomerBoundaryFilter.trace(request)); }
    @ExceptionHandler(Exception.class)
    public void unexpected(Exception failure, HttpServletRequest request, HttpServletResponse response) throws IOException { problems.write(response, Code.INTERNAL, CustomerBoundaryFilter.trace(request)); }
}
