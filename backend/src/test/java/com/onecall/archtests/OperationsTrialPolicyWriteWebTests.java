package com.onecall.archtests;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.*;
import com.onecall.archtests.support.SyntheticEmployeeSessions;
import com.onecall.core.operations_iam.internal.security.*;
import com.onecall.core.operations_iam.internal.web.*;
import com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand;
import java.util.*;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

class OperationsTrialPolicyWriteWebTests {
    final UUID policy=new UUID(49,1),employee=new UUID(49,2);
    final String base="/api/v1/operations/trial-policies";
    final String create="{\"versionNo\":1,\"grantedSeconds\":60,\"validDays\":1,\"promptVersion\":\"prompt-α-😀\",\"contentSha256\":\""+"a".repeat(64)+"\"}";
    final String replace=create.replace("versionNo","expectedRevision");
    final TrialPolicyDraft draft=new TrialPolicyDraft(policy,"FIRST-TRIAL",1,60,1,false,null,1,"b".repeat(64));
    final TrialPolicyState state=new TrialPolicyState(policy,"FIRST-TRIAL",1,60,1,true,2,Instant.parse("2026-12-04T00:00:00.123456Z"),policy);
    final TrialPolicyState disabledState=new TrialPolicyState(policy,"FIRST-TRIAL",1,60,1,false,3,state.publishedAt(),null);
    final DefaultListableBeanFactory beans=new DefaultListableBeanFactory();
    final OperationsTrialPolicyCommand command=mock(OperationsTrialPolicyCommand.class);
    final SyntheticEmployeeSessions sessions=new SyntheticEmployeeSessions();
    final JsonMapper json=JsonMapper.builder().build();
    MockMvc mvc;
    @BeforeEach void setup() {
        sessions.sessions.put("valid",new VerifiedEmployeeSession(employee,EmployeeBearerAuthenticator.AUDIENCE));
        sessions.sessions.put("wrong",new VerifiedEmployeeSession(employee,"customer"));
        beans.registerSingleton("sessions",sessions); beans.registerSingleton("command",command);
        when(command.create(any())).thenReturn(new CreateResult(draft,true)); when(command.replace(any())).thenReturn(draft);
        when(command.publish(any())).thenReturn(state); when(command.disable(any())).thenReturn(disabledState);
        var problems=new OperationsProblemWriter();
        mvc=MockMvcBuilders.standaloneSetup(new OperationsTrialPolicyWriteController(beans.getBeanProvider(OperationsTrialPolicyCommand.class),problems))
                .addFilters(new OperationsBoundaryFilter(new EmployeeBearerAuthenticator(beans.getBeanProvider(EmployeeSessionVerifier.class)),problems,beans.getBeanProvider(com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort.class))).build();
    }
    MockHttpServletRequestBuilder write(String method,String suffix,String body) { String path=base+suffix; return request(org.springframework.http.HttpMethod.valueOf(method),path).servletPath(path).header("Authorization","Bearer valid").contentType("application/json").accept("application/json").content(body); }
    org.springframework.mock.web.MockHttpServletResponse response(MockHttpServletRequestBuilder request,int status) throws Exception { var response=mvc.perform(request).andReturn().getResponse(); assertThat(response.getStatus()).isEqualTo(status); assertThat(response.getHeader("Cache-Control")).isEqualTo("no-store"); assertThat(response.getHeader("X-Content-Type-Options")).isEqualTo("nosniff"); assertThat(response.getContentLength()).isEqualTo(response.getContentAsByteArray().length); assertThat(response.getCookies()).isEmpty(); return response; }
    void problem(MockHttpServletRequestBuilder request,int status,String code) throws Exception { var response=response(request,status); var body=json.readTree(response.getContentAsString()); assertThat(body.propertyNames()).containsExactlyInAnyOrder("type","title","status","code","traceId"); assertThat(body.path("code").asString()).isEqualTo(code); assertThat(response.getHeader("WWW-Authenticate")).isEqualTo(status==401?"Bearer":null); }
    @Test void createAndIdenticalReplayHaveExactNineKeyDraftBody() throws Exception { var first=response(write("POST","",create),201); when(command.create(any())).thenReturn(new CreateResult(draft,false)); assertThat(response(write("POST","",create),200).getContentAsString()).isEqualTo(first.getContentAsString()); assertThat(json.readTree(first.getContentAsString()).propertyNames()).containsExactlyInAnyOrder("policyVersionId","campaignKey","versionNo","grantedSeconds","validDays","enabled","publishedAt","revision","snapshotSha256"); verify(command,times(2)).create(argThat(parsed -> parsed.promptVersion().equals("prompt-α-😀")&&parsed.contentSha256().equals("a".repeat(64))&&parsed.caller().employeeId().equals(employee))); }
    @Test void replacementRetainsClosedDraftProjectionAndNullPublication() throws Exception { var body=json.readTree(response(write("PUT","/"+policy+"/draft",replace),200).getContentAsString()); assertThat(body.size()).isEqualTo(9); assertThat(body.path("enabled").asBoolean()).isFalse(); assertThat(body.path("publishedAt").isNull()).isTrue(); verify(command).replace(argThat(parsed -> parsed.policyVersionId().equals(policy)&&parsed.promptVersion().equals("prompt-α-😀"))); }
    @Test void publishAndDisableHaveExactNineKeyStateProjection() throws Exception {
        for(String action:List.of("publications","disables")) {
            boolean publication=action.equals("publications");
            String body=publication?"{\"expectedRevision\":1,\"expectedEnabledPolicyVersionId\":null}":"{\"expectedRevision\":2}";
            var value=json.readTree(response(write("POST","/"+policy+"/"+action,body),200).getContentAsString());
            assertThat(value.propertyNames()).containsExactlyInAnyOrder("policyVersionId","campaignKey","versionNo","grantedSeconds","validDays","enabled","revision","publishedAt","currentEnabledPolicyVersionId");
            assertThat(value.path("publishedAt").asString()).isEqualTo("2026-12-04T00:00:00.123456Z");
            assertThat(value.path("enabled").asBoolean()).isEqualTo(publication);
            assertThat(value.path("revision").asInt()).isEqualTo(publication?2:3);
            if(publication) {
                assertThat(value.path("currentEnabledPolicyVersionId").asString()).isEqualTo(policy.toString());
                verify(command).publish(argThat(parsed -> parsed.policyVersionId().equals(policy)&&parsed.expectedRevision()==1&&parsed.expectedEnabledPolicyVersionId()==null&&parsed.caller().employeeId().equals(employee)));
                verify(command,never()).disable(any());
            } else {
                assertThat(value.path("currentEnabledPolicyVersionId").isNull()).isTrue();
                verify(command).disable(argThat(parsed -> parsed.policyVersionId().equals(policy)&&parsed.expectedRevision()==2&&parsed.caller().employeeId().equals(employee)));
                verify(command,times(1)).publish(any());
            }
        }
        verifyNoMoreInteractions(command);
    }
    @Test void authenticationPrecedesBodyAndBodyPrecedesAuthority() throws Exception { problem(post(base).servletPath(base).content("{"),401,"UNAUTHENTICATED"); when(command.create(any())).thenThrow(new Failure(Code.FORBIDDEN)); problem(write("POST","","{}"),422,"VALIDATION_FAILED"); verifyNoInteractions(command); problem(write("POST","",create),403,"FORBIDDEN"); }
    @Test void missingNullWrongTypeAndUnknownMetadataFailBeforeCommandLookup() throws Exception {
        String oversized=create+" ".repeat(8193-create.getBytes(java.nio.charset.StandardCharsets.UTF_8).length);
        assertThat(oversized.getBytes(java.nio.charset.StandardCharsets.UTF_8)).hasSize(8193);
        for(String body:List.of("{}",create.replace(",\"promptVersion\":\"prompt-α-😀\"",""),create.replace("\"prompt-α-😀\"","null"),create.replace("\"prompt-α-😀\"","1"),create.replace("{","{\"policyCode\":\"FIRST-TRIAL\","),create+"{}",create.replace("{","{\"versionNo\":1,"),oversized)) problem(write("POST","",body),422,"VALIDATION_FAILED");
        var rejected=response(write("POST","",oversized),422);
        assertThat(rejected.getContentAsString()).doesNotContain("prompt-α-😀","a".repeat(64),"8192","8193","Exception");
        verifyNoInteractions(command);
    }
    @Test void aliasesAndUnsupportedVerbsFailBeforeAuthentication() throws Exception { for(String path:List.of(base+"/x;y/draft",base+"/x%25/draft")) problem(request(org.springframework.http.HttpMethod.POST,java.net.URI.create(path)).with(request -> { request.setServletPath(path); return request; }),404,"NOT_FOUND"); for(String method:List.of("GET","PUT","DELETE","PATCH","HEAD","OPTIONS","TRACE")) if(!method.equals("GET")) { var response=mvc.perform(request(org.springframework.http.HttpMethod.valueOf(method),base).servletPath(base)).andReturn().getResponse(); assertThat(response.getStatus()).isEqualTo(404); } verifyNoInteractions(command); }
    @Test void domainAndStandardFailuresMapWithoutPrivateDetail() throws Exception { for(Code code:Code.values()) { doThrow(new Failure(code)).when(command).create(any()); int status=switch(code) { case UNAUTHENTICATED ->401; case FORBIDDEN ->403; case NOT_FOUND ->404; case VALIDATION_FAILED ->422; case RATE_LIMITED ->429; case SERVICE_UNAVAILABLE ->503; case INTERNAL ->500; default ->409; }; problem(write("POST","",create),status,code.name()); } }
    @Test void absentAmbiguousAndUnavailableProvidersAreSanitized() throws Exception { beans.destroySingleton("command"); problem(write("POST","",create),503,"SERVICE_UNAVAILABLE"); beans.registerSingleton("first",command); beans.registerSingleton("second",mock(OperationsTrialPolicyCommand.class)); problem(write("POST","",create),503,"SERVICE_UNAVAILABLE"); verifyNoInteractions(command); }
    @Test void invalidIdentityAndTransportHeadersNeverInvokeOwner() throws Exception { problem(write("PUT","/1-1-1-1-1/draft",replace),422,"VALIDATION_FAILED"); problem(write("POST","",create).contentType("text/plain"),422,"VALIDATION_FAILED"); problem(write("POST","",create).header("Idempotency-Key","not-supported"),422,"VALIDATION_FAILED"); verifyNoInteractions(command); }
    @Test void defaultAndCustomErrorDispatchKeepExistingPassThrough() throws Exception { var problems=new OperationsProblemWriter(); var filter=new OperationsBoundaryFilter(new EmployeeBearerAuthenticator(beans.getBeanProvider(EmployeeSessionVerifier.class)),problems,beans.getBeanProvider(com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort.class)); for(String error:List.of("/error","/custom-error")) { var request=new org.springframework.mock.web.MockHttpServletRequest("POST",error); request.setDispatcherType(jakarta.servlet.DispatcherType.ERROR); request.setAttribute(jakarta.servlet.RequestDispatcher.ERROR_REQUEST_URI,base); request.setAttribute(jakarta.servlet.RequestDispatcher.ERROR_STATUS_CODE,500); var response=new org.springframework.mock.web.MockHttpServletResponse(); var calls=new java.util.concurrent.atomic.AtomicInteger(); filter.doFilter(request,response,(incoming,outgoing)->calls.incrementAndGet()); assertThat(calls.get()).isEqualTo(1); } verifyNoInteractions(command); }
}
