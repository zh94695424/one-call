package com.onecall.core.entitlement_metering.internal.operationsread;

import com.onecall.core.operations_iam.subjectread.OperationsReadContext;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext.Role;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.Anchor;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.ContractRejectionException;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.PolicyFacts;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.PolicyReader;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component("operationsTrialPolicyReader")
@Profile("persistence")
@ConditionalOnProperty(prefix = "onecall.operations-subject-read", name = "enabled", havingValue = "true")
@Lazy
public final class JooqOperationsTrialPolicyReader implements PolicyReader {
    private static final String SUMMARY = "id, campaign_key, version_no, granted_seconds, valid_days, enabled, published_at, revision";
    private final DSLContext dsl;
    private final OperationsReadContext context;

    public JooqOperationsTrialPolicyReader(@Qualifier("operationsSubjectReadDsl") DSLContext dsl,
            @Qualifier("operationsSubjectReadContext") OperationsReadContext context) {
        this.dsl = dsl; this.context = context;
    }
    @Override public List<PolicyFacts> fetchPolicies(Optional<Anchor> anchor, int fetchLimit) {
        if (anchor == null || fetchLimit < 2 || fetchLimit > 101
                || anchor.isPresent() && (anchor.get().versionNo() < 1 || anchor.get().policyVersionId() == null))
            throw new ContractRejectionException("Invalid trial policy query");
        var parameters = new ArrayList<Object>();
        if (anchor.isPresent()) {
            parameters.add(anchor.get().versionNo());
            parameters.add(anchor.get().policyVersionId());
        }
        parameters.add(fetchLimit);
        String where = anchor.isPresent() ? " WHERE (version_no, id) < (CAST(? AS integer), CAST(? AS uuid))" : "";
        return context.scoped(Role.TRIAL, () -> dsl.fetch("SELECT " + SUMMARY
                + " FROM entitlement_metering.trial_policy_version" + where
                + " ORDER BY version_no DESC, id DESC LIMIT ?", parameters.toArray()).map(JooqOperationsTrialPolicyReader::facts));
    }
    private static PolicyFacts facts(Record row) {
        return new PolicyFacts(row.get("id", UUID.class), row.get("campaign_key", String.class),
                row.get("version_no", Integer.class), row.get("granted_seconds", Integer.class),
                row.get("valid_days", Integer.class), row.get("enabled", Boolean.class),
                instant(row, "published_at"), row.get("revision", Integer.class));
    }
    private static Instant instant(Record row, String column) {
        var value = row.get(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }
}
