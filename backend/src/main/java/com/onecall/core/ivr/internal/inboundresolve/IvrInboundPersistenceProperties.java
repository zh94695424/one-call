package com.onecall.core.ivr.internal.inboundresolve;

@org.springframework.boot.context.properties.ConfigurationProperties("onecall.ivr-inbound.datasource")
public record IvrInboundPersistenceProperties(String url, String username, String password) {
    public void validate() {
        if (url == null || !url.startsWith("jdbc:postgresql:") || username == null || username.isBlank()
                || password == null || password.isBlank()) throw IvrInboundResolveException.unavailable();
    }
    @Override public String toString() { return "IvrInboundPersistenceProperties[redacted]"; }
}
