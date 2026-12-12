package com.onecall.core.ivr.internal.customeroutboundtask;

@org.springframework.boot.context.properties.ConfigurationProperties("onecall.outbound-task")
public record OutboundTaskDisplaySettings(String accessNumberMasked) {
    public String validated() { return validateMask(accessNumberMasked); }
    public static String validateMask(String value) {
        if (value == null || value.length() > 64 || !value.matches("[0-9+*() -]+")
                || !value.contains("*") || java.util.regex.Pattern.compile("[0-9]{6}").matcher(value).find())
            throw new com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException(
                    com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException.Code.SERVICE_UNAVAILABLE);
        return value;
    }
}
