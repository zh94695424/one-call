package com.onecall.core.entitlement_metering.internal.ivrreservation;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class IvrBalanceSelection {
    public record Balance(UUID id, UUID subjectId, long granted, long grantUnits, long reserved, long consumed,
            String status, String entitlementType, Instant validFrom, Instant expiresAt, long revision) {
        public long available() { return Math.subtractExact(Math.subtractExact(granted, reserved), consumed); }
        public boolean eligible(UUID subject, Instant time) {
            return subject.equals(subjectId) && "AVAILABLE".equals(status) && "RECORDING_SECONDS".equals(entitlementType)
                    && granted == grantUnits && granted > 0 && reserved >= 0 && consumed >= 0 && available() > 0
                    && !time.isBefore(validFrom) && time.isBefore(expiresAt);
        }
    }
    private IvrBalanceSelection() { }
    public static Preview select(UUID subject, ApprovedInput input, List<Balance> balances, Instant time) {
        if (!approved(input)) return new Preview(Denial.DATA_INTEGRITY, null, 0, time);
        if (balances.stream().anyMatch(balance -> !subject.equals(balance.subjectId()) || balance.granted() != balance.grantUnits()
                || balance.granted() <= 0 || balance.reserved() < 0 || balance.consumed() < 0
                || balance.reserved() > balance.granted() || balance.consumed() > balance.granted()-balance.reserved()))
            return new Preview(Denial.DATA_INTEGRITY, null, 0, time);
        var eligible = balances.stream().filter(balance -> balance.eligible(subject, time)).toList();
        if (eligible.isEmpty()) return new Preview(Denial.NO_AVAILABLE_ENTITLEMENT, null, 0, time);
        if (eligible.size() != 1 || input.selectedBalanceId() != null && !input.selectedBalanceId().equals(eligible.getFirst().id())
                || eligible.getFirst().available() > Integer.MAX_VALUE) return new Preview(Denial.DATA_INTEGRITY, null, 0, time);
        var selected = eligible.getFirst();
        return new Preview(Denial.NONE, selected.id(), Math.toIntExact(selected.available()), time);
    }
    public static boolean approved(ApprovedInput input) {
        return input != null && "SOLE_ELIGIBLE".equals(input.policyCode()) && input.policyVersion() != null && !input.policyVersion().isBlank()
                && (input.requestedUnits() != null || input.perCallCapUnits() != null)
                && (input.requestedUnits() == null || input.requestedUnits() > 0)
                && (input.perCallCapUnits() == null || input.perCallCapUnits() > 0)
                && input.authorizationWindow() != null && !input.authorizationWindow().isNegative() && !input.authorizationWindow().isZero();
    }
    public static int units(ApprovedInput input, int available) {
        long units = available;
        if (input.requestedUnits() != null) units = Math.min(units, input.requestedUnits());
        if (input.perCallCapUnits() != null) units = Math.min(units, input.perCallCapUnits());
        return Math.toIntExact(units);
    }
}
