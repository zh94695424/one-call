package com.onecall.core.ivr.internal.web;

import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveException.Code;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import tools.jackson.databind.json.JsonMapper;

public final class IvrProblemWriter {
    private final JsonMapper mapper = JsonMapper.builder().build();
    public void headers(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store"); response.setHeader("Pragma", "no-cache"); response.setHeader("X-Content-Type-Options", "nosniff");
    }
    public void write(HttpServletResponse response, Code code, UUID trace) throws IOException {
        write(response, code.status(), code.name(), trace);
    }
    public void notFound(HttpServletResponse response, UUID trace) throws IOException { write(response, 404, "NOT_FOUND", trace); }
    private void write(HttpServletResponse response, int status, String code, UUID trace) throws IOException {
        if (response.isCommitted()) return;
        response.reset(); headers(response); response.setStatus(status); response.setContentType("application/problem+json");
        String title = switch (status) { case 400 -> "Invalid IVR argument"; case 401 -> "Authentication required"; case 403 -> "Access denied";
            case 404 -> "Not found"; case 409 -> "EVENT_ID_CONFLICT".equals(code) ? "Event identity conflict" : "Session identity mismatch"; case 422 -> "Request validation failed";
            case 429 -> "Too many requests"; case 503 -> "Service unavailable"; default -> "Internal error"; };
        byte[] body = mapper.writeValueAsBytes(Map.of("type", "about:blank", "title", title, "status", status, "code", code, "traceId", trace.toString()));
        response.setContentLength(body.length); response.getOutputStream().write(body);
    }
}
