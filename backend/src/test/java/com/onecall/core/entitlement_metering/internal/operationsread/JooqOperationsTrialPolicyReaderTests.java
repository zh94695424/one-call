package com.onecall.core.entitlement_metering.internal.operationsread;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.*;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext.Role;
import java.util.*;
import java.util.function.Supplier;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.tools.jdbc.*;
import org.junit.jupiter.api.Test;

class JooqOperationsTrialPolicyReaderTests {
    @Test void allPredicatesAreBoundAndOwnerScopeIsRestoredByContext() {
        var captured = new ArrayList<MockExecuteContext>();
        var dsl = DSL.using(new MockConnection(context -> {
            captured.add(context);
            return new MockResult[] { new MockResult(0, DSL.using(SQLDialect.POSTGRES).newResult(DSL.field("id", UUID.class))) };
        }), SQLDialect.POSTGRES);
        var scope = mock(OperationsReadContext.class);
        when(scope.scoped(eq(Role.TRIAL), any())).thenAnswer(call -> ((Supplier<?>) call.getArgument(1)).get());
        var reader = new JooqOperationsTrialPolicyReader(dsl, scope);
        for (boolean seek : List.of(false, true))
            reader.fetchPolicies(seek ? Optional.of(new Anchor(7, new UUID(2, 1))) : Optional.empty(), 21);
        assertThat(captured).hasSize(2);
        for (var query : captured) {
            assertThat(query.sql()).startsWith("SELECT id, campaign_key, version_no, granted_seconds, valid_days, enabled, published_at, revision")
                    .contains("FROM entitlement_metering.trial_policy_version")
                    .contains("ORDER BY version_no DESC, id DESC LIMIT ?")
                    .doesNotContain("snapshot", "published_by_employee_id", "COUNT", "OFFSET", "FOR UPDATE", "SELECT *",
                            "INSERT ", "UPDATE ", "DELETE ", "JOIN", "trial_grant", "entitlement_grant");
            assertThat(query.bindings()[query.bindings().length - 1]).isEqualTo(21);
        }
        assertThat(captured.get(0).sql()).doesNotContain("WHERE");
        assertThat(captured.get(1).sql()).contains("WHERE (version_no, id) < (CAST(? AS integer), CAST(? AS uuid))");
        assertThat(captured.get(1).bindings()[0]).isEqualTo(7);
        assertThat(captured.get(1).bindings()[1]).isEqualTo(new UUID(2, 1));
        verify(scope, times(2)).scoped(eq(Role.TRIAL), any());
    }
    @Test void invalidPortInputsNeverEnterOwnerScope() {
        var scope = mock(OperationsReadContext.class);
        var reader = new JooqOperationsTrialPolicyReader(mock(org.jooq.DSLContext.class), scope);
        for (int limit : List.of(0, 1, 102)) assertThatThrownBy(() -> reader.fetchPolicies(Optional.empty(), limit))
                .isExactlyInstanceOf(ContractRejectionException.class);
        assertThatThrownBy(() -> reader.fetchPolicies(null, 21)).isExactlyInstanceOf(ContractRejectionException.class);
        assertThatThrownBy(() -> reader.fetchPolicies(Optional.of(new Anchor(0, new UUID(2, 1))), 21))
                .isExactlyInstanceOf(ContractRejectionException.class);
        assertThatThrownBy(() -> reader.fetchPolicies(Optional.of(new Anchor(1, null)), 21))
                .isExactlyInstanceOf(ContractRejectionException.class);
        verifyNoInteractions(scope);
    }
}
