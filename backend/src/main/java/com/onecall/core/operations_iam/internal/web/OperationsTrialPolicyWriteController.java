package com.onecall.core.operations_iam.internal.web;

import static com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.*;
import com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.json.JsonMapper;

@RestController
@Profile("web")
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@Lazy
public final class OperationsTrialPolicyWriteController {
    private final ObjectProvider<OperationsTrialPolicyCommand> commands;
    private final OperationsProblemWriter problems;
    private final TrialPolicyWriteRequestBinder binder = new TrialPolicyWriteRequestBinder();
    private final JsonMapper mapper = JsonMapper.builder().build();
    public OperationsTrialPolicyWriteController(ObjectProvider<OperationsTrialPolicyCommand> commands, OperationsProblemWriter problems) {
        this.commands = commands; this.problems = problems;
    }
    @PostMapping("/api/v1/operations/trial-policies")
    public void createOperationsTrialPolicyDraft(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Caller caller = caller(request); var parsed = binder.create(body(request), caller);
        var result = command().create(parsed);
        if (result == null) throw new Failure(Code.INTERNAL);
        draft(result.draft(), result.created() ? 201 : 200, response);
    }
    @PutMapping("/api/v1/operations/trial-policies/{policyVersionId}/draft")
    public void replaceOperationsTrialPolicyDraft(@PathVariable String policyVersionId, HttpServletRequest request, HttpServletResponse response) throws IOException {
        Caller caller = caller(request); var parsed = binder.replace(policyVersionId, body(request), caller);
        draft(command().replace(parsed), 200, response);
    }
    @PostMapping("/api/v1/operations/trial-policies/{policyVersionId}/publications")
    public void publishOperationsTrialPolicy(@PathVariable String policyVersionId, HttpServletRequest request, HttpServletResponse response) throws IOException {
        Caller caller = caller(request); var parsed = binder.publish(policyVersionId, body(request), caller);
        state(command().publish(parsed), response);
    }
    @PostMapping("/api/v1/operations/trial-policies/{policyVersionId}/disables")
    public void disableOperationsTrialPolicy(@PathVariable String policyVersionId, HttpServletRequest request, HttpServletResponse response) throws IOException {
        Caller caller = caller(request); var parsed = binder.disable(policyVersionId, body(request), caller);
        state(command().disable(parsed), response);
    }
    private byte[] body(HttpServletRequest request) {
        if (request.getHeaders("Idempotency-Key").hasMoreElements()) throw new Failure(Code.VALIDATION_FAILED);
        try { return request.getInputStream().readNBytes(8193); }
        catch (IOException invalid) { throw new Failure(Code.VALIDATION_FAILED); }
    }
    private Caller caller(HttpServletRequest request) {
        if (!(request.getUserPrincipal() instanceof OperationsRequestPrincipal principal) || principal.caller() == null) throw new Failure(Code.UNAUTHENTICATED);
        return new Caller(principal.caller().employeeId(), OperationsBoundaryFilter.trace(request));
    }
    private OperationsTrialPolicyCommand command() {
        try { var values = commands.stream().limit(2).toList(); if (values.size() == 1) return values.getFirst(); }
        catch (RuntimeException unavailable) { throw new Failure(Code.SERVICE_UNAVAILABLE); }
        throw new Failure(Code.SERVICE_UNAVAILABLE);
    }
    private Map<String, Object> fields(java.util.UUID id, String campaign, int version, int seconds, int days, boolean enabled, int revision, java.time.Instant published) {
        var values = new LinkedHashMap<String, Object>();
        values.put("policyVersionId", id); values.put("campaignKey", campaign); values.put("versionNo", version);
        values.put("grantedSeconds", seconds); values.put("validDays", days); values.put("enabled", enabled);
        values.put("revision", revision); values.put("publishedAt", published == null ? null : published.toString());
        return values;
    }
    private void draft(TrialPolicyDraft draft, int status, HttpServletResponse response) throws IOException {
        if (draft == null) throw new Failure(Code.INTERNAL);
        var values = fields(draft.policyVersionId(), draft.campaignKey(), draft.versionNo(), draft.grantedSeconds(), draft.validDays(), false, draft.revision(), null);
        values.put("snapshotSha256", draft.snapshotSha256()); success(values, status, response);
    }
    private void state(TrialPolicyState state, HttpServletResponse response) throws IOException {
        if (state == null) throw new Failure(Code.INTERNAL);
        var values = fields(state.policyVersionId(), state.campaignKey(), state.versionNo(), state.grantedSeconds(), state.validDays(), state.enabled(), state.revision(), state.publishedAt());
        values.put("currentEnabledPolicyVersionId", state.currentEnabledPolicyVersionId()); success(values, 200, response);
    }
    private void success(Map<String, Object> values, int status, HttpServletResponse response) throws IOException {
        byte[] body = mapper.writeValueAsBytes(values);
        problems.headers(response); response.setStatus(status); response.setContentType("application/json"); response.setContentLength(body.length); response.getOutputStream().write(body);
    }
    @ExceptionHandler(Failure.class)
    public void known(Failure failure, HttpServletRequest request, HttpServletResponse response) throws IOException { problems.write(response, failure.code(), OperationsBoundaryFilter.trace(request)); }
    @ExceptionHandler(Exception.class)
    public void unexpected(Exception failure, HttpServletRequest request, HttpServletResponse response) throws IOException { problems.write(response, Code.INTERNAL, OperationsBoundaryFilter.trace(request)); }
}
