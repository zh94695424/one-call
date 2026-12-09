package com.onecall.core.ivr.internal.customeroutboundtask;

public interface OutboundTaskPhoneCipher {
    enum Purpose { PHONE_NUMBER }
    enum DataClass { D06 }
    record SealedPhone(String envelope) {
        @Override public String toString() { return "SealedPhone[redacted]"; }
    }
    OutboundTaskProviderResult<SealedPhone> seal(byte[] normalizedUtf8, Purpose purpose, DataClass dataClass);
    OutboundTaskProviderResult<byte[]> open(SealedPhone phone, Purpose purpose, DataClass dataClass);
}
