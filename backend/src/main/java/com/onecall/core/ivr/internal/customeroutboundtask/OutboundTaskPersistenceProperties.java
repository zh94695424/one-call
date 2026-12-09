package com.onecall.core.ivr.internal.customeroutboundtask;

@org.springframework.boot.context.properties.ConfigurationProperties("onecall.outbound-task.datasource")
public record OutboundTaskPersistenceProperties(String url, String username, String password) {
    public void validate() {
        if (url == null || !url.startsWith("jdbc:postgresql:") || username == null || username.isBlank() || password == null || password.isBlank())
            throw new IllegalStateException("Outbound task runtime credentials required");
    }
    @Override public String toString() { return "OutboundTaskPersistenceProperties[redacted]"; }
}
