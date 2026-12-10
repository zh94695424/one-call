package com.onecall.archtests.architecture;

import static org.assertj.core.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import org.junit.jupiter.api.Test;

public class OperationsTrialPolicyWriteBoundaryTests {
    private static final String MARKER="<!-- PA49 CURRENT OVERLAY -->";
    private static final Map<String,String> SUFFIX=Map.of("14-production-data-model-and-flyway-schema-spec.md","6905e3a8d7ef799f5a2805ba00b4f64e9a650eac69802f9b00cf754e8213645c","15-production-openapi-surface-spec.md","c0809a3aa6f96f7d09f688909e273372911bd7e65769156bb297140dac91d4b6");
    private static final Map<String,String> PREFIX=Map.of("14-production-data-model-and-flyway-schema-spec.md","b38304559c964ef157ebf0e3133759df8fb5c0364af8cd2f2739708b48e0a18f","15-production-openapi-surface-spec.md","0b3b996e3e4a4acc3cb38211290be5ae874d66e7c63d670958b8bc23f67b9b02");
    private static final String METADATA="""
        promptVersion:
          type: string
          minLength: 1
          maxLength: 64
          pattern: '^(?![\\s\\S]*\\u0000)(?![\\u0009-\\u000D\\u001C-\\u0020\\u1680\\u2000-\\u2006\\u2008-\\u200A\\u2028\\u2029\\u205F\\u3000]*$)[\\s\\S]+$'
        contentSha256:
          type: string
          minLength: 64
          maxLength: 64
          pattern: '^[0-9a-f]{64}$'
""";
    public static String sha(byte[] bytes) { try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); } catch(java.security.NoSuchAlgorithmException failure) { throw new IllegalStateException(failure); } }
    public static byte[] historicalBytes(Path path,byte[] bytes) {
        bytes = CustomerOutboundCallTaskBoundaryTests.prePa50Source(path, bytes);
        String name=path.getFileName().toString(); String text=new String(bytes,StandardCharsets.UTF_8); String lf=text.replace("\r\n","\n");
        if(SUFFIX.containsKey(name)) {
            int offset=text.indexOf(MARKER); assertThat(offset).as(name).isPositive(); assertThat(text.lastIndexOf(MARKER)).isEqualTo(offset);
            String prefix=text.substring(0,offset),suffix=text.substring(offset);
            assertThat(sha(suffix.replace("\r\n","\n").getBytes(StandardCharsets.UTF_8))).as(name+" current suffix").isEqualTo(SUFFIX.get(name));
            assertThat(sha(prefix.replace("\r\n","\n").getBytes(StandardCharsets.UTF_8))).as(name+" historical prefix").isEqualTo(PREFIX.get(name));
            return prefix.getBytes(StandardCharsets.UTF_8);
        }
        if(!name.equals("onecall-v1.openapi.yaml")) return bytes;
        assertThat(sha(bytes)).isIn("d89f14bad0f98b73835d47562c38a19a175a2c7aeb61bfaf9b2bd73a3b1194a1","3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f");
        assertThat(sha(lf.getBytes(StandardCharsets.UTF_8))).isEqualTo("3bf14789e725f4be18014d805c69d0cb808f47bda4c6b1db8c80068d63e04c0f");
        String inverse=lf;
        for(String identity:List.of("versionNo","expectedRevision")) {
            String required="      required: ["+identity+", grantedSeconds, validDays, promptVersion, contentSha256]";
            assertThat(inverse.indexOf(required)).isPositive().isEqualTo(inverse.lastIndexOf(required));
            inverse=inverse.replace(required,"      required: ["+identity+", grantedSeconds, validDays]");
        }
        assertThat(inverse.split(java.util.regex.Pattern.quote(METADATA),-1)).hasSize(3);
        inverse=inverse.replace(METADATA,"");
        assertThat(sha(inverse.getBytes(StandardCharsets.UTF_8))).isEqualTo("ce8de66d9bbc3c3e2fbbc6469f146e6d7e9b58223d3fd7c2187e95c26a6e7e30");
        byte[] historical=(text.contains("\r\n")?inverse.replace("\n","\r\n"):inverse).getBytes(StandardCharsets.UTF_8);
        assertThat(sha(historical)).isIn("0ef64251846ce6f23e136bdcaa39e45a6cc9d54d5f86470b8589d8d14fc94c68","ce8de66d9bbc3c3e2fbbc6469f146e6d7e9b58223d3fd7c2187e95c26a6e7e30");
        return historical;
    }
    public static boolean isNewProductionPath(Path path) {
        String name=path.toString().replace('\\','/');
        return CustomerOutboundCallTaskBoundaryTests.isNewProductionPath(path) || NEW_PRODUCTION.stream().anyMatch(name::endsWith);
    }
    public static byte[] prePa49Source(Path path,byte[] bytes) {
        bytes = CustomerOutboundCallTaskBoundaryTests.prePa50Source(path, bytes);
        String name=path.getFileName().toString();String text=new String(bytes,StandardCharsets.UTF_8).replace("\r\n","\n");
        if (name.equals("package-info.java") && !path.toString().replace('\\','/').endsWith("entitlement_metering/package-info.java")) return bytes;
        if(!PRE_PA49.containsKey(name))return bytes;
        assertThat(sha(text.getBytes(StandardCharsets.UTF_8))).isEqualTo(PRE_PA49_HASH.get(name));
        for(String[] change:PRE_PA49.get(name)) {assertThat(text.indexOf(change[0])).isNotNegative().isEqualTo(text.lastIndexOf(change[0]));text=text.replace(change[0],change[1]);}
        return text.getBytes(StandardCharsets.UTF_8);
    }
    private static final Set<String> NEW_PRODUCTION=Set.of("src/main/java/com/onecall/core/operations_iam/trialpolicycommand/package-info.java","src/main/java/com/onecall/core/operations_iam/trialpolicycommand/OperationsTrialPolicyCommand.java","src/main/java/com/onecall/core/operations_iam/internal/web/OperationsTrialPolicyWriteController.java","src/main/java/com/onecall/core/operations_iam/internal/web/TrialPolicyWriteRequestBinder.java","src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/TrialPolicyWriteConfiguration.java","src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/DefaultOperationsTrialPolicyCommand.java","src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/TrialPolicyWriteRepository.java","src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/JooqTrialPolicyWriteRepository.java","src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/TrialPolicyWriteSemantics.java");
    private static final Map<String,String> PRE_PA49_HASH=Map.of("CustomerBoundaryFilter.java","005602ad536ca8c086c1393fd8c3ef3a2df8fa3327b36d92d27ab0c74dbba592","package-info.java","8ce9396056d01d6039d414ce666629f3de684e83bd109546dabcfcec057759f2","OperationsBoundaryFilter.java","5c2adb3ce8b00ee9004b523dce95d443bdd92583f58e13586c0e573c81c2bc3e","OperationsProblemWriter.java","2a1609c96707d1a8be0cb6d11aae8a04df29868163c73964298b3571e5b01256");
    private static final Map<String,List<String[]>> PRE_PA49=Map.ofEntries(
        Map.entry("CustomerBoundaryFilter.java",List.<String[]>of(new String[]{"        HttpServletResponse response = (HttpServletResponse) outgoing;\n        String operationsPath = request.getServletPath();\n        if (operationsPath != null && (\"POST\".equals(request.getMethod())\n                && (\"/api/v1/operations/trial-policies\".equals(operationsPath)\n                || operationsPath.matches(\"/api/v1/operations/trial-policies/[^/;%]+/(publications|disables)\"))\n                || \"PUT\".equals(request.getMethod()) && operationsPath.matches(\"/api/v1/operations/trial-policies/[^/;%]+/draft\"))\n                && (request.getContextPath() + operationsPath).equals(request.getRequestURI())) {\n            chain.doFilter(incoming, outgoing);\n            return;\n        }\n        if (operationsPath != null && (\"POST\".equals(request.getMethod()) && \"/api/v1/operations/catalog/versions\".equals(operationsPath)\n                || \"PUT\".equals(request.getMethod()) && operationsPath.matches(\"/api/v1/operations/catalog/versions/[^/;%]+/draft\"))\n","        HttpServletResponse response = (HttpServletResponse) outgoing;\n        String operationsPath = request.getServletPath();\n        if (operationsPath != null && (\"POST\".equals(request.getMethod()) && \"/api/v1/operations/catalog/versions\".equals(operationsPath)\n                || \"PUT\".equals(request.getMethod()) && operationsPath.matches(\"/api/v1/operations/catalog/versions/[^/;%]+/draft\"))\n"})),
        Map.entry("package-info.java",List.<String[]>of(new String[]{"@org.springframework.modulith.ApplicationModule(allowedDependencies = {\"catalog_order\", \"subject_number\", \"operations_iam::operations-subject-read\", \"operations_iam::operations-trial-policy-command\", \"operations_iam::employee-authority-read\"})\npackage com.onecall.core.entitlement_metering;\n","@org.springframework.modulith.ApplicationModule(allowedDependencies = {\"catalog_order\", \"subject_number\", \"operations_iam::operations-subject-read\"})\npackage com.onecall.core.entitlement_metering;\n"})),
        Map.entry("OperationsBoundaryFilter.java",List.<String[]>of(new String[]{"                || \"PUT\".equals(request.getMethod()) && path.matches(\"/api/v1/operations/catalog/versions/[^/;%]+/draft\"))\n                && (request.getContextPath() + path).equals(request.getRequestURI());\n        boolean trialPolicy = path != null && (\"POST\".equals(request.getMethod())\n                && (\"/api/v1/operations/trial-policies\".equals(path)\n                || path.matches(\"/api/v1/operations/trial-policies/[^/;%]+/(publications|disables)\"))\n                || \"PUT\".equals(request.getMethod()) && path.matches(\"/api/v1/operations/trial-policies/[^/;%]+/draft\"));\n        boolean auditRead = read && \"/api/v1/operations/audit\".equals(path);\n        if (!(read || subject || catalog || draft || trialPolicy)\n                || !(request.getContextPath() + path).equals(request.getRequestURI())) {\n            problems.write(response, Code.NOT_FOUND, trace); return;\n","                || \"PUT\".equals(request.getMethod()) && path.matches(\"/api/v1/operations/catalog/versions/[^/;%]+/draft\"))\n                && (request.getContextPath() + path).equals(request.getRequestURI());\n        boolean auditRead = read && \"/api/v1/operations/audit\".equals(path);\n        if (!(read || subject || catalog || draft)\n                || !(request.getContextPath() + path).equals(request.getRequestURI())) {\n            problems.write(response, Code.NOT_FOUND, trace); return;\n"})),
        Map.entry("OperationsProblemWriter.java",List.<String[]>of(new String[]{"        response.setContentLength(body.length); response.getOutputStream().write(body);\n    }\n    public void write(HttpServletResponse response, com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.Code code, UUID traceId) throws IOException {\n        if (response.isCommitted()) return;\n        int status = switch (code) {\n            case UNAUTHENTICATED -> 401; case FORBIDDEN -> 403; case NOT_FOUND -> 404;\n            case TRIAL_POLICY_STALE_VIEW, TRIAL_POLICY_PUBLICATION_CONFLICT, TRIAL_POLICY_DRAFT_CONFLICT, TRIAL_POLICY_DRAFT_STALE_VIEW -> 409;\n            case VALIDATION_FAILED -> 422; case RATE_LIMITED -> 429; case SERVICE_UNAVAILABLE -> 503; case INTERNAL -> 500;\n        };\n        String title = switch (code) {\n            case UNAUTHENTICATED -> \"Authentication required\"; case FORBIDDEN -> \"Access denied\"; case NOT_FOUND -> \"Not found\";\n            case TRIAL_POLICY_STALE_VIEW -> \"Trial policy stale view\"; case TRIAL_POLICY_PUBLICATION_CONFLICT -> \"Trial policy publication conflict\";\n            case TRIAL_POLICY_DRAFT_CONFLICT -> \"Trial policy draft conflict\"; case TRIAL_POLICY_DRAFT_STALE_VIEW -> \"Trial policy draft stale view\";\n            case VALIDATION_FAILED -> \"Request validation failed\"; case RATE_LIMITED -> \"Too many requests\";\n            case SERVICE_UNAVAILABLE -> \"Service unavailable\"; case INTERNAL -> \"Internal error\";\n        };\n        response.reset(); headers(response); response.setStatus(status); response.setContentType(\"application/problem+json\");\n        if (status == 401) response.setHeader(\"WWW-Authenticate\", \"Bearer\");\n        byte[] body = mapper.writeValueAsBytes(new Problem(\"about:blank\", title, status, code.name(), traceId.toString()));\n        response.setContentLength(body.length); response.getOutputStream().write(body);\n    }\n}\n","        response.setContentLength(body.length); response.getOutputStream().write(body);\n    }\n}\n"})));
    private String source(String file) throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core").resolve(file)); }
    private String repository() throws Exception { return source("entitlement_metering/internal/operationspolicy/JooqTrialPolicyWriteRepository.java"); }
    @Test void namedCommandInterfaceAndOwnerDependenciesAreExact() throws Exception { assertThat(source("operations_iam/trialpolicycommand/package-info.java")).contains("operations-trial-policy-command"); assertThat(source("entitlement_metering/package-info.java")).contains("operations_iam::operations-trial-policy-command","operations_iam::employee-authority-read"); String command=source("operations_iam/trialpolicycommand/OperationsTrialPolicyCommand.java"); assertThat(command).doesNotContain("org.springframework","org.jooq","java.sql","javax.sql"); assertThat(Arrays.stream(com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.class.getDeclaredMethods()).map(java.lang.reflect.Method::getName)).containsExactlyInAnyOrder("create","replace","publish","disable"); }
    @Test void ownerSqlDoesNotReadForeignAuthorityOrMutateIssuance() throws Exception { assertThat(repository()).doesNotContain("FROM operations_iam.employee", "UPDATE entitlement_metering.trial_grant", "INSERT INTO entitlement_metering.entitlement_grant", "issue_first_trial", "catalog_order.", "sharing.", "ivr."); assertThat(repository()).contains("UPDATE entitlement_metering.trial_policy_version", "INSERT INTO entitlement_metering.trial_policy_version"); }
    @Test void roleWitnessTimeoutAndIamFactHandoffRemainExplicit() throws Exception {
        assertThat(repository()).contains("SET LOCAL ROLE entitlement_metering_role","SET LOCAL ROLE NONE","pg_backend_pid()","txid_current()","connection() != connections.get()","250ms","2000ms","5000ms","audit.append_fact","platform.outbox_append").doesNotContain("SET LOCAL ROLE operations_iam_role","iamRole()");
        String facts=repository().substring(repository().indexOf("private void fact("));
        assertThat(facts).contains("assertIdentity(witnesses.get(), \"entitlement_metering_role\")").doesNotContain("\"operations_iam_role\"");
        assertThat(source("operations_iam/internal/employeeauthority/DefaultEmployeeAuthorityReadPort.java")).contains("SET LOCAL ROLE operations_iam_role","FROM operations_iam.employee_account").doesNotContain("audit.append_fact","platform.outbox_append");
        String command=source("entitlement_metering/internal/operationspolicy/DefaultOperationsTrialPolicyCommand.java");
        assertThat(command.indexOf("repository.lockCampaign(witness)")).isLessThan(command.indexOf("repository.returnToLogin(witness)"));
        assertThat(command).contains("operation.apply(true)","status.setRollbackOnly()");
    }
    @Test void campaignLockUsesOnlyFrozenOwnerNamespace() throws Exception {
        String publication=repository().substring(repository().indexOf("@Override public TrialPolicyState publish("),repository().indexOf("@Override public TrialPolicyState disable("));
        assertThat(publication.indexOf("return state(before, current)")).isLessThan(publication.indexOf("integrity(before)"));
        assertThat(publication.indexOf("integrity(prior)")).isLessThan(publication.indexOf("disableRow(prior, retired)"));
        String disabling=repository().substring(repository().indexOf("@Override public TrialPolicyState disable("),repository().indexOf("private static StoredPolicy disabled("));
        assertThat(disabling.indexOf("return state(before, current)")).isLessThan(disabling.indexOf("integrity(before)"));
        assertThat(disabling.indexOf("integrity(before)")).isLessThan(disabling.indexOf("disableRow(before, after)"));
        assertThat(repository()).contains("pg_advisory_xact_lock(hashtextextended('entitlement_metering.trial_policy:FIRST-TRIAL',0))", "stream(affectedIds).distinct()", " AND id IN (", " ORDER BY id", "ids.isEmpty() ? \"\" : \" FOR UPDATE\"", "policies(existing.id())", "policies(command.policyVersionId(), discoveredCurrent)").doesNotContain("administrator-mutation", "subject_activation", "reservation:","Idempotency", "ORDER BY id FOR UPDATE");
        String guard=Files.readString(Path.of("src/main/resources/db/migration/V022__operations_trial_policy_drafts.sql"));
        assertThat(guard).contains("NEW.enabled IS DISTINCT FROM FALSE", "OLD.enabled IS TRUE AND NEW.revision::bigint IS DISTINCT FROM OLD.revision::bigint + 1", "OLD.enabled IS FALSE AND NEW.revision IS DISTINCT FROM OLD.revision");
    }
    @Test void v022IsMinimalAndPredecessorsRemainIndependentlyPinned() throws Exception { String sql=Files.readString(Path.of("src/main/resources/db/migration/V022__operations_trial_policy_drafts.sql")); assertThat(sql).contains("SECURITY INVOKER","NOT VALID","DROP NOT NULL","UPDATE (granted_seconds, valid_days, snapshot, snapshot_sha256)").doesNotContain("SECURITY DEFINER","CREATE ROLE","GRANT ALL","GRANT OPTION","DELETE FROM","INSERT INTO","VALIDATE CONSTRAINT"); assertThat(Files.list(Path.of("src/main/resources/db/migration")).filter(Files::isRegularFile).count()).isEqualTo(22); }
    @Test void currentOpenApiAndExactInverseRejectEveryAmendmentTamper() throws Exception { Path path=Path.of("../api/openapi/onecall-v1.openapi.yaml"); String text=Files.readString(path).replace("\r\n","\n"); for(String live:List.of(text,text.replace("\n","\r\n"))) assertThat(historicalBytes(path,live.getBytes(StandardCharsets.UTF_8))).isNotEmpty(); for(String bad:List.of(text.replace("promptVersion, contentSha256]", "promptVersion]"),text.replace("maxLength: 64","maxLength: 65"),text.replace("^[0-9a-f]{64}$","^[0-9A-Fa-f]{64}$"),text+"\n",text.replace("promptVersion:\n", "policyCode:\n"),text.replace(METADATA,""),text.replace(METADATA,METADATA+METADATA))) assertThatThrownBy(() -> historicalBytes(path,bad.getBytes(StandardCharsets.UTF_8))).isInstanceOf(AssertionError.class); }
    @Test void documentOverlaysPreserveRawPrefixesAndRejectSuffixOrMarkerTamper() throws Exception { assertThat(SUFFIX).hasSize(2); for(String name:SUFFIX.keySet()) { Path path=Path.of("../docs").resolve(name); String text=Files.readString(path); assertThat(historicalBytes(path,text.getBytes(StandardCharsets.UTF_8))).isNotEmpty(); assertThat(historicalBytes(path,text.replace("\r\n","\n").getBytes(StandardCharsets.UTF_8))).isNotEmpty(); for(String bad:List.of("X"+text,text+"X",text.replace(MARKER,""),text.replace(MARKER,MARKER+MARKER),text.replace("PA49 Current","PA49 Changed").replace("PA49 Effective","PA49 Changed"))) assertThatThrownBy(() -> historicalBytes(path,bad.getBytes(StandardCharsets.UTF_8))).isInstanceOf(AssertionError.class); } }
    @Test void sourceTestPomAndCiCountsEnrollEveryNewClassExactly() throws Exception { try(var files=Files.walk(Path.of("src/main/java"))) { assertThat(files.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(393); } try(var files=Files.walk(Path.of("src/test/java"))) { assertThat(files.filter(path -> path.toString().endsWith(".java")).count()).isEqualTo(274); } String pom=Files.readString(Path.of("pom.xml")); for(String name:List.of("OperationsTrialPolicyDraftSchemaIT","OperationsTrialPolicyWriteLifecycleIT","OperationsTrialPolicyWriteRoleLeastPrivilegeIT")) assertThat(pom.split(java.util.regex.Pattern.quote("<include>**/"+name+".java</include>"),-1)).hasSize(2); assertThat(Files.readString(Path.of("../.github/scripts/ci_validation.py"))).contains("UNIT_CLASSES = 159","UNIT_METHODS = 1409"); }
}
