package com.onecall.core.customer_iam.internal.web;

import com.onecall.core.customer_iam.internal.application.CustomerContextException;
import com.onecall.core.customer_iam.internal.security.CustomerBearerAuthenticator;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.UUID;

public final class CustomerBoundaryFilter implements Filter {
    static final String TRACE_ATTRIBUTE = CustomerBoundaryFilter.class.getName() + ".traceId";
    private final CustomerBearerAuthenticator authenticator;
    private final CustomerProblemWriter problems;

    public CustomerBoundaryFilter(CustomerBearerAuthenticator authenticator, CustomerProblemWriter problems) {
        this.authenticator = authenticator;
        this.problems = problems;
    }

    static UUID trace(HttpServletRequest request) {
        Object value = request.getAttribute(TRACE_ATTRIBUTE);
        return value instanceof UUID traceId ? traceId : UUID.randomUUID();
    }

    static String idempotencyKey(HttpServletRequest request) {
        return (String) request.getAttribute(CustomerBoundaryFilter.class.getName() + ".idempotencyKey");
    }

    @Override
    public void doFilter(ServletRequest incoming, ServletResponse outgoing, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) incoming;
        HttpServletResponse response = (HttpServletResponse) outgoing;
        if ("POST".equals(request.getMethod()) && "/api/v1/ivr/inbound/resolve".equals(request.getServletPath())
                && (request.getContextPath() + "/api/v1/ivr/inbound/resolve").equals(request.getRequestURI())
                && request.getQueryString() == null) {
            chain.doFilter(incoming, outgoing);
            return;
        }
        if (request.getDispatcherType() == jakarta.servlet.DispatcherType.REQUEST
                && "POST".equals(request.getMethod()) && request.getQueryString() == null) {
            String contextPath = request.getContextPath();
            String requestUri = request.getRequestURI();
            String prefix = "/api/v1/ivr/calls/";
            String suffix = requestUri != null && requestUri.endsWith("/outbound-authorizations")
                    ? "/outbound-authorizations" : requestUri != null && requestUri.endsWith("/events") ? "/events" : "/activation-confirmations";
            String segmentPattern = "(?:[A-Za-z0-9._~-]|%[0-9A-F]{2})+";
            if (contextPath != null && contextPath.matches("(?:/" + segmentPattern + ")*")
                    && requestUri != null && requestUri.startsWith(contextPath + prefix)
                    && requestUri.endsWith(suffix)
                    && requestUri.length() > contextPath.length() + prefix.length() + suffix.length()) {
                String rawCallId = requestUri.substring(contextPath.length() + prefix.length(),
                        requestUri.length() - suffix.length());
                if (rawCallId.matches(segmentPattern)) {
                    boolean canonicalRoute = false;
                    try {
                        boolean canonical = true;
                        String callId = null;
                        for (String rawSegment : (contextPath + "/" + rawCallId).substring(1).split("/", -1)) {
                            var bytes = new ByteArrayOutputStream();
                            for (int offset = 0; offset < rawSegment.length(); offset++) {
                                if (rawSegment.charAt(offset) == '%') {
                                    bytes.write(Integer.parseInt(rawSegment.substring(offset + 1, offset + 3), 16));
                                    offset += 2;
                                } else {
                                    bytes.write(rawSegment.charAt(offset));
                                }
                            }
                            String decoded = StandardCharsets.UTF_8.newDecoder()
                                    .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                                    .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
                                    .decode(java.nio.ByteBuffer.wrap(bytes.toByteArray())).toString();
                            String encoded = java.net.URLEncoder.encode(decoded, StandardCharsets.UTF_8)
                                    .replace("+", "%20").replace("*", "%2A").replace("%7E", "~");
                            if (!encoded.equals(rawSegment) || decoded.isBlank() || decoded.indexOf('\0') >= 0
                                    || decoded.indexOf('/') >= 0 || decoded.indexOf('\\') >= 0
                                    || decoded.indexOf(';') >= 0 || decoded.equals(".") || decoded.equals("..")) {
                                canonical = false;
                                break;
                            }
                            callId = decoded;
                        }
                        canonicalRoute = canonical && callId != null && callId.codePointCount(0, callId.length()) <= 128
                                && (prefix + callId + suffix).equals(request.getServletPath());
                    } catch (java.nio.charset.CharacterCodingException | IllegalArgumentException invalidRoute) {
                    }
                    if (canonicalRoute) {
                        chain.doFilter(incoming, outgoing);
                        return;
                    }
                }
            }
        }
        String operationsPath = request.getServletPath();
        if (operationsPath != null && ("POST".equals(request.getMethod())
                && ("/api/v1/operations/trial-policies".equals(operationsPath)
                || operationsPath.matches("/api/v1/operations/trial-policies/[^/;%]+/(publications|disables)"))
                || "PUT".equals(request.getMethod()) && operationsPath.matches("/api/v1/operations/trial-policies/[^/;%]+/draft"))
                && (request.getContextPath() + operationsPath).equals(request.getRequestURI())) {
            chain.doFilter(incoming, outgoing);
            return;
        }
        if (operationsPath != null && ("POST".equals(request.getMethod()) && "/api/v1/operations/catalog/versions".equals(operationsPath)
                || "PUT".equals(request.getMethod()) && operationsPath.matches("/api/v1/operations/catalog/versions/[^/;%]+/draft"))
                && (request.getContextPath() + operationsPath).equals(request.getRequestURI())) {
            chain.doFilter(request, response);
            return;
        }
        if ("POST".equals(request.getMethod()) && operationsPath != null
                && operationsPath.matches("/api/v1/operations/catalog/versions/[^/;%]+/(publications|offsales)")
                && (request.getContextPath() + operationsPath).equals(request.getRequestURI())) {
            chain.doFilter(request, response);
            return;
        }
        if ("POST".equals(request.getMethod()) && operationsPath != null
                && operationsPath.matches("/api/v1/operations/subjects/[^/;%]+/(suspensions|resumptions)")
                && (request.getContextPath() + operationsPath).equals(request.getRequestURI())) {
            chain.doFilter(request, response);
            return;
        }
        if ("GET".equals(request.getMethod()) && operationsPath != null
                && ("/api/v1/operations/subjects".equals(operationsPath) || "/api/v1/operations/activations".equals(operationsPath)
                || "/api/v1/operations/ivr-sessions".equals(operationsPath)
                || "/api/v1/operations/catalog/products".equals(operationsPath)
                || operationsPath.matches("/api/v1/operations/catalog/products/[^/;%]+")
                || operationsPath.matches("/api/v1/operations/ivr-sessions/[^/;%]+")
                || operationsPath.matches("/api/v1/operations/subjects/[^/;%]+")
                || "/api/v1/operations/orders".equals(operationsPath)
                || operationsPath.matches("/api/v1/operations/orders/[^/;%]+")
                || "/api/v1/operations/trial-policies".equals(operationsPath)
                || "/api/v1/operations/audit".equals(operationsPath))
                && (request.getContextPath() + operationsPath).equals(request.getRequestURI())) {
            chain.doFilter(request, response);
            return;
        }
        UUID traceId = UUID.randomUUID();
        request.setAttribute(TRACE_ATTRIBUTE, traceId);
        problems.headers(response);
        String servletPath = request.getServletPath();
        boolean outboundCreate = "POST".equals(request.getMethod()) && "/api/v1/customer/outbound-call-tasks".equals(servletPath);
        boolean outboundGet = "GET".equals(request.getMethod()) && servletPath != null
                && servletPath.matches("/api/v1/customer/outbound-call-tasks/[A-Za-z0-9._~-]{1,64}")
                && !servletPath.endsWith("/.") && !servletPath.endsWith("/..");
        boolean outboundCancel = "POST".equals(request.getMethod()) && servletPath != null
                && servletPath.matches("/api/v1/customer/outbound-call-tasks/[A-Za-z0-9._~-]{1,64}/cancellations")
                && !servletPath.endsWith("/./cancellations") && !servletPath.endsWith("/../cancellations");
        boolean outbound = outboundCreate || outboundGet || outboundCancel;
        boolean admittedPath = "/api/v1/customer/me".equals(servletPath)
                || "/api/v1/customer/evidence".equals(servletPath)
                || servletPath != null && servletPath.matches("/api/v1/customer/evidence/[^/;%]+")
                || servletPath != null && servletPath.matches("/api/v1/customer/subjects/[^/;%]+")
                || "/api/v1/customer/shares".equals(servletPath)
                || "/api/v1/customer/business-numbers".equals(servletPath)
                || "/api/v1/customer/catalog/offers".equals(servletPath)
                || "/api/v1/customer/orders".equals(servletPath)
                || servletPath != null && servletPath.matches("/api/v1/customer/orders/[^/;%]+");
        boolean order = "POST".equals(request.getMethod()) && "/api/v1/customer/orders".equals(servletPath);
        boolean create = "POST".equals(request.getMethod()) && "/api/v1/customer/shares".equals(servletPath);
        boolean activation = "POST".equals(request.getMethod()) && servletPath != null
                && servletPath.matches("/api/v1/customer/subjects/[^/;%]+/activations");
        boolean claim = "POST".equals(request.getMethod()) && "/api/v1/customer/subject-claims".equals(servletPath);
        boolean revoke = "POST".equals(request.getMethod())
                && servletPath.matches("/api/v1/customer/shares/[^/;%]+/revocations");
        boolean rotate = "POST".equals(request.getMethod())
                && servletPath.matches("/api/v1/customer/shares/[^/;%]+/code-rotations");
        boolean publicRead = "GET".equals(request.getMethod())
                && servletPath.matches("/api/v1/public/shares/[^/;%]+");
        boolean publicAdmission = "POST".equals(request.getMethod())
                && servletPath.matches("/api/v1/public/shares/[^/;%]+/admissions");
        boolean publicMediaAuthorization = "POST".equals(request.getMethod())
                && servletPath.matches("/api/v1/public/shares/[^/;%]+/admissions/[^/;%]+/media-authorizations");
        if (!("GET".equals(request.getMethod()) && admittedPath || outbound || order || create || claim || activation || revoke || rotate || publicRead || publicAdmission || publicMediaAuthorization)
                || !(request.getContextPath() + servletPath).equals(request.getRequestURI())) {
            problems.notFound(response, traceId);
            return;
        }
        try {
            var authorization = request.getHeaders("Authorization");
            var principal = (publicRead || publicAdmission || publicMediaAuthorization) && (authorization == null || !authorization.hasMoreElements()) ? null
                    : new CustomerRequestPrincipal(authenticator.authenticate(authorization));
            if (activation || order || outbound) {
                var caller = principal.caller();
                if (caller == null || caller.accountId() == null || caller.channel() == null || caller.selectedWorkspace() == null
                        || caller.selectedWorkspace().workspaceType() == null
                        || (caller.selectedWorkspace().workspaceType() == com.onecall.core.customer_iam.internal.application.CustomerContext.WorkspaceType.PERSONAL)
                        != (caller.selectedWorkspace().organizationId() == null))
                    throw new CustomerContextException(CustomerContextException.Code.SERVICE_UNAVAILABLE);
            }
            if (claim || revoke || rotate || order || outboundCreate || outboundCancel) {
                var keys = java.util.Collections.list(request.getHeaders("Idempotency-Key"));
                if (keys.size() != 1) throw new CustomerContextException(CustomerContextException.Code.VALIDATION_FAILED);
                String key = keys.getFirst();
                if (key.isBlank() || key.codePointCount(0, key.length()) > (outboundCreate || outboundCancel ? 512 : order ? 475 : 128) || key.indexOf('\0') >= 0
                        || !StandardCharsets.UTF_8.newEncoder().canEncode(key))
                    throw new CustomerContextException(CustomerContextException.Code.VALIDATION_FAILED);
                request.setAttribute(CustomerBoundaryFilter.class.getName() + ".idempotencyKey", key);
            }
            if (outboundCreate || outboundCancel || order || activation || claim || create || revoke || rotate || publicAdmission || publicMediaAuthorization) {
                try {
                    var types = java.util.Collections.list(request.getHeaders("Content-Type"));
                    if (types.size() != 1) throw new IllegalArgumentException();
                    var type = org.springframework.http.MediaType.parseMediaType(types.getFirst());
                    if (!"application".equalsIgnoreCase(type.getType()) || !"json".equalsIgnoreCase(type.getSubtype()))
                        throw new IllegalArgumentException();
                } catch (IllegalArgumentException invalid) {
                    throw new CustomerContextException(CustomerContextException.Code.VALIDATION_FAILED);
                }
            }
            var accepted = org.springframework.http.MediaType.parseMediaTypes(java.util.Collections.list(request.getHeaders("Accept")));
            var compatible = accepted.stream().filter(media -> media.isCompatibleWith(org.springframework.http.MediaType.APPLICATION_JSON))
                    .sorted((left, right) -> {
                        int leftSpecificity = (left.isWildcardType() ? 0 : 1) + (left.isWildcardSubtype() ? 0 : 1);
                        int rightSpecificity = (right.isWildcardType() ? 0 : 1) + (right.isWildcardSubtype() ? 0 : 1);
                        int specificity = Integer.compare(rightSpecificity, leftSpecificity);
                        return specificity != 0 ? specificity : Double.compare(right.getQualityValue(), left.getQualityValue());
                    }).findFirst();
            if (!accepted.isEmpty() && (compatible.isEmpty() || compatible.get().getQualityValue() == 0)) {
                throw new CustomerContextException(CustomerContextException.Code.INTERNAL);
            }
            if (outbound && request.getQueryString() != null && !request.getQueryString().isEmpty())
                throw new CustomerContextException(CustomerContextException.Code.VALIDATION_FAILED);
            HttpServletRequestWrapper trusted = new HttpServletRequestWrapper(request) {
                @Override
                public Principal getUserPrincipal() { return principal; }
                @Override
                public String getRemoteUser() { return principal == null ? null : principal.getName(); }
            };
            BufferedResponse buffered = new BufferedResponse(response);
            chain.doFilter(trusted, buffered);
            if (buffered.errorStatus == 0) {
                buffered.finish();
            }
        } catch (CustomerContextException known) {
            problems.write(response, known.code(), traceId);
        } catch (Exception failure) {
            problems.write(response, CustomerContextException.Code.INTERNAL, traceId);
        }
    }

    private static final class BufferedResponse extends HttpServletResponseWrapper {
        private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        private PrintWriter writer;
        private int errorStatus;
        private final ServletOutputStream stream = new ServletOutputStream() {
            @Override
            public void write(int value) { bytes.write(value); }
            @Override
            public boolean isReady() { return true; }
            @Override
            public void setWriteListener(WriteListener listener) { throw new IllegalStateException("Synchronous response"); }
        };

        private BufferedResponse(HttpServletResponse response) { super(response); }

        @Override
        public ServletOutputStream getOutputStream() { return stream; }
        @Override
        public PrintWriter getWriter() {
            if (writer == null) { writer = new PrintWriter(new OutputStreamWriter(bytes, StandardCharsets.UTF_8)); }
            return writer;
        }
        @Override
        public void flushBuffer() { if (writer != null) { writer.flush(); } }
        @Override
        public void resetBuffer() { bytes.reset(); }
        @Override
        public void reset() { super.reset(); bytes.reset(); errorStatus = 0; }
        @Override
        public void sendError(int status) throws IOException {
            errorStatus = status;
            bytes.reset();
            super.sendError(status);
        }
        @Override
        public void sendError(int status, String message) throws IOException { sendError(status); }

        private void finish() throws IOException {
            flushBuffer();
            bytes.writeTo(super.getOutputStream());
        }
    }
}
