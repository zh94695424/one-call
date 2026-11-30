package com.onecall.core.operations_audit.internal.operationsread;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.*;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext.Role;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Supplier;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.tools.jdbc.*;
import org.junit.jupiter.api.Test;

class JooqOperationsAuditReaderTests {
    private static final Instant TIME = Instant.parse("2026-11-30T00:00:00.123456Z");
    @Test void allPredicatesAreBoundAndOwnerScopeIsRestoredByContext() {
        var captured = new ArrayList<MockExecuteContext>();
        var dsl = DSL.using(new MockConnection(context -> {
            captured.add(context);
            return new MockResult[] { new MockResult(0, DSL.using(SQLDialect.POSTGRES).newResult(DSL.field("id", UUID.class))) };
        }), SQLDialect.POSTGRES);
        var scope = mock(OperationsReadContext.class);
        when(scope.scoped(eq(Role.AUDIT), any())).thenAnswer(call -> ((Supplier<?>) call.getArgument(1)).get());
        var reader = new JooqOperationsAuditReader(dsl, scope);
        for (boolean seek : List.of(false, true))
            reader.fetchFacts(seek ? Optional.of(new Anchor(TIME, new UUID(2, 1))) : Optional.empty(), 21);
        assertThat(captured).hasSize(2);
        for (var query : captured) {
            assertThat(query.sql()).startsWith("SELECT id, occurred_at, actor_type, actor_id, action_code, object_type, object_id, reason_code,")
                    .contains("before_snapshot::text AS before_snapshot", "after_snapshot::text AS after_snapshot", "trace_id")
                    .contains("FROM audit.audit_fact")
                    .contains("ORDER BY occurred_at DESC, id DESC LIMIT ?")
                    .doesNotContain("request_id", "COUNT", "OFFSET", "FOR UPDATE", "FOR SHARE", "SELECT *",
                            "INSERT ", "UPDATE ", "DELETE ", "JOIN", "outbox_event", "employee_account");
            assertThat(query.bindings()[query.bindings().length - 1]).isEqualTo(21);
        }
        assertThat(captured.get(0).sql()).doesNotContain("WHERE");
        assertThat(captured.get(1).sql()).contains("WHERE (occurred_at, id) < (CAST(? AS timestamptz), CAST(? AS uuid))");
        assertThat(OffsetDateTime.parse(captured.get(1).bindings()[0].toString().replace(' ', 'T')))
                .isEqualTo(OffsetDateTime.ofInstant(TIME, ZoneOffset.UTC));
        assertThat(captured.get(1).bindings()[1]).isEqualTo(new UUID(2, 1));
        verify(scope, times(2)).scoped(eq(Role.AUDIT), any());
    }
    @Test void invalidPortInputsNeverEnterOwnerScope() {
        var scope = mock(OperationsReadContext.class);
        var reader = new JooqOperationsAuditReader(mock(org.jooq.DSLContext.class), scope);
        for (int limit : List.of(0, 1, 102)) assertThatThrownBy(() -> reader.fetchFacts(Optional.empty(), limit))
                .isExactlyInstanceOf(ContractRejectionException.class);
        assertThatThrownBy(() -> reader.fetchFacts(null, 21)).isExactlyInstanceOf(ContractRejectionException.class);
        assertThatThrownBy(() -> reader.fetchFacts(Optional.of(new Anchor(null, new UUID(2, 1))), 21))
                .isExactlyInstanceOf(ContractRejectionException.class);
        assertThatThrownBy(() -> reader.fetchFacts(Optional.of(new Anchor(TIME, null)), 21))
                .isExactlyInstanceOf(ContractRejectionException.class);
        verifyNoInteractions(scope);
    }
}
