package com.onecall.core.operations_iam.internal.auditread;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static com.onecall.archtests.operations.OperationsAuditReadTestProviders.*;

import com.onecall.archtests.operations.OperationsAuditReadTestProviders;
import com.onecall.core.operations_iam.internal.subjectread.OperationsSubjectReadProperties;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.*;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code;
import com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;

class OperationsAuditReadServiceTests {
    private static final java.util.concurrent.atomic.AtomicLong TRACE_SEQUENCE = new java.util.concurrent.atomic.AtomicLong();
    private static UUID nextTrace() { return new UUID(46, TRACE_SEQUENCE.incrementAndGet()); }
    private void fails(Runnable action, Code code) {
        assertThatThrownBy(action::run).isInstanceOfSatisfying(Failure.class, failure -> assertThat(failure.code()).isEqualTo(code));
    }
    private DefaultOperationsAuditReadService timed(OperationsAuditReadTestProviders graph, LongSupplier clock) {
        return new DefaultOperationsAuditReadService(graph.transaction, graph.dsl, graph.scope,
                graph.beans.getBeanProvider(OperationsSubjectReadProperties.class), graph.beans.getBeanProvider(AuditReader.class), graph.beans.getBeanProvider(com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort.class), clock, () -> TIME);
    }
    @Test void successCommitsReadBeforeAppendingOneTraceBoundEvent() throws Exception {
        var graph = new OperationsAuditReadTestProviders(); UUID trace = new UUID(46, 1);
        var service = timed(graph, () -> 0L);
        assertThat(service.list(graph.caller, raw(Map.of()), trace).items()).hasSize(1);
        var order = inOrder(graph.connection, graph.accessEvents);
        order.verify(graph.connection).commit();
        order.verify(graph.accessEvents).append(new com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort.AccessEvent(
                trace, TIME, "AUDIT_READ", "EMPLOYEE", EMPLOYEE, null));
        verifyNoMoreInteractions(graph.accessEvents);
    }
    @Test void frozenDenialsAppendOnlyAfterReadRollback() throws Exception {
        for (Code code : List.of(Code.UNAUTHENTICATED, Code.FORBIDDEN, Code.VALIDATION_FAILED, Code.CURSOR_INVALID, Code.CURSOR_FILTER_MISMATCH)) {
            var graph = new OperationsAuditReadTestProviders(); UUID trace = nextTrace();
            doThrow(new Failure(code)).when(graph.facts).fetchFacts(any(), anyInt());
            fails(() -> timed(graph, () -> 0L).list(graph.caller, raw(Map.of()), trace), code);
            var order = inOrder(graph.connection, graph.accessEvents);
            order.verify(graph.connection).rollback();
            order.verify(graph.accessEvents).append(new com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort.AccessEvent(
                    trace, TIME, "AUDIT_READ_DENIED", code == Code.UNAUTHENTICATED ? "SERVICE" : "EMPLOYEE",
                    code == Code.UNAUTHENTICATED ? null : EMPLOYEE, code.name()));
            verifyNoMoreInteractions(graph.accessEvents);
        }
    }
    @Test void unmappedDomainCodesFailClosedWithoutDenialEvents() throws Exception {
        for (Code code : Code.values()) {
            if (List.of(Code.UNAUTHENTICATED, Code.FORBIDDEN, Code.VALIDATION_FAILED, Code.CURSOR_INVALID,
                    Code.CURSOR_FILTER_MISMATCH, Code.INTERNAL, Code.SERVICE_UNAVAILABLE).contains(code)) continue;
            var graph = new OperationsAuditReadTestProviders();
            doThrow(new Failure(code)).when(graph.facts).fetchFacts(any(), anyInt());
            fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), code);
            verifyNoInteractions(graph.accessEvents);
        }
    }
    @Test void internalAndInfrastructureFailuresNeverAppend() throws Exception {
        for (Code code : List.of(Code.INTERNAL, Code.SERVICE_UNAVAILABLE)) {
            var graph = new OperationsAuditReadTestProviders();
            doThrow(new Failure(code)).when(graph.facts).fetchFacts(any(), anyInt());
            fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), code);
            verifyNoInteractions(graph.accessEvents);
        }
    }
    @Test void failedAppendOverridesBothPageAndMappedDenial() throws Exception {
        for (boolean denial : List.of(false, true)) {
            var graph = new OperationsAuditReadTestProviders();
            if (denial) when(graph.employee.get("status", String.class)).thenReturn("DISABLED");
            when(graph.accessEvents.append(any())).thenThrow(new IllegalStateException("PRIVATE"));
            fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
            verify(graph.accessEvents).append(any());
        }
    }
    @Test void nullAppendResultAndMissingOrAmbiguousPortFailClosed() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        when(graph.accessEvents.append(any())).thenReturn(null);
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
        graph.beans.destroySingleton("accessEvents");
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
        graph.beans.registerSingleton("firstAccess", graph.accessEvents);
        graph.beans.registerSingleton("secondAccess", mock(com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort.class));
        clearInvocations(graph.accessEvents);
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
        verifyNoInteractions(graph.accessEvents);
    }
    @Test void readCommitOrCleanupFailureSuppressesAllEvents() throws Exception {
        for (boolean cleanup : List.of(false, true)) {
            var graph = new OperationsAuditReadTestProviders();
            if (cleanup) doThrow(new Failure(Code.SERVICE_UNAVAILABLE)).when(graph.scope).exit();
            else doThrow(new java.sql.SQLException("PRIVATE")).when(graph.connection).commit();
            fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
            verifyNoInteractions(graph.accessEvents);
        }
    }
    private void keyset(OperationsAuditReadTestProviders graph, List<AuditFacts> rows) {
        when(graph.facts.fetchFacts(any(), anyInt())).thenAnswer(invocation -> {
            Optional<Anchor> anchor = invocation.getArgument(0);
            int fetchLimit = invocation.getArgument(1);
            return rows.stream().filter(candidate -> anchor.isEmpty() || candidate.occurredAt().isBefore(anchor.get().occurredAt())
                    || candidate.occurredAt().equals(anchor.get().occurredAt())
                    && (Long.compareUnsigned(candidate.auditId().getMostSignificantBits(), anchor.get().auditId().getMostSignificantBits()) < 0
                    || candidate.auditId().getMostSignificantBits() == anchor.get().auditId().getMostSignificantBits()
                    && Long.compareUnsigned(candidate.auditId().getLeastSignificantBits(), anchor.get().auditId().getLeastSignificantBits()) < 0))
                    .limit(fetchLimit).toList();
        });
    }
    @Test void authorityPrecedesParsingPropertiesAndOwners() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        when(graph.employee.get("status", String.class)).thenReturn("DISABLED");
        fails(() -> graph.service.list(graph.caller, raw(Map.of("invalid", List.of("!"))), nextTrace()), Code.FORBIDDEN);
        verifyNoInteractions(graph.facts);
        when(graph.employee.get("role", String.class)).thenReturn("SUPPORT");
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
        when(graph.employee.get("role", String.class)).thenReturn(null);
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
        when(graph.dsl.fetchOne(anyString(), any(Object[].class))).thenReturn(null);
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.UNAUTHENTICATED);
    }
    @Test void activeAdminAndOpsUseCurrentRowAndExactProjection() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        for (String role : List.of("ADMIN", "OPS")) {
            when(graph.employee.get("role", String.class)).thenReturn(role);
            var page = graph.service.list(graph.caller, raw(Map.of()), nextTrace());
            assertThat(page.items()).hasSize(1);
            var item = page.items().getFirst();
            assertThat(item.auditId()).isEqualTo(AUDIT);
            assertThat(item.occurredAt()).isEqualTo(TIME);
            assertThat(item.actorType()).isEqualTo("EMPLOYEE");
            assertThat(item.actorId()).isEqualTo(EMPLOYEE);
            assertThat(item.actionCode()).isEqualTo("SUBJECT_SUSPEND");
            assertThat(item.objectType()).isEqualTo("SUBJECT");
            assertThat(item.objectId()).isEqualTo(OBJECT);
            assertThat(item.reasonCode()).isEqualTo("ABUSE_REPORT");
            assertThat(item.traceId()).isEqualTo(TRACE);
            assertThat(item.beforeSnapshot().status()).isEqualTo("ACTIVE");
            assertThat(item.beforeSnapshot().revision()).isEqualTo(3);
            assertThat(item.beforeSnapshot().reasonCode()).isEqualTo("ABUSE_REPORT");
            assertThat(item.afterSnapshot().status()).isEqualTo("SUSPENDED");
            assertThat(item.afterSnapshot().revision()).isEqualTo(4);
            assertThat(item.afterSnapshot().reasonCode()).isEqualTo("ABUSE_REPORT");
        }
    }
    @Test void emptyPageNeverResolvesOwnerAndMissingPropertiesUnavailable() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        when(graph.facts.fetchFacts(any(), anyInt())).thenReturn(List.of());
        var page = graph.service.list(graph.caller, raw(Map.of()), nextTrace());
        assertThat(page.items()).isEmpty();
        assertThat(page.nextCursor()).isNull();
        assertThat(page.hasMore()).isFalse();
        graph.beans.destroySingleton("properties");
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
    }
    @Test void projectionClassesProjectAsStoredIncludingSystemWithNonNullId() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        var systemIdentified = new AuditFacts(new UUID(2, 5), TIME.minusSeconds(30), "SYSTEM", new UUID(4, 5),
                "SEED_SYSTEM_IDENTIFIED", "SYSTEM", new UUID(5, 5), null,
                "{\"status\":\"ACTIVE\",\"revision\":0,\"reasonCode\":\"SEED\"}", null, TRACE);
        var accountNullExtras = new AuditFacts(new UUID(2, 6), TIME.minusSeconds(60), "ACCOUNT", new UUID(4, 6),
                "SHARE_GRANT_CREATE", "EVIDENCE_SHARE_GRANT", new UUID(5, 6), null, null,
                "{\"status\":\"ACTIVE\",\"revision\":1}", null);
        keyset(graph, List.of(fact(), row(new UUID(2, 4), TIME.minusSeconds(10), null, null), systemIdentified, accountNullExtras));
        var page = graph.service.list(graph.caller, raw(Map.of()), nextTrace());
        assertThat(page.items()).hasSize(4);
        var absent = page.items().get(1);
        assertThat(absent.actorType()).isEqualTo("SYSTEM");
        assertThat(absent.actorId()).isNull();
        assertThat(absent.objectId()).isNull();
        assertThat(absent.beforeSnapshot()).isNull();
        assertThat(absent.afterSnapshot()).isNull();
        var identified = page.items().get(2);
        assertThat(identified.actorType()).isEqualTo("SYSTEM");
        assertThat(identified.actorId()).isEqualTo(new UUID(4, 5));
        assertThat(identified.objectId()).isEqualTo(new UUID(5, 5));
        assertThat(identified.beforeSnapshot().revision()).isZero();
        assertThat(identified.afterSnapshot()).isNull();
        var account = page.items().get(3);
        assertThat(account.reasonCode()).isNull();
        assertThat(account.traceId()).isNull();
        assertThat(account.beforeSnapshot()).isNull();
        assertThat(account.afterSnapshot().status()).isEqualTo("ACTIVE");
        assertThat(account.afterSnapshot().reasonCode()).isNull();
    }
    @Test void malformedFactsAreInternalAndDependencyUnavailable() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        for (AuditFacts bad : List.of(
                new AuditFacts(null, TIME, "SYSTEM", null, "SEED_FACT", "SYSTEM", null, null, null, null, null),
                new AuditFacts(AUDIT, null, "SYSTEM", null, "SEED_FACT", "SYSTEM", null, null, null, null, null),
                new AuditFacts(AUDIT, TIME, "ROBOT", null, "SEED_FACT", "SYSTEM", null, null, null, null, null),
                new AuditFacts(AUDIT, TIME, "ACCOUNT", null, "SEED_FACT", "SYSTEM", null, null, null, null, null),
                new AuditFacts(AUDIT, TIME, "SYSTEM", null, "bad_code", "SYSTEM", null, null, null, null, null),
                new AuditFacts(AUDIT, TIME, "SYSTEM", null, "SEED_FACT", " ", null, null, null, null, null),
                new AuditFacts(AUDIT, TIME, "SYSTEM", null, "SEED_FACT", "SUBJECT", null, null, null, null, null),
                new AuditFacts(AUDIT, TIME, "SYSTEM", null, "SEED_FACT", "SYSTEM", null, "x".repeat(129), null, null, null),
                new AuditFacts(AUDIT, TIME, "SYSTEM", null, "SEED_FACT", "SYSTEM", null, null, null, null, "x".repeat(129)),
                new AuditFacts(AUDIT, TIME.plusNanos(1), "SYSTEM", null, "SEED_FACT", "SYSTEM", null, null, null, null, null),
                new AuditFacts(AUDIT, Instant.parse("+10000-01-01T00:00:00Z"), "SYSTEM", null, "SEED_FACT", "SYSTEM", null, null, null, null, null),
                new AuditFacts(AUDIT, Instant.parse("0000-01-01T00:00:00Z"), "SYSTEM", null, "SEED_FACT", "SYSTEM", null, null, null, null, null))) {
            when(graph.facts.fetchFacts(any(), anyInt())).thenReturn(List.of(bad));
            fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.INTERNAL);
        }
        when(graph.facts.fetchFacts(any(), anyInt())).thenThrow(new org.jooq.exception.DataAccessException("PRIVATE"));
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
    }
    @Test void sentinelOnlyDeterminesOrderingAndHasMore() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        var sentinel = row(new UUID(0, 1), TIME.minusSeconds(60), null, null);
        when(graph.facts.fetchFacts(any(), eq(2))).thenReturn(List.of(fact(), sentinel));
        var page = graph.service.list(graph.caller, raw(Map.of("limit", List.of("1"))), nextTrace());
        assertThat(page.hasMore()).isTrue();
        assertThat(page.nextCursor()).isNotBlank();
        assertThat(page.items()).hasSize(1);
        when(graph.facts.fetchFacts(any(), eq(2))).thenReturn(List.of(sentinel, fact()));
        fails(() -> graph.service.list(graph.caller, raw(Map.of("limit", List.of("1"))), nextTrace()), Code.INTERNAL);
        for (AuditFacts malformed : List.of(
                new AuditFacts(new UUID(0, 2), TIME.minusSeconds(60), "ROBOT", null, "SEED_FACT", "SYSTEM", null, null, null, null, null),
                new AuditFacts(new UUID(0, 2), TIME.minusSeconds(60), "ACCOUNT", null, "SEED_FACT", "SYSTEM", null, null, null, null, null),
                new AuditFacts(new UUID(0, 2), TIME.minusSeconds(60), "SYSTEM", null, "bad_code", "SYSTEM", null, null, null, null, null),
                new AuditFacts(new UUID(0, 2), TIME.minusSeconds(60).plusNanos(1), "SYSTEM", null, "SEED_FACT", "SYSTEM", null, null, null, null, null),
                new AuditFacts(new UUID(0, 2), Instant.parse("0000-01-01T00:00:00Z"), "SYSTEM", null, "SEED_FACT", "SYSTEM", null, null, null, null, null))) {
            keyset(graph, List.of(fact(), malformed));
            var tolerant = graph.service.list(graph.caller, raw(Map.of("limit", List.of("1"))), nextTrace());
            assertThat(tolerant.items()).hasSize(1);
            assertThat(tolerant.items().getFirst().auditId()).isEqualTo(AUDIT);
            assertThat(tolerant.hasMore()).isTrue();
            assertThat(tolerant.nextCursor()).isNotBlank();
            fails(() -> graph.service.list(graph.caller, raw(Map.of("limit", List.of("1"), "cursor", List.of(tolerant.nextCursor()))), nextTrace()), Code.INTERNAL);
        }
    }
    @Test void sameOccurredAtUuidTieBreakAndStrictOrderUseUnsignedFakeFacts() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        var high = row(new UUID(-1L, -1L), TIME, null, null);
        var low = row(new UUID(0L, 1L), TIME, null, null);
        when(graph.facts.fetchFacts(any(), anyInt())).thenReturn(List.of(high, low));
        assertThat(graph.service.list(graph.caller, raw(Map.of()), nextTrace()).items()).hasSize(2);
        when(graph.facts.fetchFacts(any(), anyInt())).thenReturn(List.of(low, high));
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.INTERNAL);
        when(graph.facts.fetchFacts(any(), anyInt())).thenReturn(List.of(high, high));
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.INTERNAL);
        var older = row(new UUID(-1L, -1L), TIME.minusSeconds(1), null, null);
        when(graph.facts.fetchFacts(any(), anyInt())).thenReturn(List.of(older, high));
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.INTERNAL);
    }
    @Test void tailMatrixPinsNextCursorAndHasMoreForEmptyBelowEqualAndAboveLimit() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        var rows = List.of(row(new UUID(9, 4), TIME, null, null), row(new UUID(9, 3), TIME.minusSeconds(10), null, null),
                row(new UUID(9, 2), TIME.minusSeconds(20), null, null), row(new UUID(9, 1), TIME.minusSeconds(30), null, null));
        keyset(graph, rows);
        var empty = new OperationsAuditReadTestProviders();
        when(empty.facts.fetchFacts(any(), anyInt())).thenReturn(List.of());
        var emptyPage = empty.service.list(empty.caller, raw(Map.of("limit", List.of("3"))), nextTrace());
        assertThat(emptyPage.items()).isEmpty(); assertThat(emptyPage.nextCursor()).isNull(); assertThat(emptyPage.hasMore()).isFalse();
        var below = graph.service.list(graph.caller, raw(Map.of("limit", List.of("5"))), nextTrace());
        assertThat(below.items()).hasSize(4); assertThat(below.nextCursor()).isNull(); assertThat(below.hasMore()).isFalse();
        var equal = graph.service.list(graph.caller, raw(Map.of("limit", List.of("4"))), nextTrace());
        assertThat(equal.items()).hasSize(4); assertThat(equal.nextCursor()).isNull(); assertThat(equal.hasMore()).isFalse();
        var above = graph.service.list(graph.caller, raw(Map.of("limit", List.of("3"))), nextTrace());
        assertThat(above.items()).hasSize(3); assertThat(above.nextCursor()).isNotNull(); assertThat(above.hasMore()).isTrue();
        var tail = graph.service.list(graph.caller, raw(Map.of("limit", List.of("3"), "cursor", List.of(above.nextCursor()))), nextTrace());
        assertThat(tail.items()).hasSize(1); assertThat(tail.nextCursor()).isNull(); assertThat(tail.hasMore()).isFalse();
        assertThat(tail.items().getFirst().auditId()).isEqualTo(new UUID(9, 1));
    }
    @Test void transactionCompletionAndRoleCleanupOverrideDomainOrSuccess() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        doThrow(new Failure(Code.SERVICE_UNAVAILABLE)).when(graph.scope).exit();
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
        doNothing().when(graph.scope).exit();
        doThrow(new java.sql.SQLException("PRIVATE")).when(graph.connection).commit();
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
    }
    @Test void ownerPortContractRejectionIsServiceUnavailableNotInternal() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        doThrow(new ContractRejectionException("Invalid audit query")).when(graph.facts).fetchFacts(any(), anyInt());
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
        doThrow(new IllegalStateException(new ContractRejectionException("wrapped"))).when(graph.facts).fetchFacts(any(), anyInt());
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
        doThrow(new com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.ContractRejectionException("foreign port"))
                .when(graph.facts).fetchFacts(any(), anyInt());
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.INTERNAL);
    }
    @Test void nonPortIllegalArgumentFailuresRemainInternalNotServiceUnavailable() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        doThrow(new IllegalArgumentException("plain IllegalArgumentException")).when(graph.facts).fetchFacts(any(), anyInt());
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.INTERNAL);
        doThrow(new IllegalStateException(new IllegalArgumentException("library defect"))).when(graph.facts).fetchFacts(any(), anyInt());
        fails(() -> graph.service.list(graph.caller, raw(Map.of()), nextTrace()), Code.INTERNAL);
    }
    @Test void budgetExhaustionAtEntryAuthorityFetchAndCompletionNeverEmitsPartialPage() throws Exception {
        for (String stage : List.of("entry", "authority", "parse", "preFetch", "fetch", "preReturn", "exit", "commit")) {
            var graph = new OperationsAuditReadTestProviders();
            var elapsed = new AtomicLong();
            var reads = new AtomicInteger();
            int firstExpiredRead = switch (stage) { case "parse" -> 4; case "preFetch" -> 5; case "preReturn" -> 7; default -> 0; };
            LongSupplier clock = firstExpiredRead == 0 ? elapsed::get
                    : () -> reads.incrementAndGet() >= firstExpiredRead ? 5_000_000_000L : 0L;
            var service = timed(graph, clock);
            when(graph.facts.fetchFacts(any(), anyInt())).thenAnswer(invocation -> {
                if ("fetch".equals(stage)) elapsed.set(5_000_000_000L);
                return "fetch".equals(stage)
                        ? List.of(new AuditFacts(AUDIT, TIME, "ROBOT", null, "SEED_FACT", "SYSTEM", null, null, null, null, null))
                        : List.of(fact());
            });
            String tamperedCursor = null;
            switch (stage) {
                case "entry" -> doAnswer(invocation -> { elapsed.set(5_000_000_000L); return null; }).when(graph.scope).enter();
                case "authority" -> when(graph.dsl.fetchOne(anyString(), any(Object[].class))).thenAnswer(invocation -> {
                    elapsed.set(5_000_000_000L); return graph.employee;
                });
                case "parse" -> {
                    byte[] bytes = Base64.getUrlDecoder().decode(new OperationsAuditCursorCodec(properties())
                            .encode(new Anchor(TIME, AUDIT), OperationsAuditReadRequest.emptyFilterDigest()));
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
            fails(() -> service.list(graph.caller, raw(query), nextTrace()), Code.SERVICE_UNAVAILABLE);
            verify(graph.scope).exit();
            if ("entry".equals(stage)) verify(graph.dsl, never()).fetchOne(anyString(), any(Object[].class));
            if (Set.of("entry", "authority", "parse", "preFetch").contains(stage)) verifyNoInteractions(graph.facts);
            if (Set.of("entry", "authority", "parse", "preFetch", "fetch", "preReturn").contains(stage)) {
                verify(graph.connection).rollback();
                verify(graph.connection, never()).commit();
            }
        }
    }
    @Test void fiveSecondRequestBudgetIsExactAndStrictAtTheListFetchCheckpoint() throws Exception {
        var withinGraph = new OperationsAuditReadTestProviders();
        var withinElapsed = new AtomicLong();
        var within = timed(withinGraph, withinElapsed::get);
        when(withinGraph.facts.fetchFacts(any(), anyInt())).thenAnswer(invocation -> {
            withinElapsed.set(4_999_999_999L); return List.of(fact());
        });
        var page = within.list(withinGraph.caller, raw(Map.of()), nextTrace());
        assertThat(page.items()).hasSize(1);
        assertThat(page.hasMore()).isFalse();
        assertThat(page.nextCursor()).isNull();
        verify(withinGraph.connection).commit();
        var exhaustedGraph = new OperationsAuditReadTestProviders();
        var exhaustedElapsed = new AtomicLong();
        var exhausted = timed(exhaustedGraph, exhaustedElapsed::get);
        when(exhaustedGraph.facts.fetchFacts(any(), anyInt())).thenAnswer(invocation -> {
            exhaustedElapsed.set(5_000_000_000L); return List.of(fact());
        });
        fails(() -> exhausted.list(exhaustedGraph.caller, raw(Map.of()), nextTrace()), Code.SERVICE_UNAVAILABLE);
        verify(exhaustedGraph.connection).rollback();
        verify(exhaustedGraph.connection, never()).commit();
    }
    @Test void nonProjectableSnapshotsProjectToNullWithoutRawLeak() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        String orderShape = "{\"orderId\":\"o-1\",\"orderNo\":\"NO-1\",\"accountId\":\"a-1\",\"ownerOrganizationId\":\"org-1\","
                + "\"subjectId\":\"s-1\",\"channel\":\"MINIAPP\",\"catalogVersionId\":\"v-1\",\"catalogOfferId\":\"of-1\","
                + "\"purchaseConsentId\":\"c-1\",\"amountCents\":100,\"currency\":\"CNY\",\"versionToken\":\"vt-1\","
                + "\"snapshotSha256\":\"sha-1\",\"createdAt\":\"2026-11-30T00:00:00Z\"}";
        String claimShape = "{\"reason\":\"CLAIM_APPROVED\",\"outcome\":\"APPROVED\",\"riskEvaluation\":\"LOW\"}";
        String consentShape = "{\"consentId\":\"c-1\",\"subjectId\":\"s-1\",\"accountId\":\"a-1\",\"channel\":\"MINIAPP\","
                + "\"purpose\":\"PURCHASE\",\"eventId\":\"e-1\",\"policyCode\":\"pc-1\",\"policyVersion\":1,"
                + "\"promptVersion\":\"pv-1\",\"action\":\"ACCEPT\",\"snapshotSha256\":\"sha-1\",\"acceptedAt\":\"2026-11-30T00:00:00Z\"}";
        var rows = List.of(
                snapshotRow(1, "[{\"status\":\"SUSPENDED\"}]", null),
                snapshotRow(2, null, orderShape),
                snapshotRow(3, null, claimShape),
                snapshotRow(4, null, consentShape),
                snapshotRow(5, null, "{\"enc\":\"v1.aaa.bbb\"}"),
                snapshotRow(6, "{\"status\":123}", "{\"revision\":\"2\"}"),
                snapshotRow(7, "{\"reasonCode\":null}", "{\"status\":\"REVOKED\",\"revision\":2,\"reasonCode\":null}"),
                snapshotRow(8, "{\"status\":\"ACTIVE\",\"detail\":{\"enc\":\"v1.ccc.ddd\"}}", "{\"revision\":2,\"reasonCode\":\"X\",\"extra\":{\"enc\":\"v1.eee.fff\"}}"),
                snapshotRow(9, null, null),
                snapshotRow(10, "{\"status\":\"ACTIVE\",\"revision\":2,\"reasonCode\":\"X\"}", "{}"));
        keyset(graph, rows);
        var page = graph.service.list(graph.caller, raw(Map.of("limit", List.of("10"))), nextTrace());
        assertThat(page.items()).hasSize(10);
        for (int index : List.of(0, 1, 2, 3, 4, 5, 6, 8)) {
            var item = page.items().get(index);
            assertThat(item.beforeSnapshot()).as("row " + index).isNull();
            if (index != 8) assertThat(item.afterSnapshot()).as("row " + index).isNull();
        }
        assertThat(page.items().get(8).afterSnapshot()).isNull();
        var redacted = page.items().get(7);
        assertThat(redacted.beforeSnapshot().status()).isEqualTo("ACTIVE");
        assertThat(redacted.beforeSnapshot().revision()).isNull();
        assertThat(redacted.afterSnapshot().revision()).isEqualTo(2);
        assertThat(redacted.afterSnapshot().reasonCode()).isEqualTo("X");
        var valid = page.items().get(9);
        assertThat(valid.beforeSnapshot().status()).isEqualTo("ACTIVE");
        assertThat(valid.beforeSnapshot().revision()).isEqualTo(2);
        assertThat(valid.beforeSnapshot().reasonCode()).isEqualTo("X");
        assertThat(valid.afterSnapshot()).isNull();
        String serialized = JsonMapper.builder().disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS).build().writeValueAsString(page);
        assertThat(serialized).doesNotContain("orderId", "orderNo", "riskEvaluation", "consentId", "enc", "v1.aaa.bbb",
                "v1.ccc.ddd", "v1.eee.fff", "SUSPENDED", "CLAIM_APPROVED", "versionToken", "snapshotSha256", "REVOKED");
    }
    @Test void snapshotRevisionIsBoundedToIntegerDomainAndOutOfRangeProjectsNull() throws Exception {
        var graph = new OperationsAuditReadTestProviders();
        var rows = List.of(
                snapshotRow(1, "{\"revision\":5000000000}", "{\"revision\":-1}"),
                snapshotRow(2, "{\"revision\":2147483648}", "{\"revision\":1.5}"),
                snapshotRow(3, "{\"revision\":18446744073709551616}", "{\"revision\":2147483647}"),
                snapshotRow(4, "{\"revision\":0}", null));
        keyset(graph, rows);
        var page = graph.service.list(graph.caller, raw(Map.of("limit", List.of("4"))), nextTrace());
        assertThat(page.items()).hasSize(4);
        assertThat(page.items().get(0).beforeSnapshot()).isNull();
        assertThat(page.items().get(0).afterSnapshot()).isNull();
        assertThat(page.items().get(1).beforeSnapshot()).isNull();
        assertThat(page.items().get(1).afterSnapshot()).isNull();
        assertThat(page.items().get(2).beforeSnapshot()).isNull();
        assertThat(page.items().get(2).afterSnapshot().revision()).isEqualTo(2147483647);
        assertThat(page.items().get(3).beforeSnapshot().revision()).isZero();
        assertThat(page.items().get(3).afterSnapshot()).isNull();
        String serialized = JsonMapper.builder().disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS).build().writeValueAsString(page);
        assertThat(serialized).doesNotContain("705032704", "5000000000", "2147483648", "18446744073709551616");
        assertThat(serialized).contains("2147483647");
    }
}
