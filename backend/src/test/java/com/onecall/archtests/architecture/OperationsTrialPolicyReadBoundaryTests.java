package com.onecall.archtests.architecture;

import static org.assertj.core.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class OperationsTrialPolicyReadBoundaryTests {
    private static final Path BACKEND = backendRoot();
    private static final Path MAIN = BACKEND.resolve("src/main/java/com/onecall/core");
    private static final List<String> PRODUCTION = List.of(
            "operations_iam/subjectread/OperationsTrialPolicyReadService.java",
            "operations_iam/subjectread/OperationsTrialPolicyReadPorts.java",
            "operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadRequest.java",
            "operations_iam/internal/trialpolicyread/OperationsTrialPolicyCursorCodec.java",
            "operations_iam/internal/trialpolicyread/DefaultOperationsTrialPolicyReadService.java",
            "operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadConfiguration.java",
            "operations_iam/internal/web/OperationsTrialPolicyReadController.java",
            "entitlement_metering/internal/operationsread/JooqOperationsTrialPolicyReader.java");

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
            assertThat(files.filter(path -> path.getFileName().toString().matches(".*OperationsTrialPolicy.*\\.java"))
                    .map(path -> MAIN.relativize(path).toString().replace('\\', '/')).toList()).containsExactlyInAnyOrderElementsOf(java.util.stream.Stream.concat(PRODUCTION.stream(), java.util.stream.Stream.of("operations_iam/trialpolicycommand/OperationsTrialPolicyCommand.java", "operations_iam/internal/web/OperationsTrialPolicyWriteController.java", "entitlement_metering/internal/operationspolicy/DefaultOperationsTrialPolicyCommand.java")).toList());
        }
        for (String path : PRODUCTION) {
            String text = source(path);
            assertThat(text).as(path).doesNotContain("INSERT ", "UPDATE ", "DELETE ", "FOR UPDATE", "FOR SHARE", "SELECT *", "OFFSET",
                    "pg_advisory", "audit_fact", "outbox_event", "java.net", "new Hikari", "snapshot", "published_by_employee_id",
                    "trial_grant", "entitlement_grant", "entitlement_balance", "payment_order");
            if (path.startsWith("operations_iam/"))
                assertThat(text).as(path).doesNotContain("FROM catalog_order.", "FROM entitlement_metering.",
                        "com.onecall.core.customer_iam", "com.onecall.core.catalog_order", "com.onecall.core.entitlement_metering");
        }
        String reader = source("entitlement_metering/internal/operationsread/JooqOperationsTrialPolicyReader.java");
        assertThat(reader).contains("context.scoped(Role.TRIAL", "FROM entitlement_metering.trial_policy_version",
                "id, campaign_key, version_no, granted_seconds, valid_days, enabled, published_at, revision",
                "ORDER BY version_no DESC, id DESC LIMIT ?", "WHERE (version_no, id) < (CAST(? AS integer), CAST(? AS uuid))")
                .doesNotContain("@Bean", "JOIN", "COUNT(");
        assertThat(source("operations_iam/internal/trialpolicyread/DefaultOperationsTrialPolicyReadService.java"))
                .contains("EMPLOYEE_ROLES = Set.of(\"ADMIN\", \"OPS\")");
        String service = source("operations_iam/internal/trialpolicyread/DefaultOperationsTrialPolicyReadService.java");
        assertThat(service.split(Pattern.quote("budget(deadline)"), -1)).as("seven 5-second budget checkpoints").hasSize(8);
        assertThat(service.split(Pattern.quote("5_000_000_000L"), -1)).hasSize(2);
        assertThat(service.split(Pattern.quote("OperationsTrialPolicyReadRequest.emptyFilterDigest()"), -1)).hasSize(3);
        assertThat(service).doesNotContain("EMPTY_FILTER_DIGEST");
        assertThat(source("operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadRequest.java"))
                .contains("private static final byte[] EMPTY_FILTER_DIGEST", "public static byte[] emptyFilterDigest() { return EMPTY_FILTER_DIGEST.clone(); }")
                .doesNotContain("public static final byte[]");
    }
    @Test void namedInterfacePortAndExactResponseRecordsAreFrozen() {
        assertThat(methodNames(com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.PolicyReader.class))
                .containsExactly("fetchPolicies");
        assertThat(components(com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService.TrialPolicySummary.class))
                .containsExactly("policyVersionId", "campaignKey", "versionNo", "grantedSeconds", "validDays", "enabled", "publishedAt", "revision");
        assertThat(components(com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService.TrialPolicyPage.class))
                .containsExactly("items", "nextCursor", "hasMore");
        assertThat(components(com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService.RawListRequest.class))
                .containsExactly("query", "accept");
        assertThat(components(com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.Anchor.class))
                .containsExactly("versionNo", "policyVersionId");
        assertThat(components(com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.PolicyFacts.class))
                .containsExactly("policyVersionId", "campaignKey", "versionNo", "grantedSeconds", "validDays", "enabled", "publishedAt", "revision");
    }
    @Test void trialPolicyAdmissionIsExactGetOnlyAndErrorBranchRemainsFrozen() throws Exception {
        String operations = source("operations_iam/internal/web/OperationsBoundaryFilter.java");
        String customer = source("customer_iam/internal/web/CustomerBoundaryFilter.java");
        assertThat(operations.split(Pattern.quote("|| \"/api/v1/operations/trial-policies\".equals(path)"), -1)).hasSize(2);
        assertThat(customer.split(Pattern.quote("|| \"/api/v1/operations/trial-policies\".equals(operationsPath)"), -1)).hasSize(2);
        assertThat(operations).contains("trial-policies/[^/;%]+/(publications|disables)", "trial-policies/[^/;%]+/draft");
        assertThat(customer).contains("trial-policies/[^/;%]+/(publications|disables)", "trial-policies/[^/;%]+/draft");
        String error = operations.substring(operations.indexOf("if (request.getDispatcherType() == DispatcherType.ERROR)"),
                operations.indexOf("UUID trace = UUID.randomUUID();"));
        assertThat(error).as("ERROR branch never mentions trial-policies (byte-frozen, R1)").doesNotContain("trial-policies");
        assertThat(operations).contains("authenticator.authenticate(request.getHeaders(\"Authorization\"))");
    }
    @Test void frozenOpenApiPropertiesRequiredSetsAndMigrationsRemainExact() throws Exception {
        String openapi = Files.readString(BACKEND.getParent().resolve("api/openapi/onecall-v1.openapi.yaml")).replace("\r\n", "\n");
        for (var entry : Map.of(
                "TrialPolicySummary", com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService.TrialPolicySummary.class,
                "TrialPolicyPage", com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService.TrialPolicyPage.class).entrySet()) {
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
            if (entry.getKey().equals("TrialPolicySummary")) {
                assertThat(recordComponents).hasSize(8);
                assertThat(required).hasSize(7).doesNotContain("publishedAt");
            } else {
                assertThat(required).containsExactlyInAnyOrderElementsOf(recordComponents);
            }
        }
        new CustomerCatalogOfferReadAclBoundaryTests().frozenContractsAndV001ThroughV018RemainByteIdentical();
        CustomerCatalogOfferReadAclBoundaryTests.currentMigrationProof();
    }
    @Test void localTimestampValidationDoesNotReusePa43InstantTruth() throws Exception {
        String service = source("operations_iam/internal/trialpolicyread/DefaultOperationsTrialPolicyReadService.java");
        assertThat(service).doesNotContain("OperationsOrderReadPorts", "validInstant");
        assertThat(service).contains("getNano() % 1000 == 0", "0001-01-01T00:00:00Z", "9999-12-31T23:59:59.999999Z");
        for (String path : PRODUCTION)
            assertThat(source(path)).as(path).doesNotContain("OperationsOrderReadPorts.validInstant");
    }
    @Test void noNewModuleEdgeResourceOrConfiguration() throws Exception {
        var modules = org.springframework.modulith.core.ApplicationModules.of(com.onecall.core.OneCallApplication.class);
        modules.verify();
        int count = modules.stream().mapToInt(module -> (int) module.getDirectDependencies(modules).uniqueModules().count()).sum();
        assertThat(count).as("PA45 adds exactly one operations_audit -> operations_iam edge").isEqualTo(18);
        assertThat(source("entitlement_metering/package-info.java")).contains("operations_iam::operations-subject-read");
        assertThat(source("operations_iam/subjectread/package-info.java")).contains("operations-subject-read");
        try (var resources = Files.walk(BACKEND.resolve("src/main/resources"))) {
            assertThat(resources.filter(Files::isRegularFile).count()).isEqualTo(26);
        }
        String configuration = source("operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadConfiguration.java");
        assertThat(configuration).contains("operationsSubjectReadTransactionTemplate", "operationsSubjectReadDsl", "operationsSubjectReadContext",
                "@Profile(\"persistence\")", "@ConditionalOnProperty", "@Lazy")
                .doesNotContain("new Hikari", "DataSourceTransactionManager", "operationsSubjectReadDataSource");
    }
}
