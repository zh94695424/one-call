package com.onecall.core.operations_audit.internal.operationsread;

import com.onecall.core.operations_iam.subjectread.OperationsReadContext;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext.Role;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.Anchor;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.AuditFacts;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.AuditReader;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.ContractRejectionException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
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

@Component("operationsAuditReader")
@Profile("persistence")
@ConditionalOnProperty(prefix = "onecall.operations-subject-read", name = "enabled", havingValue = "true")
@Lazy
public final class JooqOperationsAuditReader implements AuditReader {
    private static final String FACTS = "id, occurred_at, actor_type, actor_id, action_code, object_type, object_id, "
            + "reason_code, before_snapshot::text AS before_snapshot, after_snapshot::text AS after_snapshot, trace_id";
    private final DSLContext dsl;
    private final OperationsReadContext context;

    public JooqOperationsAuditReader(@Qualifier("operationsSubjectReadDsl") DSLContext dsl,
            @Qualifier("operationsSubjectReadContext") OperationsReadContext context) {
        this.dsl = dsl; this.context = context;
    }
    @Override public List<AuditFacts> fetchFacts(Optional<Anchor> anchor, int fetchLimit) {
        if (anchor == null || fetchLimit < 2 || fetchLimit > 101
                || anchor.isPresent() && (anchor.get().occurredAt() == null || anchor.get().auditId() == null))
            throw new ContractRejectionException("Invalid audit query");
        var parameters = new ArrayList<Object>();
        if (anchor.isPresent()) {
            parameters.add(OffsetDateTime.ofInstant(anchor.get().occurredAt(), ZoneOffset.UTC));
            parameters.add(anchor.get().auditId());
        }
        parameters.add(fetchLimit);
        String where = anchor.isPresent() ? " WHERE (occurred_at, id) < (CAST(? AS timestamptz), CAST(? AS uuid))" : "";
        return context.scoped(Role.AUDIT, () -> dsl.fetch("SELECT " + FACTS
                + " FROM audit.audit_fact" + where
                + " ORDER BY occurred_at DESC, id DESC LIMIT ?", parameters.toArray()).map(JooqOperationsAuditReader::facts));
    }
    private static AuditFacts facts(Record row) {
        return new AuditFacts(row.get("id", UUID.class), instant(row, "occurred_at"),
                row.get("actor_type", String.class), row.get("actor_id", UUID.class),
                row.get("action_code", String.class), row.get("object_type", String.class),
                row.get("object_id", UUID.class), row.get("reason_code", String.class),
                row.get("before_snapshot", String.class), row.get("after_snapshot", String.class),
                row.get("trace_id", String.class));
    }
    private static Instant instant(Record row, String column) {
        var value = row.get(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }
}
