package com.onecall.archtests.architecture;

import static org.assertj.core.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class OperationsAuditReadBoundaryTests {
    private static final Path BACKEND = backendRoot();
    private static final Path MAIN = BACKEND.resolve("src/main/java/com/onecall/core");
    private static final List<String> PRODUCTION = List.of(
            "operations_iam/subjectread/OperationsAuditReadService.java",
            "operations_iam/subjectread/OperationsAuditReadPorts.java",
            "operations_iam/internal/auditread/OperationsAuditReadRequest.java",
            "operations_iam/internal/auditread/OperationsAuditCursorCodec.java",
            "operations_iam/internal/auditread/DefaultOperationsAuditReadService.java",
            "operations_iam/internal/auditread/OperationsAuditReadConfiguration.java",
            "operations_iam/internal/web/OperationsAuditReadController.java",
            "operations_audit/internal/operationsread/JooqOperationsAuditReader.java",
            "operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppender.java",
            "operations_iam/subjectread/OperationsAuditAccessEventPort.java");

    private static Path backendRoot() {
        for (Path current = Path.of("").toAbsolutePath(); current != null; current = current.getParent()) {
            if (Files.isRegularFile(current.resolve("pom.xml")) && Files.isDirectory(current.resolve("src/main/java/com/onecall/core")))
                return current;
            Path nested = current.resolve("backend");
            if (Files.isRegularFile(nested.resolve("pom.xml")) && Files.isDirectory(nested.resolve("src/main/java/com/onecall/core")))
                return nested;
        }
        throw new IllegalStateException("backend module root not found above " + Path.of("").toAbsolutePath());
    }
    private static String source(String path) throws Exception { return Files.readString(MAIN.resolve(path)); }
    private static List<String> methodNames(Class<?> type) {
        return java.util.Arrays.stream(type.getDeclaredMethods()).map(java.lang.reflect.Method::getName).toList();
    }
    private static List<String> components(Class<?> type) {
        return java.util.Arrays.stream(type.getRecordComponents()).map(java.lang.reflect.RecordComponent::getName).toList();
    }
    @Test void exactProductionAllowlistAndOwnerOnlySqlStayBounded() throws Exception {
        try (var files = Files.walk(MAIN)) {
            assertThat(files.filter(path -> path.getFileName().toString().matches(".*OperationsAudit.*\\.java"))
                    .map(path -> MAIN.relativize(path).toString().replace('\\', '/')).toList()).containsExactlyInAnyOrderElementsOf(PRODUCTION);
        }
        for (String path : PRODUCTION) {
            String text = source(path);
            assertThat(text).as(path).doesNotContain("INSERT ", "UPDATE ", "DELETE ", "FOR UPDATE", "FOR SHARE", "SELECT *", "OFFSET",
                    "pg_advisory", "outbox_event", "java.net", "new Hikari", "request_id", "append_fact",
                    "trial_policy_version", "entitlement_grant", "payment_order");
            if (path.startsWith("operations_iam/"))
                assertThat(text).as(path).doesNotContain("FROM audit.", "FROM catalog_order.", "FROM entitlement_metering.",
                        "com.onecall.core.customer_iam", "com.onecall.core.catalog_order", "com.onecall.core.entitlement_metering",
                        "com.onecall.core.operations_audit");
        }
        String reader = source("operations_audit/internal/operationsread/JooqOperationsAuditReader.java");
        assertThat(reader).contains("context.scoped(Role.AUDIT", "FROM audit.audit_fact",
                "id, occurred_at, actor_type, actor_id, action_code, object_type, object_id, ",
                "before_snapshot::text AS before_snapshot", "after_snapshot::text AS after_snapshot",
                "ORDER BY occurred_at DESC, id DESC LIMIT ?", "WHERE (occurred_at, id) < (CAST(? AS timestamptz), CAST(? AS uuid))")
                .doesNotContain("@Bean", "JOIN", "COUNT(");
        String service = source("operations_iam/internal/auditread/DefaultOperationsAuditReadService.java");
        assertThat(service).contains("EMPLOYEE_ROLES = Set.of(\"ADMIN\", \"OPS\")", "canConvertToInt()");
        assertThat(service.split(Pattern.quote("budget(deadline)"), -1)).as("eight 5-second budget checkpoints").hasSize(9);
        assertThat(service.split(Pattern.quote("5_000_000_000L"), -1)).hasSize(2);
        assertThat(service.split(Pattern.quote("OperationsAuditReadRequest.emptyFilterDigest()"), -1)).hasSize(3);
        assertThat(service).doesNotContain("EMPTY_FILTER_DIGEST");
        assertThat(source("operations_iam/internal/auditread/OperationsAuditReadRequest.java"))
                .contains("private static final byte[] EMPTY_FILTER_DIGEST", "public static byte[] emptyFilterDigest() { return EMPTY_FILTER_DIGEST.clone(); }")
                .doesNotContain("public static final byte[]");
    }
    @Test void namedInterfacePortAndExactResponseRecordsAreFrozen() {
        assertThat(methodNames(com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.AuditReader.class))
                .containsExactly("fetchFacts");
        assertThat(com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.ContractRejectionException.class.getSuperclass())
                .isEqualTo(IllegalArgumentException.class);
        assertThat(com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.ContractRejectionException.class.getDeclaringClass())
                .isEqualTo(com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.class);
        assertThat(components(com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.Anchor.class))
                .containsExactly("occurredAt", "auditId");
        assertThat(components(com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.AuditFacts.class))
                .containsExactly("auditId", "occurredAt", "actorType", "actorId", "actionCode", "objectType", "objectId",
                        "reasonCode", "beforeSnapshot", "afterSnapshot", "traceId");
        assertThat(components(com.onecall.core.operations_iam.subjectread.OperationsAuditReadService.RedactedAuditSnapshot.class))
                .containsExactly("status", "revision", "reasonCode");
        assertThat(components(com.onecall.core.operations_iam.subjectread.OperationsAuditReadService.AuditFact.class))
                .containsExactly("auditId", "occurredAt", "actorType", "actorId", "actionCode", "objectType", "objectId",
                        "reasonCode", "beforeSnapshot", "afterSnapshot", "traceId");
        assertThat(components(com.onecall.core.operations_iam.subjectread.OperationsAuditReadService.AuditFactPage.class))
                .containsExactly("items", "nextCursor", "hasMore");
        assertThat(components(com.onecall.core.operations_iam.subjectread.OperationsAuditReadService.RawListRequest.class))
                .containsExactly("query", "accept");
        assertThat(java.util.Arrays.stream(com.onecall.core.operations_iam.subjectread.OperationsAuditReadService.class.getDeclaredClasses())
                .filter(type -> type.isEnum() || type.getSimpleName().equals("Failure")).toList()).isEmpty();
        assertThat(com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code.values())
                .contains(com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code.CURSOR_FILTER_MISMATCH);
        assertThat(new com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Failure(
                com.onecall.core.operations_iam.subjectread.OperationsSubjectReadService.Code.INTERNAL)).isInstanceOf(RuntimeException.class);
    }
    @Test void auditAdmissionIsExactGetOnlyAndErrorBranchRemainsFrozen() throws Exception {
        String operations = source("operations_iam/internal/web/OperationsBoundaryFilter.java");
        String customer = source("customer_iam/internal/web/CustomerBoundaryFilter.java");
        assertThat(operations.split(Pattern.quote("|| \"/api/v1/operations/audit\".equals(path)"), -1)).hasSize(2);
        assertThat(customer.split(Pattern.quote("|| \"/api/v1/operations/audit\".equals(operationsPath)"), -1)).hasSize(2);
        assertThat(operations).doesNotContain("audit/[^/;%]+", "operations/audit/");
        assertThat(customer).doesNotContain("audit/[^/;%]+", "operations/audit/");
        String error = operations.substring(operations.indexOf("if (request.getDispatcherType() == DispatcherType.ERROR)"),
                operations.indexOf("UUID trace = UUID.randomUUID();"));
        assertThat(error).as("ERROR branch never mentions audit (byte-frozen, R1)").doesNotContain("audit");
        assertThat(operations).contains("authenticator.authenticate(request.getHeaders(\"Authorization\"))");
    }
    @Test void frozenOpenApiPropertiesRequiredSetsAndMigrationsRemainExact() throws Exception {
        String openapi = Files.readString(BACKEND.getParent().resolve("api/openapi/onecall-v1.openapi.yaml")).replace("\r\n", "\n");
        for (var entry : Map.of(
                "RedactedAuditSnapshot", com.onecall.core.operations_iam.subjectread.OperationsAuditReadService.RedactedAuditSnapshot.class,
                "AuditFact", com.onecall.core.operations_iam.subjectread.OperationsAuditReadService.AuditFact.class,
                "AuditFactPage", com.onecall.core.operations_iam.subjectread.OperationsAuditReadService.AuditFactPage.class).entrySet()) {
            int start = openapi.indexOf("    " + entry.getKey() + ":");
            assertThat(start).isGreaterThan(0);
            var tail = openapi.substring(start);
            var next = Pattern.compile("(?m)^    \\w+:").matcher(tail);
            assertThat(next.find()).isTrue();
            int end = next.find() ? next.start() : tail.length();
            String schema = tail.substring(0, end);
            var properties = Pattern.compile("(?m)^        (\\w+):$").matcher(schema).results().map(match -> match.group(1)).toList();
            var inlineRequired = Pattern.compile("(?m)^      required: \\[([^\\]]+)\\]$").matcher(schema);
            var required = inlineRequired.find()
                    ? java.util.Arrays.stream(inlineRequired.group(1).split(",")).map(String::trim).toList()
                    : Pattern.compile("(?m)^        - (\\w+)$").matcher(schema).results().map(match -> match.group(1)).toList();
            var recordComponents = components(entry.getValue());
            assertThat(recordComponents).containsExactlyInAnyOrderElementsOf(properties);
            assertThat(required).doesNotHaveDuplicates().isSubsetOf(recordComponents);
            switch (entry.getKey()) {
                case "RedactedAuditSnapshot" -> {
                    assertThat(recordComponents).hasSize(3);
                    assertThat(required).isEmpty();
                    assertThat(schema).contains("minProperties: 1", "additionalProperties: false");
                }
                case "AuditFact" -> {
                    assertThat(recordComponents).hasSize(11);
                    assertThat(required).hasSize(9).doesNotContain("beforeSnapshot", "afterSnapshot");
                }
                default -> assertThat(required).containsExactlyInAnyOrderElementsOf(recordComponents);
            }
        }
        new CustomerCatalogOfferReadAclBoundaryTests().frozenContractsAndV001ThroughV018RemainByteIdentical();
        CustomerCatalogOfferReadAclBoundaryTests.currentMigrationProof();
    }
    @Test void localTimestampValidationDoesNotReusePa43InstantTruth() throws Exception {
        String service = source("operations_iam/internal/auditread/DefaultOperationsAuditReadService.java");
        assertThat(service).doesNotContain("OperationsOrderReadPorts", "validInstant");
        assertThat(service).contains("getNano() % 1000 == 0", "0001-01-01T00:00:00Z", "9999-12-31T23:59:59.999999Z");
        for (String path : PRODUCTION)
            assertThat(source(path)).as(path).doesNotContain("OperationsOrderReadPorts.validInstant");
    }
    @Test void auditOwnerEdgeAndReusedResourcesAreExact() throws Exception {
        var modules = org.springframework.modulith.core.ApplicationModules.of(com.onecall.core.OneCallApplication.class);
        modules.verify();
        int count = modules.stream().mapToInt(module -> (int) module.getDirectDependencies(modules).uniqueModules().count()).sum();
        assertThat(count).as("exactly one new operations_audit -> operations_iam edge").isEqualTo(15);
        var audit = modules.getModuleByName("operations_audit").orElseThrow();
        assertThat(audit.getDirectDependencies(modules).uniqueModules()
                .map(module -> module.getIdentifier().toString()).toList()).containsExactly("operations_iam");
        assertThat(source("operations_audit/package-info.java")).contains("operations_iam::operations-subject-read");
        assertThat(source("operations_iam/subjectread/package-info.java")).contains("operations-subject-read");
        try (var resources = Files.walk(BACKEND.resolve("src/main/resources"))) {
            assertThat(resources.filter(Files::isRegularFile).count()).isEqualTo(24);
        }
        String configuration = source("operations_iam/internal/auditread/OperationsAuditReadConfiguration.java");
        assertThat(configuration).contains("operationsSubjectReadTransactionTemplate", "operationsSubjectReadDsl", "operationsSubjectReadContext",
                "@Profile(\"persistence\")", "@ConditionalOnProperty", "@Lazy")
                .doesNotContain("new Hikari", "DataSourceTransactionManager", "operationsSubjectReadDataSource");
        assertThat(source("operations_audit/internal/operationsread/JooqOperationsAuditReader.java"))
                .contains("@Qualifier(\"operationsSubjectReadDsl\")", "@Qualifier(\"operationsSubjectReadContext\")");
    }
}
