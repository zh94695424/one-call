package com.onecall.archtests;

import static org.assertj.core.api.Assertions.*;
import com.onecall.core.ivr.internal.web.*;
import com.onecall.core.ivr.internal.inboundresolve.*;
import jakarta.servlet.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.mock.web.*;

class IvrInboundResolveWebTests {
    private final String json="{\"callId\":\"call\",\"purpose\":\"INBOUND_RESOLVE\",\"protocolVersion\":\"v1\"}";
    private final UUID service=UUID.randomUUID();
    private IvrInboundProviders.VerifiedFacts facts(boolean callerless){return new IvrInboundProviders.VerifiedFacts(callerless?IvrInboundProviders.CallerObservation.VERIFIED_CALLERLESS:IvrInboundProviders.CallerObservation.TRUSTED,callerless?null:"12345678",callerless?null:"MOBILE","87654321","node","INBOUND",service,"call","v1",null);}
    private MockHttpServletRequest request(String method,String path,String body){var r=new MockHttpServletRequest(method,path);r.setServletPath(path);r.setContent(body.getBytes(StandardCharsets.UTF_8));r.addHeader("X-ONECALL-SIGNATURE","signature");r.addHeader("X-ONECALL-TIMESTAMP","timestamp");r.addHeader("X-ONECALL-NONCE","nonce");return r;}
    private MockHttpServletResponse filter(MockHttpServletRequest request,IvrInboundProviders.TrustedIngressVerifier verifier,FilterChain chain)throws Exception{
        var beans=new StaticListableBeanFactory();if(verifier!=null)beans.addBean("verifier",verifier);
        var response=new MockHttpServletResponse();new IvrBoundaryFilter(beans.getBeanProvider(IvrInboundProviders.TrustedIngressVerifier.class),beans.getBeanProvider(com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmProviders.TrustedConfirmationVerifier.class),beans.getBeanProvider(com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class), beans.getBeanProvider(com.onecall.core.ivr.internal.callevent.IvrCallEventProviders.TrustedEventVerifier.class),new IvrProblemWriter(),"/custom-error").doFilter(request,response,chain);return response;
    }
    @Test void admitsOnlyExactResolveRouteAndMethod()throws Exception{
        for(String path:List.of("/api/v1/ivr/inbound/resolve/","/api/v1/ivr/inbound/resolve;x","/api/v1/ivr/inbound%2fresolve","/api/v1/ivr/inbound/resolve.json","/api/v1/ivr/inbound/confirm")){
            var response=filter(request("POST",path,json),(r,b)->{throw new AssertionError("unadmitted verifier");},(r,s)->{throw new AssertionError("unadmitted chain");});assertThat(response.getStatus()).isEqualTo(404);
        }
        var query=request("POST",IvrBoundaryFilter.ROUTE,json);query.setQueryString("x=1");assertThat(filter(query,null,(r,s)->{}).getStatus()).isEqualTo(404);
        for(String method:List.of("GET","PUT","PATCH","DELETE","HEAD","OPTIONS"))assertThat(filter(request(method,IvrBoundaryFilter.ROUTE,json),null,(r,s)->{}).getStatus()).isEqualTo(404);
    }
    @Test void authenticatesBeforeBindingWithoutAudienceFallback()throws Exception{
        var request=request("POST",IvrBoundaryFilter.ROUTE,"not-json");request.addHeader("Authorization","Bearer customer");request.addHeader("X-Caller","12345678");
        assertThat(filter(request,(r,b)->new IvrInboundProviders.Denied<>(IvrInboundResolveException.Code.UNAUTHENTICATED),(r,s)->{throw new AssertionError();}).getStatus()).isEqualTo(401);
        assertThat(filter(request,null,(r,s)->{throw new AssertionError();}).getStatus()).isEqualTo(503);
        assertThat(filter(request,(r,b)->new IvrInboundProviders.Denied<>(IvrInboundResolveException.Code.FORBIDDEN),(r,s)->{}).getStatus()).isEqualTo(403);
        var ambiguous=new StaticListableBeanFactory();
        for(String name:List.of("first","second"))ambiguous.addBean(name,(IvrInboundProviders.TrustedIngressVerifier)(r,b)->new IvrInboundProviders.Available<>(facts(false)));
        var response=new MockHttpServletResponse();new IvrBoundaryFilter(ambiguous.getBeanProvider(IvrInboundProviders.TrustedIngressVerifier.class),ambiguous.getBeanProvider(com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmProviders.TrustedConfirmationVerifier.class),ambiguous.getBeanProvider(com.onecall.core.ivr.internal.directauthorization.IvrDirectAuthorizationProviders.TrustedDirectAuthorizationVerifier.class), ambiguous.getBeanProvider(com.onecall.core.ivr.internal.callevent.IvrCallEventProviders.TrustedEventVerifier.class),new IvrProblemWriter(),"/error").doFilter(request,response,(r,s)->{throw new AssertionError("ambiguous trust admitted");});assertThat(response.getStatus()).isEqualTo(503);
        assertThat(filter(request,(r,b)->{throw new IllegalStateException("private-key-secret");},(r,s)->{}).getContentAsString()).doesNotContain("private-key-secret");

    }
    @Test void bindsOnlyClosedCanonicalRequestAndHeaders()throws Exception{
        var binder=new IvrInboundResolveJsonBinder();
        for(String body:List.of("null","[]","{}",json+" {}",json.replace("\"call\"","null"),json.replace("\"call\"","42"),json.replace("\"call\"","\"call\",\"callId\":\"other\""),json.replace("}",",\"callerNumber\":\"12345678\"}")))
            assertThatThrownBy(()->binder.bind(body.getBytes(StandardCharsets.UTF_8))).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(()->binder.bind(new byte[]{(byte)0xc3,0x28})).isInstanceOf(IvrInboundResolveException.class);
        assertThatThrownBy(()->binder.bind(new byte[8193])).isInstanceOf(IvrInboundResolveException.class);
        var duplicate=request("POST",IvrBoundaryFilter.ROUTE,json);duplicate.addHeader("X-ONECALL-NONCE","second");
        assertThat(filter(duplicate,(r,b)->new IvrInboundProviders.Available<>(facts(true)),(r,s)->{}).getStatus()).isEqualTo(400);
        for(String header:List.of("X-ONECALL-SIGNATURE","X-ONECALL-TIMESTAMP","X-ONECALL-NONCE")) {
            var absent=request("POST",IvrBoundaryFilter.ROUTE,json);absent.removeHeader(header);
            assertThat(filter(absent,(r,b)->new IvrInboundProviders.Available<>(facts(true)),(r,s)->{}).getStatus()).isEqualTo(400);
            if(!header.equals("X-ONECALL-SIGNATURE")) {var excessive=request("POST",IvrBoundaryFilter.ROUTE,json);excessive.removeHeader(header);excessive.addHeader(header,"x".repeat(header.endsWith("TIMESTAMP")?65:129));assertThat(filter(excessive,(r,b)->new IvrInboundProviders.Available<>(facts(true)),(r,s)->{}).getStatus()).isEqualTo(400);}
        }
        var oversized=request("POST",IvrBoundaryFilter.ROUTE,"x".repeat(8193));
        assertThat(filter(oversized,(r,b)->{assertThat(b).as("oversized prefix is never a complete authenticated envelope").isNull();return new IvrInboundProviders.Available<>(facts(true));},(r,s)->{throw new AssertionError();}).getStatus()).isEqualTo(422);

        assertThat(binder.bind(json.replace("call\""," call \"").getBytes(StandardCharsets.UTF_8)).callId()).isEqualTo(" call ");
        String opaque="𐐀".repeat(128);
        assertThat(binder.bind(json.replace("\"call\"","\""+opaque+"\"").getBytes(StandardCharsets.UTF_8)).callId()).isEqualTo(opaque);
        for(String value:List.of("", " ", "𐐀".repeat(129), "\\u0000", "\\ud800")) {
            assertThatThrownBy(()->binder.bind(json.replace("\"call\"","\""+value+"\"").getBytes(StandardCharsets.UTF_8)))
                .isInstanceOfSatisfying(IvrInboundResolveException.class,e->assertThat(e.code()).isEqualTo(IvrInboundResolveException.Code.IVR_ARGUMENT_INVALID));
        }
        for(String field:List.of("callerNumber","accessNumber","nodeId","ownerAccountId","availableRecordingSeconds","reservationId"))
            assertThatThrownBy(()->binder.bind(json.replace("}",",\""+field+"\":\"spoof\"}").getBytes(StandardCharsets.UTF_8)))
                .isInstanceOfSatisfying(IvrInboundResolveException.class,e->assertThat(e.code()).isEqualTo(IvrInboundResolveException.Code.VALIDATION_FAILED));
    }
    @Test void mapsNormalActionsAndOnlyFrozenProblems()throws Exception{
        for(var code:java.util.Arrays.stream(IvrInboundResolveException.Code.values()).filter(code -> code != IvrInboundResolveException.Code.CALL_UNKNOWN && code != IvrInboundResolveException.Code.EVENT_ID_CONFLICT).toList()){
            var response=filter(request("POST",IvrBoundaryFilter.ROUTE,json),(r,b)->new IvrInboundProviders.Available<>(facts(false)),(r,s)->{throw new IvrInboundResolveException(code);});
            assertThat(response.getStatus()).isEqualTo(code.status());assertThat(response.getContentAsString()).contains("\"code\":\""+code.name()+"\"");
            assertThat(response.getHeader("WWW-Authenticate")).isNull();
        }
    }
    @Test void handlesAuthenticatedCallerlessObservationWithoutFabrication()throws Exception{
        var calls=new AtomicInteger();var response=filter(request("POST",IvrBoundaryFilter.ROUTE,json),(r,b)->{assertThat(new String(b,StandardCharsets.UTF_8)).isEqualTo(json);return new IvrInboundProviders.Available<>(facts(true));},(r,s)->{calls.incrementAndGet();((jakarta.servlet.http.HttpServletResponse)s).setStatus(200);});
        assertThat(response.getStatus()).isEqualTo(200);assertThat(calls.get()).isEqualTo(1);
        var unavailable=filter(request("POST",IvrBoundaryFilter.ROUTE,json),(r,b)->new IvrInboundProviders.Unavailable<>(),(r,s)->{throw new AssertionError();});assertThat(unavailable.getStatus()).isEqualTo(503);
    }
    @Test void redactsResponsesErrorsAndConfiguredErrorDispatch()throws Exception{
        var response=filter(request("POST",IvrBoundaryFilter.ROUTE,json),(r,b)->new IvrInboundProviders.Available<>(facts(true)),(r,s)->{throw new IllegalStateException("secret-phone-12345678");});
        assertThat(response.getContentAsString()).doesNotContain("secret","12345678","signature");
        assertThat(response.getHeader("Cache-Control")).isEqualTo("no-store");assertThat(response.getHeader("Pragma")).isEqualTo("no-cache");assertThat(response.getHeader("X-Content-Type-Options")).isEqualTo("nosniff");
        for(String path:List.of("/error","/custom-error")) {var error=request("POST",path,"");error.setDispatcherType(DispatcherType.ERROR);error.setAttribute(RequestDispatcher.ERROR_REQUEST_URI,IvrBoundaryFilter.ROUTE);assertThat(filter(error,null,(r,s)->{throw new AssertionError();}).getStatus()).isEqualTo(500);}
    }
}
