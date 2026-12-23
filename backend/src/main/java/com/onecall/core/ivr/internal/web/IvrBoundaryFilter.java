package com.onecall.core.ivr.internal.web;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundProviders;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.Code;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemantics;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.Invocation;
import com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmProviders;
import com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmSemantics;
import com.onecall.core.ivr.internal.activationconfirm.IvrActivationConfirmService;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;

public final class IvrBoundaryFilter implements Filter {
    public static final String ROUTE = "/api/v1/ivr/inbound/resolve";
    private final ObjectProvider<IvrInboundProviders.TrustedIngressVerifier> verifiers;
    private final ObjectProvider<IvrActivationConfirmProviders.TrustedConfirmationVerifier> confirmationVerifiers;
    private final IvrProblemWriter problems;
    private final String errorPath;
    private final IvrInboundResolveJsonBinder binder = new IvrInboundResolveJsonBinder();
    public IvrBoundaryFilter(ObjectProvider<IvrInboundProviders.TrustedIngressVerifier> verifiers,
            ObjectProvider<IvrActivationConfirmProviders.TrustedConfirmationVerifier> confirmationVerifiers, IvrProblemWriter problems, String errorPath) {
        this.verifiers = verifiers; this.confirmationVerifiers = confirmationVerifiers; this.problems = problems; this.errorPath = errorPath;
    }
    private static final class VerifiedRequest extends HttpServletRequestWrapper {
        private final Invocation invocation;
        VerifiedRequest(HttpServletRequest request, Invocation invocation) { super(request); this.invocation = invocation; }
    }
    static Invocation invocation(HttpServletRequest request) {
        if (request instanceof VerifiedRequest verified) return verified.invocation;
        throw new IvrInboundResolveException(Code.UNAUTHENTICATED);
    }
    private static final class VerifiedConfirmationRequest extends HttpServletRequestWrapper {
        private final IvrActivationConfirmService.Invocation invocation;
        VerifiedConfirmationRequest(HttpServletRequest request, IvrActivationConfirmService.Invocation invocation) { super(request); this.invocation = invocation; }
    }
    static IvrActivationConfirmService.Invocation confirmationInvocation(HttpServletRequest request) {
        if (request instanceof VerifiedConfirmationRequest verified) return verified.invocation;
        throw new IvrInboundResolveException(Code.UNAUTHENTICATED);
    }
    public static boolean admitted(HttpServletRequest request) {
        return "POST".equals(request.getMethod()) && ROUTE.equals(request.getServletPath())
                && (request.getContextPath() + ROUTE).equals(request.getRequestURI()) && request.getQueryString() == null;
    }
    @Override public void doFilter(ServletRequest incoming, ServletResponse outgoing, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) incoming; HttpServletResponse response = (HttpServletResponse) outgoing;
        if (request.getDispatcherType() == DispatcherType.ERROR) {
            Object origin = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
            boolean confirmationOrigin = origin instanceof String original && original.startsWith(request.getContextPath() + IvrActivationConfirmSemantics.PREFIX)
                    && original.endsWith(IvrActivationConfirmSemantics.SUFFIX);
            if (((request.getContextPath() + ROUTE).equals(origin) || confirmationOrigin) && ("/error".equals(request.getServletPath()) || errorPath.equals(request.getServletPath()))) {
                problems.write(response, Code.INTERNAL, UUID.randomUUID()); return;
            }
            chain.doFilter(incoming, outgoing); return;
        }
        String uri = request.getRequestURI();
        if (uri == null || !(uri.startsWith(request.getContextPath() + "/api/v1/ivr") || ROUTE.equals(request.getServletPath()))) { chain.doFilter(incoming, outgoing); return; }
        UUID trace = UUID.randomUUID(); problems.headers(response);
        String confirmationCallId = request.getDispatcherType() == DispatcherType.REQUEST && "POST".equals(request.getMethod()) && request.getQueryString() == null
                ? IvrActivationConfirmSemantics.route(request.getContextPath(), uri, request.getServletPath()) : null;
        if (!admitted(request) && confirmationCallId == null) { problems.notFound(response, trace); return; }
        byte[] body = null;
        try {
            if (confirmationCallId == null ? verifiers.stream().count() != 1 : confirmationVerifiers.stream().count() != 1) throw IvrInboundResolveException.unavailable();
            body = request.getInputStream().readNBytes(8193);
            if (confirmationCallId != null) {
                IvrInboundProviders.Result<IvrActivationConfirmProviders.VerifiedConfirmation> confirmationResult;
                try { confirmationResult = confirmationVerifiers.getObject().verify(request, body.length > 8192 ? null : body); }
                catch (RuntimeException failure) { throw IvrInboundResolveException.unavailable(); }
                if (confirmationResult instanceof IvrInboundProviders.Denied<?> denied) {
                    if (!java.util.Set.of(Code.UNAUTHENTICATED, Code.FORBIDDEN, Code.RATE_LIMITED).contains(denied.code())) throw IvrInboundResolveException.unavailable();
                    throw new IvrInboundResolveException(denied.code());
                }
                var confirmation = IvrInboundProviders.required(confirmationResult);
                header(request, "X-ONECALL-SIGNATURE", null); header(request, "X-ONECALL-TIMESTAMP", 64); header(request, "X-ONECALL-NONCE", 128);
                var invocation = new IvrActivationConfirmService.Invocation(confirmationCallId, new IvrActivationConfirmJsonBinder().bind(body), confirmation, trace);
                IvrActivationConfirmSemantics.validate(invocation);
                chain.doFilter(new VerifiedConfirmationRequest(request, invocation), response);
                return;
            }
            // Null explicitly means that a complete bounded envelope could not be obtained.
            // An oversized prefix is never represented to a verifier as the full request.
            IvrInboundProviders.Result<IvrInboundProviders.VerifiedFacts> result;
            try { result = verifiers.getObject().verify(request, body.length > 8192 ? null : body); }
            catch (RuntimeException failure) { throw IvrInboundResolveException.unavailable(); }
            if (result instanceof IvrInboundProviders.Denied<?> denied) {
                if (!java.util.Set.of(Code.UNAUTHENTICATED, Code.FORBIDDEN, Code.RATE_LIMITED).contains(denied.code())) throw IvrInboundResolveException.unavailable();
                throw new IvrInboundResolveException(denied.code());
            }
            var facts = IvrInboundProviders.required(result);
            header(request, "X-ONECALL-SIGNATURE", null); header(request, "X-ONECALL-TIMESTAMP", 64); header(request, "X-ONECALL-NONCE", 128);
            var invocation = new Invocation(binder.bind(body), facts, trace);
            IvrInboundResolveSemantics.validate(invocation);
            chain.doFilter(new VerifiedRequest(request, invocation), response);
        } catch (IvrInboundResolveException known) { problems.write(response, known.code(), trace); }
        catch (IOException unavailable) { problems.write(response, Code.SERVICE_UNAVAILABLE, trace); }
        catch (Exception failure) {
            Code code = Code.INTERNAL;
            if (confirmationCallId != null) {
                for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                    if (cause instanceof IvrInboundResolveException known) { code = known.code(); break; }
                }
            }
            problems.write(response, code, trace);
        }
        finally { if (body != null) Arrays.fill(body, (byte) 0); }
    }
    private static void header(HttpServletRequest request, String name, Integer maximum) {
        var values = Collections.list(request.getHeaders(name));
        if (values.size() != 1) throw new IvrInboundResolveException(Code.IVR_ARGUMENT_INVALID);
        IvrInboundResolveSemantics.text(values.getFirst(), maximum == null ? Integer.MAX_VALUE : maximum);
    }
}
