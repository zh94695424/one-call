package com.onecall.core.ivr.internal.customeroutboundtask;

public sealed interface OutboundTaskProviderResult<T> {
    record Available<T>(T value) implements OutboundTaskProviderResult<T> {
        @Override public String toString() { return "Available[redacted]"; }
    }
    record Unavailable<T>() implements OutboundTaskProviderResult<T> { }
}
