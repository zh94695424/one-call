package com.onecall.core.operations_iam.internal.trialpolicyread;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static com.onecall.archtests.operations.OperationsTrialPolicyReadTestProviders.*;

import com.onecall.archtests.operations.OperationsTrialPolicyReadTestProviders;
import com.onecall.core.operations_iam.internal.subjectread.OperationsSubjectReadProperties;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.*;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;
import org.junit.jupiter.api.Test;

class OperationsTrialPolicyReadServiceTests {
    private void fails(Runnable action, Code code) {
        assertThatThrownBy(action::run).isInstanceOfSatisfying(Failure.class, failure -> assertThat(failure.code()).isEqualTo(code));
    }
    private DefaultOperationsTrialPolicyReadService timed(OperationsTrialPolicyReadTestProviders graph, LongSupplier clock) {
        return new DefaultOperationsTrialPolicyReadService(graph.transaction, graph.dsl, graph.scope,
                graph.beans.getBeanProvider(OperationsSubjectReadProperties.class), graph.beans.getBeanProvider(PolicyReader.class), clock);
    }
    private static PolicyFacts row(int versionNo, UUID identity, boolean enabled, Instant publishedAt) {
        return new PolicyFacts(identity, "FIRST-TRIAL", versionNo, 3600, 30, enabled, publishedAt, 1);
    }
    private void keyset(OperationsTrialPolicyReadTestProviders graph, List<PolicyFacts> rows) {
        when(graph.policies.fetchPolicies(any(), anyInt())).thenAnswer(invocation -> {
            Optional<Anchor> anchor = invocation.getArgument(0);
            int fetchLimit = invocation.getArgument(1);
            return rows.stream().filter(candidate -> anchor.isEmpty() || candidate.versionNo() < anchor.get().versionNo())
                    .limit(fetchLimit).toList();
        });
    }
    @Test void authorityPrecedesParsingPropertiesAndOwners() throws Exception {
        var graph = new OperationsTrialPolicyReadTestProviders();
        when(graph.employee.get("status", String.class)).thenReturn("DISABLED");
        fails(() -> graph.service.list(graph.caller, raw(Map.of("invalid", List.of("!")))), Code.FORBIDDEN);
        verifyNoInteractions(graph.policies);
        when(graph.employee.get("role", String.class)).thenReturn("SUPPORT");
        fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.SERVICE_UNAVAILABLE);
        when(graph.employee.get("role", String.class)).thenReturn(null);
        fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.SERVICE_UNAVAILABLE);
        when(graph.dsl.fetchOne(anyString(), any(Object[].class))).thenReturn(null);
        fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.UNAUTHENTICATED);
    }
    @Test void activeAdminAndOpsUseCurrentRowAndExactProjection() throws Exception {
        var graph = new OperationsTrialPolicyReadTestProviders();
        for (String role : List.of("ADMIN", "OPS")) {
            when(graph.employee.get("role", String.class)).thenReturn(role);
            var page = graph.service.list(graph.caller, raw(Map.of()));
            assertThat(page.items()).hasSize(1);
            var item = page.items().getFirst();
            assertThat(item.policyVersionId()).isEqualTo(POLICY);
            assertThat(item.campaignKey()).isEqualTo("FIRST-TRIAL");
            assertThat(item.versionNo()).isEqualTo(3);
            assertThat(item.grantedSeconds()).isEqualTo(3600);
            assertThat(item.validDays()).isEqualTo(30);
            assertThat(item.enabled()).isTrue();
            assertThat(item.publishedAt()).isEqualTo(TIME);
            assertThat(item.revision()).isEqualTo(1);
        }
    }
    @Test void emptyPageNeverResolvesOwnerAndMissingPropertiesUnavailable() throws Exception {
        var graph = new OperationsTrialPolicyReadTestProviders();
        when(graph.policies.fetchPolicies(any(), anyInt())).thenReturn(List.of());
        var page = graph.service.list(graph.caller, raw(Map.of()));
        assertThat(page.items()).isEmpty();
        assertThat(page.nextCursor()).isNull();
        assertThat(page.hasMore()).isFalse();
        graph.beans.destroySingleton("properties");
        fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.SERVICE_UNAVAILABLE);
    }
    @Test void projectionClassesProjectAsStoredIncludingStorageLegalTrueNull() throws Exception {
        var graph = new OperationsTrialPolicyReadTestProviders();
        var storageLegal = row(4, new UUID(2, 4), true, null);
        var disabled = row(5, new UUID(2, 5), false, TIME.minusSeconds(120));
        keyset(graph, List.of(disabled, storageLegal, draft(), published()));
        var page = graph.service.list(graph.caller, raw(Map.of()));
        assertThat(page.items()).hasSize(4);
        assertThat(page.items().get(0).enabled()).isFalse();
        assertThat(page.items().get(0).publishedAt()).isEqualTo(TIME.minusSeconds(120));
        assertThat(page.items().get(1).enabled()).isTrue();
        assertThat(page.items().get(1).publishedAt()).isNull();
        assertThat(page.items().get(2).enabled()).isFalse();
        assertThat(page.items().get(2).publishedAt()).isNull();
        assertThat(page.items().get(3).enabled()).isTrue();
        assertThat(page.items().get(3).publishedAt()).isNotNull();
    }
    @Test void malformedFactsAreInternalAndDependencyUnavailable() throws Exception {
        var graph = new OperationsTrialPolicyReadTestProviders();
        for (PolicyFacts bad : List.of(
                new PolicyFacts(POLICY, "OTHER", 3, 3600, 30, true, TIME, 1),
                new PolicyFacts(POLICY, "FIRST-TRIAL", 3, 0, 30, true, TIME, 1),
                new PolicyFacts(POLICY, "FIRST-TRIAL", 3, 3600, null, true, TIME, 1),
                new PolicyFacts(POLICY, "FIRST-TRIAL", 3, 3600, 30, null, TIME, 1),
                new PolicyFacts(POLICY, "FIRST-TRIAL", 3, 3600, 30, true, TIME, 0),
                new PolicyFacts(POLICY, "FIRST-TRIAL", 3, 3600, 30, true, TIME.plusNanos(1), 1),
                new PolicyFacts(POLICY, "FIRST-TRIAL", 3, 3600, 30, true, Instant.parse("+10000-01-01T00:00:00Z"), 1))) {
            when(graph.policies.fetchPolicies(any(), anyInt())).thenReturn(List.of(bad));
            fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.INTERNAL);
        }
        when(graph.policies.fetchPolicies(any(), anyInt())).thenThrow(new org.jooq.exception.DataAccessException("PRIVATE"));
        fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.SERVICE_UNAVAILABLE);
    }
    @Test void sentinelOnlyDeterminesOrderingAndHasMore() throws Exception {
        var graph = new OperationsTrialPolicyReadTestProviders();
        var sentinel = row(1, new UUID(0, 1), false, null);
        when(graph.policies.fetchPolicies(any(), eq(2))).thenReturn(List.of(policy(), sentinel));
        var page = graph.service.list(graph.caller, raw(Map.of("limit", List.of("1"))));
        assertThat(page.hasMore()).isTrue();
        assertThat(page.nextCursor()).isNotBlank();
        assertThat(page.items()).hasSize(1);
        when(graph.policies.fetchPolicies(any(), eq(2))).thenReturn(List.of(sentinel, policy()));
        fails(() -> graph.service.list(graph.caller, raw(Map.of("limit", List.of("1")))), Code.INTERNAL);
        for (PolicyFacts malformed : List.of(
                new PolicyFacts(new UUID(0, 2), "OTHER", 1, 3600, 30, true, TIME, 1),
                new PolicyFacts(new UUID(0, 2), "FIRST-TRIAL", 1, 0, 30, true, TIME, 1),
                new PolicyFacts(new UUID(0, 2), "FIRST-TRIAL", 1, 3600, null, true, TIME, 1),
                new PolicyFacts(new UUID(0, 2), "FIRST-TRIAL", 1, 3600, 30, null, TIME, 1),
                new PolicyFacts(new UUID(0, 2), "FIRST-TRIAL", 1, 3600, 30, true, TIME, 0),
                new PolicyFacts(new UUID(0, 2), "FIRST-TRIAL", 1, 3600, 30, true, TIME.plusNanos(1), 1),
                new PolicyFacts(new UUID(0, 2), "FIRST-TRIAL", 1, 3600, 30, true, Instant.parse("+10000-01-01T00:00:00Z"), 1))) {
            keyset(graph, List.of(policy(), malformed));
            var tolerant = graph.service.list(graph.caller, raw(Map.of("limit", List.of("1"))));
            assertThat(tolerant.items()).hasSize(1);
            assertThat(tolerant.items().getFirst().policyVersionId()).isEqualTo(POLICY);
            assertThat(tolerant.hasMore()).isTrue();
            assertThat(tolerant.nextCursor()).isNotBlank();
            fails(() -> graph.service.list(graph.caller, raw(Map.of("limit", List.of("1"), "cursor", List.of(tolerant.nextCursor())))), Code.INTERNAL);
        }
    }
    @Test void sameVersionNoUuidTieBreakAndStrictOrderUseUnsignedFakeFacts() throws Exception {
        var graph = new OperationsTrialPolicyReadTestProviders();
        var high = row(5, new UUID(-1L, -1L), true, TIME);
        var low = row(5, new UUID(0L, 1L), true, TIME);
        when(graph.policies.fetchPolicies(any(), anyInt())).thenReturn(List.of(high, low));
        assertThat(graph.service.list(graph.caller, raw(Map.of())).items()).hasSize(2);
        when(graph.policies.fetchPolicies(any(), anyInt())).thenReturn(List.of(low, high));
        fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.INTERNAL);
        when(graph.policies.fetchPolicies(any(), anyInt())).thenReturn(List.of(high, high));
        fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.INTERNAL);
    }
    @Test void tailMatrixPinsNextCursorAndHasMoreForEmptyBelowEqualAndAboveLimit() throws Exception {
        var graph = new OperationsTrialPolicyReadTestProviders();
        var rows = List.of(row(4, new UUID(9, 4), true, TIME), row(3, new UUID(9, 3), true, TIME),
                row(2, new UUID(9, 2), false, null), row(1, new UUID(9, 1), false, TIME));
        keyset(graph, rows);
        var empty = new OperationsTrialPolicyReadTestProviders();
        when(empty.policies.fetchPolicies(any(), anyInt())).thenReturn(List.of());
        var emptyPage = empty.service.list(empty.caller, raw(Map.of("limit", List.of("3"))));
        assertThat(emptyPage.items()).isEmpty(); assertThat(emptyPage.nextCursor()).isNull(); assertThat(emptyPage.hasMore()).isFalse();
        var below = graph.service.list(graph.caller, raw(Map.of("limit", List.of("5"))));
        assertThat(below.items()).hasSize(4); assertThat(below.nextCursor()).isNull(); assertThat(below.hasMore()).isFalse();
        var equal = graph.service.list(graph.caller, raw(Map.of("limit", List.of("4"))));
        assertThat(equal.items()).hasSize(4); assertThat(equal.nextCursor()).isNull(); assertThat(equal.hasMore()).isFalse();
        var above = graph.service.list(graph.caller, raw(Map.of("limit", List.of("3"))));
        assertThat(above.items()).hasSize(3); assertThat(above.nextCursor()).isNotNull(); assertThat(above.hasMore()).isTrue();
        var tail = graph.service.list(graph.caller, raw(Map.of("limit", List.of("3"), "cursor", List.of(above.nextCursor()))));
        assertThat(tail.items()).hasSize(1); assertThat(tail.nextCursor()).isNull(); assertThat(tail.hasMore()).isFalse();
        assertThat(tail.items().getFirst().versionNo()).isEqualTo(1);
    }
    @Test void transactionCompletionAndRoleCleanupOverrideDomainOrSuccess() throws Exception {
        var graph = new OperationsTrialPolicyReadTestProviders();
        doThrow(new Failure(Code.SERVICE_UNAVAILABLE)).when(graph.scope).exit();
        fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.SERVICE_UNAVAILABLE);
        doNothing().when(graph.scope).exit();
        doThrow(new java.sql.SQLException("PRIVATE")).when(graph.connection).commit();
        fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.SERVICE_UNAVAILABLE);
    }
    @Test void ownerPortContractRejectionIsServiceUnavailableNotInternal() throws Exception {
        var graph = new OperationsTrialPolicyReadTestProviders();
        doThrow(new ContractRejectionException("Invalid trial policy query")).when(graph.policies).fetchPolicies(any(), anyInt());
        fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.SERVICE_UNAVAILABLE);
        doThrow(new IllegalStateException(new ContractRejectionException("wrapped"))).when(graph.policies).fetchPolicies(any(), anyInt());
        fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.SERVICE_UNAVAILABLE);
    }
    @Test void nonPortIllegalArgumentFailuresRemainInternalNotServiceUnavailable() throws Exception {
        var graph = new OperationsTrialPolicyReadTestProviders();
        doThrow(new IllegalArgumentException("plain IllegalArgumentException")).when(graph.policies).fetchPolicies(any(), anyInt());
        fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.INTERNAL);
        doThrow(new IllegalStateException(new IllegalArgumentException("library defect"))).when(graph.policies).fetchPolicies(any(), anyInt());
        fails(() -> graph.service.list(graph.caller, raw(Map.of())), Code.INTERNAL);
    }
    @Test void budgetExhaustionAtEntryAuthorityFetchAndCompletionNeverEmitsPartialPage() throws Exception {
        for (String stage : List.of("entry", "authority", "parse", "preFetch", "fetch", "preReturn", "exit", "commit")) {
            var graph = new OperationsTrialPolicyReadTestProviders();
            var elapsed = new AtomicLong();
            var reads = new AtomicInteger();
            int firstExpiredRead = switch (stage) { case "parse" -> 4; case "preFetch" -> 5; case "preReturn" -> 7; default -> 0; };
            LongSupplier clock = firstExpiredRead == 0 ? elapsed::get
                    : () -> reads.incrementAndGet() >= firstExpiredRead ? 5_000_000_000L : 0L;
            var service = timed(graph, clock);
            when(graph.policies.fetchPolicies(any(), anyInt())).thenAnswer(invocation -> {
                if ("fetch".equals(stage)) elapsed.set(5_000_000_000L);
                return "fetch".equals(stage)
                        ? List.of(new PolicyFacts(POLICY, "OTHER", 3, 3600, 30, true, TIME, 1))
                        : List.of(policy());
            });
            String tamperedCursor = null;
            switch (stage) {
                case "entry" -> doAnswer(invocation -> { elapsed.set(5_000_000_000L); return null; }).when(graph.scope).enter();
                case "authority" -> when(graph.dsl.fetchOne(anyString(), any(Object[].class))).thenAnswer(invocation -> {
                    elapsed.set(5_000_000_000L); return graph.employee;
                });
                case "parse" -> {
                    byte[] bytes = Base64.getUrlDecoder().decode(new OperationsTrialPolicyCursorCodec(properties())
                            .encode(new Anchor(3, POLICY), OperationsTrialPolicyReadRequest.emptyFilterDigest()));
                    bytes[bytes.length - 1] ^= 1;
                    tamperedCursor = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                }
                case "exit" -> doAnswer(invocation -> { elapsed.set(5_000_000_000L); return null; }).when(graph.scope).exit();
                case "commit" -> doAnswer(invocation -> { elapsed.set(5_000_000_000L); return null; }).when(graph.connection).commit();
                default -> { }
            }
            Map<String, List<String>> query = switch (stage) {
                case "parse" -> Map.of("cursor", List.of(tamperedCursor));
                case "authority" -> Map.of("limit", List.of("0"));
                default -> Map.of();
            };
            fails(() -> service.list(graph.caller, raw(query)), Code.SERVICE_UNAVAILABLE);
            verify(graph.scope).exit();
            if ("entry".equals(stage)) verify(graph.dsl, never()).fetchOne(anyString(), any(Object[].class));
            if (Set.of("entry", "authority", "parse", "preFetch").contains(stage)) verifyNoInteractions(graph.policies);
            if (Set.of("entry", "authority", "parse", "preFetch", "fetch", "preReturn").contains(stage)) {
                verify(graph.connection).rollback();
                verify(graph.connection, never()).commit();
            }
        }
    }
    @Test void fiveSecondRequestBudgetIsExactAndStrictAtTheListFetchCheckpoint() throws Exception {
        var withinGraph = new OperationsTrialPolicyReadTestProviders();
        var withinElapsed = new AtomicLong();
        var within = timed(withinGraph, withinElapsed::get);
        when(withinGraph.policies.fetchPolicies(any(), anyInt())).thenAnswer(invocation -> {
            withinElapsed.set(4_999_999_999L); return List.of(policy());
        });
        var page = within.list(withinGraph.caller, raw(Map.of()));
        assertThat(page.items()).hasSize(1);
        assertThat(page.hasMore()).isFalse();
        assertThat(page.nextCursor()).isNull();
        verify(withinGraph.connection).commit();
        var exhaustedGraph = new OperationsTrialPolicyReadTestProviders();
        var exhaustedElapsed = new AtomicLong();
        var exhausted = timed(exhaustedGraph, exhaustedElapsed::get);
        when(exhaustedGraph.policies.fetchPolicies(any(), anyInt())).thenAnswer(invocation -> {
            exhaustedElapsed.set(5_000_000_000L); return List.of(policy());
        });
        fails(() -> exhausted.list(exhaustedGraph.caller, raw(Map.of())), Code.SERVICE_UNAVAILABLE);
        verify(exhaustedGraph.connection).rollback();
        verify(exhaustedGraph.connection, never()).commit();
    }
}
