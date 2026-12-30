package com.onecall.archtests.architecture;

import static org.assertj.core.api.Assertions.*;
import com.onecall.core.OneCallApplication;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

public class CustomerOutboundCallTaskBoundaryTests {
    private record Inverse(String currentHash, String originalHash, List<String[]> changes) { }
    private static final Set<String> NEW_PRODUCTION = Set.of("src/main/java/com/onecall/core/customer_iam/internal/application/CustomerOutboundCallTaskApplicationService.java","src/main/java/com/onecall/core/customer_iam/internal/web/CustomerOutboundCallTasksController.java","src/main/java/com/onecall/core/customer_iam/internal/web/CustomerOutboundCallTaskJsonBinder.java","src/main/java/com/onecall/core/customer_iam/internal/web/CustomerOutboundCallTaskDtos.java","src/main/java/com/onecall/core/ivr/customeroutboundtask/package-info.java","src/main/java/com/onecall/core/ivr/customeroutboundtask/CustomerOutboundCallTaskService.java","src/main/java/com/onecall/core/ivr/customeroutboundtask/OutboundCallTaskException.java","src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/DefaultCustomerOutboundCallTaskService.java","src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundCallTaskRepository.java","src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/JooqOutboundCallTaskRepository.java","src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundCallTaskSemantics.java","src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundTaskPhoneCipher.java","src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundTaskProviderResult.java","src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundTaskUnavailableProviders.java","src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundTaskPersistenceProperties.java","src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundTaskPersistenceConfiguration.java","src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/OutboundTaskDisplaySettings.java","src/main/java/com/onecall/core/subject_number/outboundtaskdisplay/package-info.java","src/main/java/com/onecall/core/subject_number/outboundtaskdisplay/OutboundTaskBindingDisplay.java","src/main/java/com/onecall/core/subject_number/internal/outboundtaskdisplay/DefaultOutboundTaskBindingDisplay.java","src/main/java/com/onecall/core/subject_number/internal/outboundtaskdisplay/OutboundTaskBindingDisplayConfiguration.java","src/main/java/com/onecall/core/activation_consent/outboundtasklock/package-info.java","src/main/java/com/onecall/core/activation_consent/outboundtasklock/OutboundTaskActivationLock.java","src/main/java/com/onecall/core/activation_consent/internal/outboundtasklock/DefaultOutboundTaskActivationLock.java","src/main/java/com/onecall/core/activation_consent/internal/outboundtasklock/OutboundTaskActivationLockConfiguration.java");
    private static final Map<String,Inverse> INVERSES = Map.ofEntries(Map.entry("README.md", new Inverse("913709e8ed49c39f897412cdfac7ea55a114644c08116732beda66f555a5d4db","d6abda924e5e2adbd03f7223ecc37d99eff0c1a2636f5c88eb7f38cdfc42a495",List.<String[]>of(new String[]{"## PA50 S1 Current Outbound-Task Runtime Boundary — 2026-12-09\n\nPA50 S1 adds only `POST /api/v1/customer/outbound-call-tasks` and explicit\ncreator/workspace-scoped `GET /api/v1/customer/outbound-call-tasks/{taskId}`.\nIt adds no migration, database role, grant or provisioning change. The\ndefault application remains non-web and creates no outbound-task pool; web\nroutes are enabled separately and fail closed until their verifier and\ncustomer session are available.\n\nPersistence is an explicit `persistence`-profile opt-in with\n`onecall.outbound-task.enabled=true` and externally supplied\n`onecall.outbound-task.datasource.url`, `.username` and `.password`. The\ncredential must be a separately provisioned LOGIN whose SET-reachable role\nset is exactly `ivr_role`, `subject_number_role` and\n`activation_consent_role`; the Operations credential is not a fallback.\nCatalog identity is checked on startup and before each transaction. Phone\nencryption provider/key material and the trusted masked\n`onecall.outbound-task.access-number-masked` setting are external deployment\ninputs; missing, ambiguous or invalid dependencies fail closed. No\nproduction-readiness claim is made. Same-key replay is read-only; GET expiry\nis projected using database time without task DML. Only the raw 1–64 ASCII\nunreserved taskId segment is addressable; legacy IDs outside that transport\nremain immutable and unaddressable.\n\n",""}))),
Map.entry("src/main/java/com/onecall/core/customer_iam/package-info.java", new Inverse("55d43bbc70aef2ff63e12c599cd87a5e71a1d829b5e1b31c6e700866e7de02e5","97c3cac662fd41812c4ed5f418d04a73b3c9711ce2df161c0f8220ebed6b7251",List.<String[]>of(new String[]{"@org.springframework.modulith.ApplicationModule(allowedDependencies = {\"activation_consent::customer-subject-activation-command\", \"subject_number::customer-subject-claim-command\", \"sharing::customer-query\", \"sharing::customer-command\", \"sharing::public-query\", \"sharing::public-admission\", \"subject_number::customer-business-number-query\", \"activation_consent::customer-activation-query\", \"subject_number::customer-subject-query\", \"evidence::customer-subject-count-query\", \"catalog_order::customer-subject-count-query\", \"evidence::customer-evidence-query\", \"catalog_order::customer-catalog-offer-query\", \"catalog_order::customer-order-command\", \"catalog_order::customer-order-query\", \"ivr::customer-outbound-task\"})\npackage com.onecall.core.customer_iam;\n","@org.springframework.modulith.ApplicationModule(allowedDependencies = {\"activation_consent::customer-subject-activation-command\", \"subject_number::customer-subject-claim-command\", \"sharing::customer-query\", \"sharing::customer-command\", \"sharing::public-query\", \"sharing::public-admission\", \"subject_number::customer-business-number-query\", \"activation_consent::customer-activation-query\", \"subject_number::customer-subject-query\", \"evidence::customer-subject-count-query\", \"catalog_order::customer-subject-count-query\", \"evidence::customer-evidence-query\", \"catalog_order::customer-catalog-offer-query\", \"catalog_order::customer-order-command\", \"catalog_order::customer-order-query\"})\npackage com.onecall.core.customer_iam;\n"}))),
Map.entry("src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java", new Inverse("2d3fa8a09fd7b3547ba60c3fe2323911ed28cd271625f0a110c7df2c1e3ed9b0","005602ad536ca8c086c1393fd8c3ef3a2df8fa3327b36d92d27ab0c74dbba592",List.<String[]>of(new String[]{"        boolean outboundCancel = \"POST\".equals(request.getMethod()) && servletPath != null\n                && servletPath.matches(\"/api/v1/customer/outbound-call-tasks/[A-Za-z0-9._~-]{1,64}/cancellations\")\n                && !servletPath.endsWith(\"/./cancellations\") && !servletPath.endsWith(\"/../cancellations\");\n", ""},new String[]{"        boolean outbound = outboundCreate || outboundGet || outboundCancel;", "        boolean outbound = outboundCreate || outboundGet;"},new String[]{"            if (claim || revoke || rotate || order || outboundCreate || outboundCancel) {\n                var keys", "            if (claim || revoke || rotate || order || outboundCreate) {\n                var keys"},new String[]{"                if (key.isBlank() || key.codePointCount(0, key.length()) > (outboundCreate || outboundCancel ? 512 : order ? 475 : 128) || key.indexOf('\\0') >= 0", "                if (key.isBlank() || key.codePointCount(0, key.length()) > (outboundCreate ? 512 : order ? 475 : 128) || key.indexOf('\\0') >= 0"},new String[]{"            if (outboundCreate || outboundCancel || order || activation || claim || create || revoke || rotate || publicAdmission || publicMediaAuthorization) {", "            if (outboundCreate || order || activation || claim || create || revoke || rotate || publicAdmission || publicMediaAuthorization) {"},new String[]{"        problems.headers(response);\n        String servletPath = request.getServletPath();\n        boolean outboundCreate = \"POST\".equals(request.getMethod()) && \"/api/v1/customer/outbound-call-tasks\".equals(servletPath);\n        boolean outboundGet = \"GET\".equals(request.getMethod()) && servletPath != null\n                && servletPath.matches(\"/api/v1/customer/outbound-call-tasks/[A-Za-z0-9._~-]{1,64}\")\n                && !servletPath.endsWith(\"/.\") && !servletPath.endsWith(\"/..\");\n        boolean outbound = outboundCreate || outboundGet;\n        boolean admittedPath = \"/api/v1/customer/me\".equals(servletPath)\n                || \"/api/v1/customer/evidence\".equals(servletPath)\n","        problems.headers(response);\n        String servletPath = request.getServletPath();\n        boolean admittedPath = \"/api/v1/customer/me\".equals(servletPath)\n                || \"/api/v1/customer/evidence\".equals(servletPath)\n"},new String[]{"        boolean publicMediaAuthorization = \"POST\".equals(request.getMethod())\n                && servletPath.matches(\"/api/v1/public/shares/[^/;%]+/admissions/[^/;%]+/media-authorizations\");\n        if (!(\"GET\".equals(request.getMethod()) && admittedPath || outbound || order || create || claim || activation || revoke || rotate || publicRead || publicAdmission || publicMediaAuthorization)\n                || !(request.getContextPath() + servletPath).equals(request.getRequestURI())) {\n            problems.notFound(response, traceId);\n","        boolean publicMediaAuthorization = \"POST\".equals(request.getMethod())\n                && servletPath.matches(\"/api/v1/public/shares/[^/;%]+/admissions/[^/;%]+/media-authorizations\");\n        if (!(\"GET\".equals(request.getMethod()) && admittedPath || order || create || claim || activation || revoke || rotate || publicRead || publicAdmission || publicMediaAuthorization)\n                || !(request.getContextPath() + servletPath).equals(request.getRequestURI())) {\n            problems.notFound(response, traceId);\n"},new String[]{"            var principal = (publicRead || publicAdmission || publicMediaAuthorization) && (authorization == null || !authorization.hasMoreElements()) ? null\n                    : new CustomerRequestPrincipal(authenticator.authenticate(authorization));\n            if (activation || order || outbound) {\n                var caller = principal.caller();\n                if (caller == null || caller.accountId() == null || caller.channel() == null || caller.selectedWorkspace() == null\n","            var principal = (publicRead || publicAdmission || publicMediaAuthorization) && (authorization == null || !authorization.hasMoreElements()) ? null\n                    : new CustomerRequestPrincipal(authenticator.authenticate(authorization));\n            if (activation || order) {\n                var caller = principal.caller();\n                if (caller == null || caller.accountId() == null || caller.channel() == null || caller.selectedWorkspace() == null\n"},new String[]{"                    throw new CustomerContextException(CustomerContextException.Code.SERVICE_UNAVAILABLE);\n            }\n            if (claim || revoke || rotate || order || outboundCreate) {\n                var keys = java.util.Collections.list(request.getHeaders(\"Idempotency-Key\"));\n                if (keys.size() != 1) throw new CustomerContextException(CustomerContextException.Code.VALIDATION_FAILED);\n                String key = keys.getFirst();\n                if (key.isBlank() || key.codePointCount(0, key.length()) > (outboundCreate ? 512 : order ? 475 : 128) || key.indexOf('\\0') >= 0\n                        || !StandardCharsets.UTF_8.newEncoder().canEncode(key))\n                    throw new CustomerContextException(CustomerContextException.Code.VALIDATION_FAILED);\n                request.setAttribute(CustomerBoundaryFilter.class.getName() + \".idempotencyKey\", key);\n            }\n            if (outboundCreate || order || activation || claim || create || revoke || rotate || publicAdmission || publicMediaAuthorization) {\n                try {\n                    var types = java.util.Collections.list(request.getHeaders(\"Content-Type\"));\n","                    throw new CustomerContextException(CustomerContextException.Code.SERVICE_UNAVAILABLE);\n            }\n            if (claim || revoke || rotate || order) {\n                var keys = java.util.Collections.list(request.getHeaders(\"Idempotency-Key\"));\n                if (keys.size() != 1) throw new CustomerContextException(CustomerContextException.Code.VALIDATION_FAILED);\n                String key = keys.getFirst();\n                if (key.isBlank() || key.codePointCount(0, key.length()) > (order ? 475 : 128) || key.indexOf('\\0') >= 0\n                        || !StandardCharsets.UTF_8.newEncoder().canEncode(key))\n                    throw new CustomerContextException(CustomerContextException.Code.VALIDATION_FAILED);\n                request.setAttribute(CustomerBoundaryFilter.class.getName() + \".idempotencyKey\", key);\n            }\n            if (order || activation || claim || create || revoke || rotate || publicAdmission || publicMediaAuthorization) {\n                try {\n                    var types = java.util.Collections.list(request.getHeaders(\"Content-Type\"));\n"},new String[]{"                throw new CustomerContextException(CustomerContextException.Code.INTERNAL);\n            }\n            if (outbound && request.getQueryString() != null && !request.getQueryString().isEmpty())\n                throw new CustomerContextException(CustomerContextException.Code.VALIDATION_FAILED);\n            HttpServletRequestWrapper trusted = new HttpServletRequestWrapper(request) {\n                @Override\n","                throw new CustomerContextException(CustomerContextException.Code.INTERNAL);\n            }\n            HttpServletRequestWrapper trusted = new HttpServletRequestWrapper(request) {\n                @Override\n"}))),
Map.entry("src/main/java/com/onecall/core/customer_iam/internal/web/CustomerProblemWriter.java", new Inverse("2d513d5c91a2a7d5cfd93226c8aa1ffbed1f70d29ca66196b7a22bd1a42434f1","a332c5575677e95bab04e627dfab0fc8b9d7484cf23bcfce758f0adb980a0d62",List.<String[]>of(new String[]{"\npublic final class CustomerProblemWriter {\n    public void write(HttpServletResponse response, com.onecall.core.ivr.customeroutboundtask.OutboundCallTaskException.Code code, UUID traceId) throws IOException {\n        write(response, code.name(), traceId);\n    }\n    private final JsonMapper mapper = JsonMapper.builder().build();\n\n","\npublic final class CustomerProblemWriter {\n    private final JsonMapper mapper = JsonMapper.builder().build();\n\n"},new String[]{"            case \"ACTIVATION_NOT_ACTIVE\" -> 403;\n            case \"IDEMPOTENCY_CONFLICT\", \"ORDER_UNKNOWN_PAYMENT_PENDING\", \"PURCHASE_CONSENT_REQUIRED\", \"PURCHASE_CONSENT_STALE\", \"PURCHASE_CONSENT_DECLINED\" -> 409;\n            case \"OUTBOUND_CALL_IN_PROGRESS\", \"OUTBOUND_TASK_CONFLICT\", \"OUTBOUND_TASK_NOT_CANCELLABLE\" -> 409;\n            case \"CURSOR_INVALID\", \"CURSOR_FILTER_MISMATCH\" -> 400;\n            case \"CONSENT_REQUIRED\", \"ACTIVATION_CONSENT_DECLINED\" -> 409;\n","            case \"ACTIVATION_NOT_ACTIVE\" -> 403;\n            case \"IDEMPOTENCY_CONFLICT\", \"ORDER_UNKNOWN_PAYMENT_PENDING\", \"PURCHASE_CONSENT_REQUIRED\", \"PURCHASE_CONSENT_STALE\", \"PURCHASE_CONSENT_DECLINED\" -> 409;\n            case \"CURSOR_INVALID\", \"CURSOR_FILTER_MISMATCH\" -> 400;\n            case \"CONSENT_REQUIRED\", \"ACTIVATION_CONSENT_DECLINED\" -> 409;\n"},new String[]{"            case \"PURCHASE_CONSENT_STALE\" -> \"Purchase consent stale\";\n            case \"PURCHASE_CONSENT_DECLINED\" -> \"Purchase consent declined\";\n            case \"OUTBOUND_CALL_IN_PROGRESS\" -> \"Outbound call in progress\";\n            case \"OUTBOUND_TASK_CONFLICT\" -> \"Outbound task conflict\";\n            case \"OUTBOUND_TASK_NOT_CANCELLABLE\" -> \"Outbound task not cancellable\";\n            case \"CURSOR_INVALID\" -> \"Invalid cursor\";\n            case \"CURSOR_FILTER_MISMATCH\" -> \"Cursor filter mismatch\";\n","            case \"PURCHASE_CONSENT_STALE\" -> \"Purchase consent stale\";\n            case \"PURCHASE_CONSENT_DECLINED\" -> \"Purchase consent declined\";\n            case \"CURSOR_INVALID\" -> \"Invalid cursor\";\n            case \"CURSOR_FILTER_MISMATCH\" -> \"Cursor filter mismatch\";\n"}))),
Map.entry("src/main/java/com/onecall/core/customer_iam/internal/web/CustomerWebConfiguration.java", new Inverse("9b48da208754612a0456151dc47c7ee2f7a1e71829833e831093aca877968957","f63aeadc9fe451f6862510e72a2c5dc8a97b4e4d0229f189e06d9018f6398301",List.<String[]>of(new String[]{"@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)\npublic class CustomerWebConfiguration {\n    @Bean\n    @org.springframework.context.annotation.Lazy\n    com.onecall.core.customer_iam.internal.application.CustomerOutboundCallTaskApplicationService customerOutboundCallTaskApplicationService(\n            @org.springframework.beans.factory.annotation.Qualifier(\"customerOutboundCallTaskService\")\n            ObjectProvider<com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService> owners) {\n        return new com.onecall.core.customer_iam.internal.application.CustomerOutboundCallTaskApplicationService(owners);\n    }\n\n    @Bean\n    @org.springframework.context.annotation.Lazy\n","@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)\npublic class CustomerWebConfiguration {\n    @Bean\n    @org.springframework.context.annotation.Lazy\n"}))),
Map.entry("src/main/java/com/onecall/core/ivr/package-info.java", new Inverse("d3fe105b10a3378e33e0d8ffe3447d94aacccca300325e6678bdca4dedbb0d2e","5f893bc09c81e71e4687d10de20d8076e60b766ced542e50ed636e3f3f38c3f4",List.<String[]>of(new String[]{"@org.springframework.modulith.ApplicationModule(\n        allowedDependencies = {\"subject_number::outbound-task-binding-display\", \"activation_consent::outbound-task-activation-lock\", \"entitlement_metering\", \"evidence\", \"operations_iam::operations-subject-read\"})\npackage com.onecall.core.ivr;\n","@org.springframework.modulith.ApplicationModule(\n        allowedDependencies = {\"subject_number\", \"activation_consent\", \"entitlement_metering\", \"evidence\", \"operations_iam::operations-subject-read\"})\npackage com.onecall.core.ivr;\n"}))));
    private static final List<String> REGISTRY = List.of("backend/src/test/java/com/onecall/archtests/architecture/CustomerApiBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/ModuleBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectClaimBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectActivationBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/CustomerEvidenceBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/SharingQueryBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderReadBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferReadAclBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/OperationsActivationReadBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/OperationsIvrSessionReadBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/EvidenceRoleIvrAssociationAclBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/OperationsOrderReadBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyWriteBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/CustomerBusinessNumberBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/CustomerSubjectDetailBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/CustomerOrderCreationBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/OperationsLifecycleBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/CustomerCatalogOfferBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogDraftBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/OperationsCatalogVersionBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/OperationsAuditReadBoundaryTests.java","backend/src/test/java/com/onecall/archtests/architecture/OperationsTrialPolicyReadBoundaryTests.java","backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersFixture.java","backend/src/test/java/com/onecall/archtests/container/PostgresContainerIT.java","backend/src/test/java/com/onecall/archtests/container/ProductionDatabaseIdentityProvisioningIT.java","backend/src/test/java/com/onecall/archtests/container/DatabaseRuntimeAclRbacHardeningIT.java","backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOfferReadPrivilegesIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadsIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsIvrSessionReadsIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsCatalogVersionRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyDraftSchemaIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsAuditAccessEventRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsAuditReadRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsCatalogProductReadRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsOrderReadRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/EvidenceRoleIvrAssociationAclIT.java","backend/src/test/java/com/onecall/archtests/container/CustomerMeFixture.java","backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersFixture.java","backend/src/test/java/com/onecall/archtests/container/CustomerSubjectClaimsIT.java","backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumberReadPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsTrialPolicyReadFixture.java","backend/src/test/java/com/onecall/archtests/container/CustomerSubjectActivationFixture.java","backend/src/test/java/com/onecall/archtests/container/CustomerOrderReadPrivilegesIT.java","backend/src/test/java/com/onecall/archtests/container/SharingQueryFixture.java","backend/src/test/java/com/onecall/archtests/container/SharingQueryServiceIT.java","backend/src/test/java/com/onecall/archtests/container/SharingRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/SharingAdmissionRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/PublicShareAdmissionIT.java","backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadIT.java","backend/src/test/java/com/onecall/archtests/container/EvidenceMediaReadRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/SubjectClaimRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceReadPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/CustomerSubjectDetailReadPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/CustomerOrderRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/CustomerSubjectsIT.java","backend/src/test/java/com/onecall/archtests/container/CustomerEvidenceIT.java","backend/src/test/java/com/onecall/archtests/container/CustomerCatalogOffersIT.java","backend/src/test/java/com/onecall/archtests/container/CustomerBusinessNumbersIT.java","backend/src/test/java/com/onecall/archtests/container/ActivationCommandRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsActivationReadRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadsIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsSubjectReadRoleLeastPrivilegeIT.java","backend/src/test/java/com/onecall/archtests/container/CustomerOrdersReadIT.java","backend/src/test/java/com/onecall/archtests/container/OperationsCatalogDraftLifecycleIT.java");
    private static final String PRE_MANIFEST = String.join("\n", List.of("backend/src/main/java/com/onecall/core/OneCallApplication.java 9cf42dab5e5f2238518778067fa7706ad72d8d89365cd9f76b1d08c6c6924a8d",
"backend/src/main/java/com/onecall/core/activation_consent/ModuleMarker.java 297f41c742abbce48292d72d92195b34371b32e4ed74343a9c56a7da055f23e4",
"backend/src/main/java/com/onecall/core/activation_consent/customeractivation/CustomerSubjectActivationService.java 1ff7e36a6bba8f2122aeb51e9ccd866444d76b1f623d2899a95574b8033f15ea",
"backend/src/main/java/com/onecall/core/activation_consent/customeractivation/SubjectActivationException.java 2530313ddd32ed0848b29800e67b5d3666ac3f1b4adc893819719f01be726841",
"backend/src/main/java/com/onecall/core/activation_consent/customeractivation/package-info.java 0aa943e4fc521b6afd109c4504229d834750f3a2009e9c0836523b6c285f6377",
"backend/src/main/java/com/onecall/core/activation_consent/customerquery/CustomerActivationStatusReader.java 2b8c89c425e8fca6e19f12411a6a7835df6a3e5acf82b749aed3b7d651aecbb0",
"backend/src/main/java/com/onecall/core/activation_consent/customerquery/package-info.java ebde4ee2c769829fabdca1d84cb16eff2788cee9e3dcf710b3f5c3e6c1e20d86",
"backend/src/main/java/com/onecall/core/activation_consent/internal/command/ActivationCommandPersistenceConfiguration.java f6e722782146b6281dab9255e852f36a73f749cd5745a017229f92c9b86fa2b4",
"backend/src/main/java/com/onecall/core/activation_consent/internal/command/ActivationCommandPersistenceProperties.java 7bf6908784a73c00caffd993ba0c99af7573f2f59517024a0c8b75b4cb13d405",
"backend/src/main/java/com/onecall/core/activation_consent/internal/command/ActivationSemantics.java 8fb2309c75f6a2b10e4b6b6d1f9d9d626b66429deb88e0299a1706ff7b0d499b",
"backend/src/main/java/com/onecall/core/activation_consent/internal/command/DefaultCustomerSubjectActivationService.java 0880c4725dd8070828fe1635f369254a4ffbc8535817436d1363dee7fcaf54ec",
"backend/src/main/java/com/onecall/core/activation_consent/internal/command/JooqSubjectActivationRepository.java ab2a2fb4dfc9c91434e9fb0d1a1a6a50a2c833363a8b3d474bf4c95b7d565a01",
"backend/src/main/java/com/onecall/core/activation_consent/internal/command/SubjectActivationRepository.java a35c409c58380ab73f9ae47e3ba824d9e4b56d86cba959c77930ad564530455d",
"backend/src/main/java/com/onecall/core/activation_consent/internal/customerquery/CustomerActivationQueryConfiguration.java 216d2e49c09977a338c806402a569ba75a81ef801e2ad6aec68d2bc841feecc2",
"backend/src/main/java/com/onecall/core/activation_consent/internal/customerquery/JooqCustomerActivationStatusReader.java 8081a4d502ea6d3d75c154348e91d982efea840e2384e0ede0b8c26b50ed4db8",
"backend/src/main/java/com/onecall/core/activation_consent/internal/operations/DefaultOperationsSubjectLifecycleService.java cdcfe7949c835e1531bd0df72aeca769fc68c70c608f90fc2519f88e61b611ed",
"backend/src/main/java/com/onecall/core/activation_consent/internal/operations/JooqOperationsLifecycleRepository.java ab0807d06e20e423c9fe60f9e0d3fa23707290de9625959045d067e06dac481c",
"backend/src/main/java/com/onecall/core/activation_consent/internal/operations/OperationsLifecyclePersistenceConfiguration.java 7a63c86bb42a6d99f5e2581fad3d8cd6da9224a6ab04ceaf56dd2ad09fccfa35",
"backend/src/main/java/com/onecall/core/activation_consent/internal/operations/OperationsLifecyclePersistenceProperties.java d3bc5913d77b0fcfc0a2e96668d36efd679556944644bb87eabf6f9fdebc6abd",
"backend/src/main/java/com/onecall/core/activation_consent/internal/operations/OperationsLifecycleRepository.java f690d1f7f1e6846a5b14c2495a574cf8fef89741c24b8b62bb769b43af9ef1be",
"backend/src/main/java/com/onecall/core/activation_consent/internal/operations/OperationsLifecycleSemantics.java d7401e57d7cf75579b6b348ed7000263cc53b967fc7298ffa663e093e95dd91c",
"backend/src/main/java/com/onecall/core/activation_consent/internal/operationsread/JooqOperationsActivationHistoryReader.java 7d38c5d5aca33c42ea25c090d3d510c3ac89c23def17ea0a2b97d896cc4e19ca",
"backend/src/main/java/com/onecall/core/activation_consent/internal/operationsread/JooqOperationsActivationReader.java 83845d262fc1edd53cee83797bd2a1c243a7e155d3d6590a28c805b447bcab67",
"backend/src/main/java/com/onecall/core/activation_consent/internal/purchase/DefaultPurchaseConsentService.java 1baa017be8aa2f9641a8773c391d368e47eba972a245e2d09789617a2e4d4ba3",
"backend/src/main/java/com/onecall/core/activation_consent/internal/purchase/JooqPurchaseConsentRepository.java a460d6d60c86b396058c90ca0ce68fad0ac52a1754a10203bcdca003b96acfeb",
"backend/src/main/java/com/onecall/core/activation_consent/internal/purchase/PurchaseConsentConfiguration.java 9be85974df1361ee59d67a1faea4afea658af72fc58dd846ba53929143a9ef9d",
"backend/src/main/java/com/onecall/core/activation_consent/internal/purchase/PurchaseConsentSemantics.java 1d50352bc18b0740925daf53d36cede7915ccae49c05a4d39b2be9c225ff5a5f",
"backend/src/main/java/com/onecall/core/activation_consent/package-info.java 23d42b13980b53e001a4b62a26e361a7e228d9add018bac9cb26e132f7d2e8ca",
"backend/src/main/java/com/onecall/core/activation_consent/purchaseconsent/PurchaseConsentService.java 3a6f643fed2c8089155b908a9ffe80bd28643ff896f15bb85460814c37a40eaf",
"backend/src/main/java/com/onecall/core/activation_consent/purchaseconsent/package-info.java 6e5174ee8569f0c64373fd8f77e494b4991634990ddfc91dda9532d25795aa52",
"backend/src/main/java/com/onecall/core/ai_orchestration/ModuleMarker.java 92af7c66f48f5ea201674f0e09d2f9d9d4d40c2ab56eba4516361287406e4b84",
"backend/src/main/java/com/onecall/core/ai_orchestration/package-info.java 074490377867b44852009ad0d51c9b63388534c5f86291b6b5d7f88a2d25b702",
"backend/src/main/java/com/onecall/core/catalog_order/ModuleMarker.java 7e060a820cb6298a23a3561b6c939eb6995a36d8677e6e5a2062793d77c02c94",
"backend/src/main/java/com/onecall/core/catalog_order/customercatalogquery/CustomerCatalogOfferReader.java d87b9285487b6e31a31985e6a1a3661795eb27d119ddd8f5528d0843e5476c68",
"backend/src/main/java/com/onecall/core/catalog_order/customercatalogquery/package-info.java b9feac2f4cc2ff12ebeea43647400645085430a928bd0354afdb4a3c1e9bc566",
"backend/src/main/java/com/onecall/core/catalog_order/customerorder/CustomerOrderCreationService.java 6fc2b3e5bc3a48cfd3a1a72e4e6c36ed88258316eea48618b490ff0366b5802f",
"backend/src/main/java/com/onecall/core/catalog_order/customerorder/CustomerOrderSnapshotReader.java 565e750c5482a0649f67c81479e386e53b90577351346acb8e197fb79043b0a1",
"backend/src/main/java/com/onecall/core/catalog_order/customerorder/OrderCreationException.java 10ccf082a5a85f066028997d4e6862f653f5402d6846301f536f7cfa6546d5c1",
"backend/src/main/java/com/onecall/core/catalog_order/customerorder/package-info.java 5c3964da4bede058f85f819d98c31d89c8aab966072355f97c94324c19d59fc2",
"backend/src/main/java/com/onecall/core/catalog_order/customerquery/CustomerOrderReader.java 1a48b520c3ed779c03cb87ee22bef693e5d8ac7299eed7212fe431269e991bdd",
"backend/src/main/java/com/onecall/core/catalog_order/customerquery/CustomerSubjectOrderCountReader.java 1c9c5f714b171f0718eef267583582b6b7d17e392c9d8d016ca4bd4d74f3c167",
"backend/src/main/java/com/onecall/core/catalog_order/customerquery/package-info.java 0e9147b98fbbcc889605b0a5bf5fbf95b7be881ac6ed9add4ef3dbc27e7c6ccc",
"backend/src/main/java/com/onecall/core/catalog_order/internal/customercatalogquery/CustomerCatalogOfferQueryConfiguration.java 54f24aa04b267607001cedd1a0c078543b1e0e401ea475cda5a640020c97ca64",
"backend/src/main/java/com/onecall/core/catalog_order/internal/customercatalogquery/JooqCustomerCatalogOfferReader.java c6429cbfa3df14d1d96c707a6ff3e4f2f2695b5bac17d116c4b2b1cf3a065654",
"backend/src/main/java/com/onecall/core/catalog_order/internal/customerorder/CustomerOrderConfiguration.java 5200cb97d0a18e61448f405fd5239d5c19f45d41d8a0512cf1cd0ded47927e32",
"backend/src/main/java/com/onecall/core/catalog_order/internal/customerorder/CustomerOrderRepository.java d60507d3cd7a1cdea6beffce3d02f963c62956f4f08fdf3ab66773c83167c827",
"backend/src/main/java/com/onecall/core/catalog_order/internal/customerorder/CustomerOrderSemantics.java 0eba954e8149bd589e395d9f3e78039b79603e81f6928a5396b36d2de548c61a",
"backend/src/main/java/com/onecall/core/catalog_order/internal/customerorder/DefaultCustomerOrderCreationService.java e29521902cea4767a3c058ea5821b9118de2dd0ff68743941d3175f2a17826bb",
"backend/src/main/java/com/onecall/core/catalog_order/internal/customerorder/DefaultCustomerOrderSnapshotReader.java 96ed7333d8bb50ce7f44ef584f82bd48a20c8896394df4750cb257de687ad01b",
"backend/src/main/java/com/onecall/core/catalog_order/internal/customerorder/JooqCustomerOrderRepository.java aa466e4d528714be8cabc30250e2185fc11caa220b9ef9ef71b3a18b1e8b340a",
"backend/src/main/java/com/onecall/core/catalog_order/internal/customerquery/CustomerOrderQueryConfiguration.java 56f34bbd4e08590879c878934009cefa54d43d18b31db713fbf5c661380d51a1",
"backend/src/main/java/com/onecall/core/catalog_order/internal/customerquery/CustomerSubjectOrderCountQueryConfiguration.java beeddc522c2dc289a0e84848c8477977a1c1dbd15f10aeda4012d8cf4e9d04f3",
"backend/src/main/java/com/onecall/core/catalog_order/internal/customerquery/JooqCustomerOrderReader.java 591c89b10d83cb2fcdd02a222815d771cc303ade642c5c7318f4164acf4564ad",
"backend/src/main/java/com/onecall/core/catalog_order/internal/customerquery/JooqCustomerSubjectOrderCountReader.java 12035485f801abbd9690be41fea8da246b049dfef5bab3ce37ae310d858fc41a",
"backend/src/main/java/com/onecall/core/catalog_order/internal/operationscommand/CatalogSaleLifecycleConfiguration.java 5ae7933e32a200e1efc6c66c0d79c1568e382f8767eef9f3eebaff24f8b2dc40",
"backend/src/main/java/com/onecall/core/catalog_order/internal/operationscommand/CatalogSaleLifecycleRepository.java 360290131c6d32200bb725627fb3268222ec755012b8dd8b8ffef44c60ae9f29",
"backend/src/main/java/com/onecall/core/catalog_order/internal/operationscommand/CatalogSaleLifecycleSemantics.java fb4b3f0834bb55f15f230b916aaea0a40b34943de71040d0ce0af2cceb001640",
"backend/src/main/java/com/onecall/core/catalog_order/internal/operationscommand/DefaultOperationsCatalogSaleCommand.java c8815c97a2185e2c92153def48f58b8790a4fe728d18132643fe9c18655f8cee",
"backend/src/main/java/com/onecall/core/catalog_order/internal/operationscommand/JooqCatalogSaleLifecycleRepository.java a6cb5b1a1afe682b3b539db04a922f6213c95992291e3319e04448c950be3141",
"backend/src/main/java/com/onecall/core/catalog_order/internal/operationsdraft/CatalogDraftConfiguration.java 16011601114f7b381d5dc7bdd1e2a6b63ea454cce73b952e145d5d0da8239b96",
"backend/src/main/java/com/onecall/core/catalog_order/internal/operationsdraft/CatalogDraftRepository.java 93d1df5c59fbb74c4def6319a0cc936e7b33395f78852da6eeae413f6062c6a4",
"backend/src/main/java/com/onecall/core/catalog_order/internal/operationsdraft/CatalogDraftSemantics.java 05043ce8afc9ed8d416bfd049f4eae44bb90279cb8f84df4d3d6f73cb71d0b9d",
"backend/src/main/java/com/onecall/core/catalog_order/internal/operationsdraft/DefaultOperationsCatalogDraftCommand.java 6eaddc12998ce9fe76f712191fff6b90ded179b02df1b9f3dc147e2463df230f",
"backend/src/main/java/com/onecall/core/catalog_order/internal/operationsdraft/JooqCatalogDraftRepository.java 67ad1d7850804ad349b8b2c4957e42afe100ae6607ede89bfa2e8f4af4429075",
"backend/src/main/java/com/onecall/core/catalog_order/internal/operationsread/JooqOperationsCatalogProductReader.java 629276bf5cfd312ca230d0803d8e4f83936610a829a6218b07b8712f22e46699",
"backend/src/main/java/com/onecall/core/catalog_order/internal/operationsread/JooqOperationsOrderCounter.java b66fe398e2ae094cae198adb36b7d8de973309be18c6dc4835b8c4c7ee2eda17",
"backend/src/main/java/com/onecall/core/catalog_order/internal/operationsread/JooqOperationsOrderReader.java 76f677ad2ceee49b57693620622665c23bdcd05e12e61c919c5232518d8f11bf",
"backend/src/main/java/com/onecall/core/catalog_order/package-info.java 0e6d2d8c5d0827023c09587a6015101eeecd7c963d411d1103dd56fdae38d489",
"backend/src/main/java/com/onecall/core/customer_iam/ModuleMarker.java f18d49a01ed416e61eca2e13b8cec218ba65b910f877670804718adfe51414fa",
"backend/src/main/java/com/onecall/core/customer_iam/internal/application/CustomerBusinessNumberQueryService.java 4106e51871ac7904e4dfa7724518be443ada01f597039a6f80fb663b65431a6a",
"backend/src/main/java/com/onecall/core/customer_iam/internal/application/CustomerCatalogOfferQueryService.java 13367d77083104e6ded45234a8f2b18541b1f3a383afe567bd96c9cfaa6570ef",
"backend/src/main/java/com/onecall/core/customer_iam/internal/application/CustomerContext.java abccb4163d0cbf6b73203996d49740151887099c18e9fcfe858bf24a1a686bce",
"backend/src/main/java/com/onecall/core/customer_iam/internal/application/CustomerContextException.java 2aa793fd0ec676130c4b8590c0893166744e81a67be4e1c7833955d1fe3ee051",
"backend/src/main/java/com/onecall/core/customer_iam/internal/application/CustomerContextService.java 9635d99031b5a223be4770cb7aaf746d6945f13783ad2c78a951eb516347a8ac",
"backend/src/main/java/com/onecall/core/customer_iam/internal/application/CustomerEvidenceQueryService.java 43cf46a2fe0421a688e16eb505f0a285b2cb378514623e8dad133252798c8ae3",
"backend/src/main/java/com/onecall/core/customer_iam/internal/application/CustomerOrderCommandService.java c61c674aa345425ca56f879698c3ebe55ace659e756d5424ba93b98852552f86",
"backend/src/main/java/com/onecall/core/customer_iam/internal/application/CustomerOrderQueryService.java 64acb1ed2ab82074ffb1fdd3d1dc14d61747a7c8093a85d5dfb0a979e903aee6",
"backend/src/main/java/com/onecall/core/customer_iam/internal/application/CustomerSubjectActivationCommandService.java fef08a59a2b511023b913bdac4458554b912ee4ab8a4618bfcd47ae8c021d23d",
"backend/src/main/java/com/onecall/core/customer_iam/internal/application/CustomerSubjectClaimCommandService.java cfca344d14fc5c5a130bb4125d45f0b9aacf04dc22c11edba79c6f0348ce3af8",
"backend/src/main/java/com/onecall/core/customer_iam/internal/application/CustomerSubjectDetailQueryService.java 945446d03ceccf18b7fd45d21c32849ce318c06e32598af8747585736ca62dda",
"backend/src/main/java/com/onecall/core/customer_iam/internal/application/SelectedCustomerWorkspace.java 0cec63f824843df504ca26233efd945df7d6cf1ececca0e9e22039943931caa3",
"backend/src/main/java/com/onecall/core/customer_iam/internal/application/TrustedCustomerCaller.java 36f3ea1c8af7875c44ff445658dc5258ff4f6c5d477bf148834264b0d932843c",
"backend/src/main/java/com/onecall/core/customer_iam/internal/persistence/CustomerContextRepository.java 17679250dc65ef3f5e2dc04241d5e1cb129c13e7c4d43938af1381f63298694d",
"backend/src/main/java/com/onecall/core/customer_iam/internal/persistence/CustomerPersistenceConfiguration.java 2b3b846c1e5700273ac81381746b55b39623940f78c2cb523509ae4df1d20965",
"backend/src/main/java/com/onecall/core/customer_iam/internal/persistence/CustomerPersistenceProperties.java fafd75036bc711e647447ed2a5a4e75fb22f708572161843d66a93d5927f2442",
"backend/src/main/java/com/onecall/core/customer_iam/internal/persistence/JooqCustomerBusinessNumberAccessRepository.java 0ebed8ca6b3790ad45a1c60976585aa6fbc2d8f81a4bcb8c000c25bc666ffaa9",
"backend/src/main/java/com/onecall/core/customer_iam/internal/persistence/JooqCustomerContextRepository.java 0d646989f2c2c911968b38a6388f5f090c5e6252154588086f2359d94392d983",
"backend/src/main/java/com/onecall/core/customer_iam/internal/security/CustomerBearerAuthenticator.java 9def8dc92b20edb65e7f1a1aef81bc886043d75055c28420af1eb3f87e42f79a",
"backend/src/main/java/com/onecall/core/customer_iam/internal/security/CustomerSessionVerificationException.java f59d8bc9d50b974ea406ff049dbfaefa8f48222019ab51af79031fe812378589",
"backend/src/main/java/com/onecall/core/customer_iam/internal/security/CustomerSessionVerifier.java f5aa97f50ed4d6e729fcb4540604d617b55ef305759e5cae855b11d760e54b8b",
"backend/src/main/java/com/onecall/core/customer_iam/internal/security/OpaqueCustomerBearer.java d83a9edbddef1027b246fec08c9b81d7f8ed4d22dfeefc49544c5d981716d6bc",
"backend/src/main/java/com/onecall/core/customer_iam/internal/security/VerifiedCustomerSession.java 5abc12914f77e5831fecb319c904717bb2f08d3e30e0f0487e1a5777c90ff932",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/BusinessNumberPage.java 706a3939275a028552b497ab4256eff7d55d907f419e911fccbf80819382fc2a",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerApiErrorController.java 88524c3f576752435407fb1d8cf3c26fcc9b6c1aa2b333e9bc910389e064fb29",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBoundaryFilter.java 005602ad536ca8c086c1393fd8c3ef3a2df8fa3327b36d92d27ab0c74dbba592",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBusinessNumberCursorCodec.java 5f48be1e66513522605859a9e15bba07ad2086ea9ebd2239dfa3dd86aff65553",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBusinessNumberCursorProperties.java d557edc31aa948a5dc76222923370c22c63838d50e5b70ebb5005f306ad93cf0",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerBusinessNumbersController.java 4cbc4ec79235dee5064264ff47b054c0368f9104201c729b07af59f910e7ae2d",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerCatalogOfferCursorCodec.java e9862cc54671495b6a6ebcbdbddafe8dee996c6cd88d27c6538104e3acb4aa3c",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerCatalogOfferCursorProperties.java 0b538db3982beeccd816ae4cf055df12ec4f2eb03fcb9610b2fe54e3070b4282",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerCatalogOfferPage.java 6819fbffaf7f5c07f1e87bdfbaed9a84f6e7c4b5af6df02ac17b7b6920e57ec1",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerCatalogOffersController.java 9f7cee465d2d6979cc483c97249fe5ce556ed00cb5eb43545de27eea91dde740",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerEvidenceController.java b0c5484ec642889f2ca652213be27c76aa040dbf3026d636afb9971bc194b460",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerEvidenceCursorCodec.java e9ff116adfda5e89d7805bd7099d473175ff5272440d1814d4867e56b37a2e70",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerEvidenceCursorProperties.java 326aef52b39fbf4be1ff1379438b9a6bbf7b78a830454a27334c3734f24ad5e2",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerEvidenceDtos.java f17ca3ba4a12f60a5c7499ba33436bfd7ba46ff78b12787f8a9a6ed126972b11",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerMeController.java bb357e4a85684358c78195c3f6126e87b97bb42dd88bc5d5453bc08b0c6dd11e",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerOrderCursorCodec.java ca699092598212351c0122dda5421a5cbf36037ff9293dfe174272200dff7c38",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerOrderDtos.java effc2565d37ca5a9eec1c696c96a4e800c128f22bdce4b90a5cbbc6b3791853e",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerOrderJsonBinder.java fc0390c66f584910769dabff3ed27c3331cbfd62e51ff393a1e0234c5e8ffa3b",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerOrdersController.java 5c3e86489a64b062c0bab0f07db64d8c6297e07a240362a7e8951884f7dd6903",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerProblemWriter.java a332c5575677e95bab04e627dfab0fc8b9d7484cf23bcfce758f0adb980a0d62",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerRequestPrincipal.java 12175355a625df2bd1bbbcc59e1c6d91803e349656161842d16d3abca2f5cfe2",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerShareCommandDtos.java 8b22b0790c137a0fdd43980f94fbdf7960f6ed5457b2c6e5be533a931bece444",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerShareCommandJsonBinder.java a79cb02763b9b55d91ca9b1c95591d3a968797bf919dbb58d69b87c40b2fed2e",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerShareCursorCodec.java 8c8d1c25be2464e4933105273bbd2651a71fcd676d55d7bcc665cd10b6f54c52",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerSharePage.java 6d6b3833c2d20dc037c33921487167549782efd8c6e7e3d37afc437ce1923bad",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerSharesController.java 61b928e98539bfd9b4b9ef885fec520b84266b8899f17a5fa0172a84d87dec79",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerSubjectActivationDtos.java 50f73907c95adf1b61afccdfe0425ceeebe8712e7d236e06b43b66cf5c3ea53b",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerSubjectActivationJsonBinder.java 1572a3e10770f1d0f80823c366e203690d1f67d2a65257bd22ab6174567d7be4",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerSubjectActivationsController.java 590f183860d338f5798814e032abf4401450b4ac0a6b7dda8f0cbc60cbfd0db6",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerSubjectClaimDtos.java faae4237909c0b20965ac0a64695deb2b607f6674e345acfc1cffb0b52e2ecfd",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerSubjectClaimJsonBinder.java 0298b80bf6eb44b76043869d40916bb77903381e62270664a44098d20004c20e",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerSubjectClaimsController.java ee514f8f491a7a6c8778dc17038f85c022a0937fdaf5c9b9606aeded3ac1c253",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerSubjectsController.java 231081f7befe725d419f64f454e43e9f8dcfa34d3bf982c971f23fd206b13112",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/CustomerWebConfiguration.java f63aeadc9fe451f6862510e72a2c5dc8a97b4e4d0229f189e06d9018f6398301",
"backend/src/main/java/com/onecall/core/customer_iam/internal/web/PublicSharesController.java c186150ba183891e5a93c605328ce8d24ecc64213755844268d2ec59c8aa0d38",
"backend/src/main/java/com/onecall/core/customer_iam/package-info.java 97c3cac662fd41812c4ed5f418d04a73b3c9711ce2df161c0f8220ebed6b7251",
"backend/src/main/java/com/onecall/core/entitlement_metering/ModuleMarker.java c9f8f35d4d9e02adc0e12878c2e37883b2d017b6f815b06c37ea19dcffaaa780",
"backend/src/main/java/com/onecall/core/entitlement_metering/activationtrial/ActivationTrialService.java c6ca59698ae10329bff0c75c4a03c2ac28e2399cb7351691d4d3e6ae8defb72e",
"backend/src/main/java/com/onecall/core/entitlement_metering/activationtrial/package-info.java 46023fa34915dba35a09def2467e0de47535370e2075d7d80fe0fae16b97df84",
"backend/src/main/java/com/onecall/core/entitlement_metering/internal/activation/ActivationTrialPolicySnapshot.java 310ba6255d9f3e9748d7f043633874469d393b4206bab27fa70498cdac4f83a5",
"backend/src/main/java/com/onecall/core/entitlement_metering/internal/activation/DefaultActivationTrialService.java 0c308786dcd27d86be22ed85074b6d673a85b7e5f8cc557adf91943a04884ec4",
"backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/DefaultOperationsTrialPolicyCommand.java 388288750a8c7e56d949bdbfa464642f4f352221098def1536b7e410adf8a575",
"backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/JooqTrialPolicyWriteRepository.java 23a3fe8e8e8513fd42f788e95acb49e1bc13543a5dbcf9ed2f42d754a2224431",
"backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/TrialPolicyWriteConfiguration.java 990f76fa8885a4cf2327adad9607f9c9ea7b1930c9bab22960b56f794458bf71",
"backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/TrialPolicyWriteRepository.java e469353ac696c3e4b698e4971442392139661b05ea8285d42b26fe8862a9504d",
"backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationspolicy/TrialPolicyWriteSemantics.java 931c2abfd3d4008a36a9c0be83932b213b2bd2135ba33f675b23ed60b8871f1c",
"backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationsread/JooqOperationsOrderIssuanceReader.java 51ed04dadf67294a6624fb89df5decf3ad15b8b5737823b3e8c9cd45bb06dac1",
"backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationsread/JooqOperationsTrialPolicyReader.java 9ac7502dd243489cabf112eb8e07b3999f08e581de8f6cbf5594d22070d30ee3",
"backend/src/main/java/com/onecall/core/entitlement_metering/internal/operationsread/JooqOperationsTrialReader.java 2e2b09e197c6e3b16628b0fa38e934b90f7a016fa29bc8b48427ed3fb47b8f39",
"backend/src/main/java/com/onecall/core/entitlement_metering/package-info.java 8ce9396056d01d6039d414ce666629f3de684e83bd109546dabcfcec057759f2",
"backend/src/main/java/com/onecall/core/evidence/ModuleMarker.java 1141690370e4463d1bdffc8ae9b8e0e49a32e3342694125f5a75a55f8d3c9b99",
"backend/src/main/java/com/onecall/core/evidence/customerevidencequery/CustomerEvidenceReader.java fe929e2e43867767ca3d95d4676d9818763fa770fbcefdd291d02b2b6044086a",
"backend/src/main/java/com/onecall/core/evidence/customerevidencequery/package-info.java 03e24b42c17430ba6389e94e924fa06e918cce0397e38e39c1c889fc9b13cd09",
"backend/src/main/java/com/onecall/core/evidence/customerquery/CustomerSubjectEvidenceCountReader.java 5d2aaa1aae1bae604838d91caf8efdceeb3a8396b1cc57a9b48352aee64fd323",
"backend/src/main/java/com/onecall/core/evidence/customerquery/package-info.java da63655503f5ee8ddbc80a0e5f40ea4e24d3f4a86e12550c625d6ea10d1a42d4",
"backend/src/main/java/com/onecall/core/evidence/internal/customerevidencequery/CustomerEvidenceQueryConfiguration.java 330b3553a2d14a85498d3a7ce5617e82bd36d8bf0c409ec2dc07f6c07ee6cc1e",
"backend/src/main/java/com/onecall/core/evidence/internal/customerevidencequery/JooqCustomerEvidenceReader.java 95a2ceb9f13a425f30cfe3e41f66a04328ff0d5248bd58ac4ed175c86876feff",
"backend/src/main/java/com/onecall/core/evidence/internal/customerquery/CustomerSubjectEvidenceCountQueryConfiguration.java b92d842e942a0c9b01c2b311dc5cb2f780f3ef429c829e7972546c9a0fdeb627",
"backend/src/main/java/com/onecall/core/evidence/internal/customerquery/JooqCustomerSubjectEvidenceCountReader.java d37b468a509eadd7072691f94ae63b0a5ab9c25c1726d2baafbc512cd5fadb35",
"backend/src/main/java/com/onecall/core/evidence/internal/mediaread/EvidenceMediaReadPersistenceConfiguration.java 1a9c7de1457f6a862eb2f02fc095cc3ff9bc5f2a4d2d10b1ddcc6266d74e0c17",
"backend/src/main/java/com/onecall/core/evidence/internal/mediaread/EvidenceMediaReadPersistenceProperties.java 43c8b744e9a2d1dda0c9f486df5914eb4247478185d5f0f027d1a9dd64b650fc",
"backend/src/main/java/com/onecall/core/evidence/internal/mediaread/JooqEvidenceMediaObjectReader.java db7ce58228053f1288424f44c1022f7d12b7a20b2bdd52fd310b90efab4cfb31",
"backend/src/main/java/com/onecall/core/evidence/internal/operationsread/JooqOperationsEvidenceCounter.java f7dc9cfde51fa555ac083b90a2b3e532d06fa51cfffee4f33d308c5440c099a4",
"backend/src/main/java/com/onecall/core/evidence/internal/operationsread/JooqOperationsIvrEvidenceReader.java 1b945ad4a0fa422b400fa8712888083e09787c5d801dbd367fe9109146ea5738",
"backend/src/main/java/com/onecall/core/evidence/internal/shareprojection/JooqShareableEvidenceProjectionReader.java ba64ef85dd687a8d8a99b4e8efd9feabcab8549adb226da84855ecb8c30bb60f",
"backend/src/main/java/com/onecall/core/evidence/internal/shareprojection/ShareProjectionReaderConfiguration.java 5e458e0f77f6810e6a225db0133587d7f8dc38f21e438f5fbbfe000dccfcc7aa",
"backend/src/main/java/com/onecall/core/evidence/mediaread/ControlledMediaByteSource.java 8d2da779a7ce2713f5cc8a5a8726b3173c7dfe7a3e093fddecde9beb5e9d10a7",
"backend/src/main/java/com/onecall/core/evidence/mediaread/EvidenceMediaObjectReader.java add665ffe72d908f9dd541da6857f572303f01937b6f3c10aa0d0207c5375234",
"backend/src/main/java/com/onecall/core/evidence/mediaread/ResolvedMediaObject.java 1d85d12d006915e886be046dc9b96ca475c7eb4c18b7d83f112289d7412743b3",
"backend/src/main/java/com/onecall/core/evidence/mediaread/package-info.java 1924dda27139946485a917b56a95f33f4d597e58ab8058d1557b85dbb7374bbf",
"backend/src/main/java/com/onecall/core/evidence/package-info.java f6555cd6144ba963e88cc0cc433b6833cee44e990c64fd53e4633610ec3721e6",
"backend/src/main/java/com/onecall/core/evidence/shareprojection/ShareableEvidenceProjection.java 7d376431c346fbc35579022b27ffb6983ee988325a5c932f49dd7293afd17f4b",
"backend/src/main/java/com/onecall/core/evidence/shareprojection/ShareableEvidenceProjectionReader.java 2b307e0d882071e7596566af101018b1ed35dd839f55f7bad2afacb93e8238fc",
"backend/src/main/java/com/onecall/core/evidence/shareprojection/package-info.java 52477b24bcf9cfdc32193d39d3767c0880531ecc0280447d69b63b7a49390de1",
"backend/src/main/java/com/onecall/core/ivr/ModuleMarker.java 0398c11169d7ac59e2b7cdea134736250e5d0b58aedad80051817c69285da1f8",
"backend/src/main/java/com/onecall/core/ivr/internal/operationsread/JooqOperationsIvrSessionReader.java 3a6626a4c9e01679fc3a638bab8e7d7d2fa991d069c1c35705aacc7390e7adfe",
"backend/src/main/java/com/onecall/core/ivr/package-info.java 5f893bc09c81e71e4687d10de20d8076e60b766ced542e50ed636e3f3f38c3f4",
"backend/src/main/java/com/onecall/core/notary/ModuleMarker.java f16b705fbae3589ff9615d2a04d05fd10b7324dbe125836ba04a157bb3f3221f",
"backend/src/main/java/com/onecall/core/notary/package-info.java 47f1ab843a417d45eafe64bd0ed269b2d987d28e77a211b6801405042dcaaf17",
"backend/src/main/java/com/onecall/core/operations_audit/ModuleMarker.java 23f430c40bcc3680651e587a93074775cba8954f548dccb883b7eff09146da11",
"backend/src/main/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditAccessEventAppender.java 01b2ddfa7b56803206df1db0e15c80591bfe070684497bbfae2b2fc9a9210325",
"backend/src/main/java/com/onecall/core/operations_audit/internal/operationsread/JooqOperationsAuditReader.java acdf62bef6175b8cb0940b4eaf9e699b50cccb41338f8c9562ef7440e8be368f",
"backend/src/main/java/com/onecall/core/operations_audit/package-info.java efc8fe3444a7ea7cfeda704e38fcaa7b6b719d4aa045eef7d1230e8cdac7323e",
"backend/src/main/java/com/onecall/core/operations_iam/ModuleMarker.java e62e33c3d4bf04c834890724210e431c82cb175a0bb793745026e238c8539509",
"backend/src/main/java/com/onecall/core/operations_iam/employeeauthority/EmployeeAuthorityReadPort.java b47cba36fb7caf349fb93b6b934be69f2f842624d88976f94377835173995042",
"backend/src/main/java/com/onecall/core/operations_iam/employeeauthority/package-info.java 0f660b9b5b2bb67aabcd493175cdb04fc34496655886750f8ef122e28334ed03",
"backend/src/main/java/com/onecall/core/operations_iam/employeelock/EmployeeAdministratorLock.java 529d001741309cdd2762a9a0a87de5ac8330185b9a7796cac1475144c1998600",
"backend/src/main/java/com/onecall/core/operations_iam/employeelock/package-info.java dad65ed4a541e0b46ecfa57094cfab34053d91cf655b3773fbd70fff3bb33649",
"backend/src/main/java/com/onecall/core/operations_iam/internal/activationread/DefaultOperationsActivationReadService.java 6fb61939fa9a98a4d5113650d9b9a17d8c6f3f7e03ca494d03ea5013a7a6408c",
"backend/src/main/java/com/onecall/core/operations_iam/internal/activationread/OperationsActivationCursorCodec.java f9c7ff4c10ce0b655d276eb8f03fc62ce3e8df234829d83cdf3ecc995863c453",
"backend/src/main/java/com/onecall/core/operations_iam/internal/activationread/OperationsActivationReadConfiguration.java b13b8c36afcaa86959eade568e479fe92008aa49ae138da80fdbecbbd73a500f",
"backend/src/main/java/com/onecall/core/operations_iam/internal/activationread/OperationsActivationReadRequest.java aa849958fdd872522b6868a822782aadedf0082db662c450cee83bebe0f8b419",
"backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/DefaultOperationsAuditReadService.java 115b0c74802c20ca261d1af90b3aa8efa9041d7dbc73f9f45b8fad67a56475cf",
"backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditCursorCodec.java 659d97297bb5ba0dd4ab043d771d002b63b8609d864d9ede6e5180d1a7eaa284",
"backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadConfiguration.java 0f6a17a4c89ebd284850f91103e47a5e2c10822908a2ad63c0b3e3da91a0e708",
"backend/src/main/java/com/onecall/core/operations_iam/internal/auditread/OperationsAuditReadRequest.java 6afac49287ba0e9bd02497e3345b847132fb3848d541baed4a81164b9f26a189",
"backend/src/main/java/com/onecall/core/operations_iam/internal/catalogread/DefaultOperationsCatalogProductReadService.java f7702095e835cbf0ba77754066f2804a7d45d9fbe804c4942eeb68118a0c1895",
"backend/src/main/java/com/onecall/core/operations_iam/internal/catalogread/OperationsCatalogProductCursorCodec.java 5603beef7008632541e40ea243b1703db1ec8785f20454d5082e2fa8b6cf1746",
"backend/src/main/java/com/onecall/core/operations_iam/internal/catalogread/OperationsCatalogProductReadConfiguration.java 8d9884abb85058a64d430a793b3243c3f1e2a5579028d787ffb5a3334beb451d",
"backend/src/main/java/com/onecall/core/operations_iam/internal/catalogread/OperationsCatalogProductReadRequest.java ecc196a8a24e93eb51cc5a93cc8ae1baf38a610ff28910e03d09b8f88c593abb",
"backend/src/main/java/com/onecall/core/operations_iam/internal/employeeauthority/DefaultEmployeeAuthorityReadPort.java f76b0db87646b0a8fad62256164e26d0805c454a07b2ec88e9990c220904bd61",
"backend/src/main/java/com/onecall/core/operations_iam/internal/employeelock/DefaultEmployeeAdministratorLock.java 10e08fa18e858e9cb812771b542f0b5de9e824f8c1456b3aeaca95fe30ae9d45",
"backend/src/main/java/com/onecall/core/operations_iam/internal/ivrread/DefaultOperationsIvrSessionReadService.java 8118afed2c8a4da946bb80af0b3ab0e728630c0514a4862cb2288d64b4276572",
"backend/src/main/java/com/onecall/core/operations_iam/internal/ivrread/OperationsIvrSessionCursorCodec.java 1242d4573b31f2954ab037a4f353e035322f709d8f581f36bddbaed687a2f38d",
"backend/src/main/java/com/onecall/core/operations_iam/internal/ivrread/OperationsIvrSessionReadConfiguration.java e83c96c549b9f7bcca69b9ca4f2b8907b9f5c5e54b9fa39ef0711654f5c2150c",
"backend/src/main/java/com/onecall/core/operations_iam/internal/ivrread/OperationsIvrSessionReadRequest.java 245514f2b47252e2220dae8d02382abc2a9113d7ebc13694a7ae01a4373a5ddf",
"backend/src/main/java/com/onecall/core/operations_iam/internal/orderread/DefaultOperationsOrderReadService.java 91101984ce76d31b28fc4ad50bfc5524ae07daa075c7230dfe0a0e5fbde46558",
"backend/src/main/java/com/onecall/core/operations_iam/internal/orderread/OperationsOrderCursorCodec.java c47295236b8992e8495172705dd9575b1569dfd47d7b2aaf426ae1be365242f8",
"backend/src/main/java/com/onecall/core/operations_iam/internal/orderread/OperationsOrderReadConfiguration.java 31e9a712ddc07bee42c61bceb3494a5dafa3ecdc2f2216de73c9c2bea0d8245e",
"backend/src/main/java/com/onecall/core/operations_iam/internal/orderread/OperationsOrderReadRequest.java 27ec99b39c9b816c8d56bdc0280c873614212a0bfc2f1787f0671924506be014",
"backend/src/main/java/com/onecall/core/operations_iam/internal/security/EmployeeBearerAuthenticator.java 43fde32830c8a55693698853477eb7509accd3b53403892980165c2a82ed8fc4",
"backend/src/main/java/com/onecall/core/operations_iam/internal/security/EmployeeSessionVerificationException.java 3353f229d8d88b62bfd629ba5c9e54338f45b4936d2c0f13cc7ade96e863a3ea",
"backend/src/main/java/com/onecall/core/operations_iam/internal/security/EmployeeSessionVerifier.java ef08bf9d0b4921d3da4b93e04ba4e60ff184a3612f5114446c7f8ccb01187e64",
"backend/src/main/java/com/onecall/core/operations_iam/internal/security/OpaqueEmployeeBearer.java eb1e51078b6361203bf9c038df1c0e2487c6bf5dd406b5ace2dc9c26caa8d062",
"backend/src/main/java/com/onecall/core/operations_iam/internal/security/VerifiedEmployeeSession.java 990511899e0d7c0cbfe543816037effd8c66bcbce45ea2094c7c5356e8318d94",
"backend/src/main/java/com/onecall/core/operations_iam/internal/subjectread/DefaultOperationsSubjectReadService.java e66f36e7ac65aa94407f85ed3b30855172d860e02c117e7c37d92f581e438bd9",
"backend/src/main/java/com/onecall/core/operations_iam/internal/subjectread/OperationsSubjectCursorCodec.java 55fae62e843ef835a7fe2de5fd67e0e78b0f9d4af8e5e2142d08b43b74bfbd24",
"backend/src/main/java/com/onecall/core/operations_iam/internal/subjectread/OperationsSubjectReadPersistenceConfiguration.java 7e16dc7dc30f8041e2241a572928e5b5fc67a3882b276325120a6cf65d2d3631",
"backend/src/main/java/com/onecall/core/operations_iam/internal/subjectread/OperationsSubjectReadProperties.java c917ee0f12d97844dfa15dad3ea229955cae9a52049bfe3cafd3d9c147b4f186",
"backend/src/main/java/com/onecall/core/operations_iam/internal/subjectread/OperationsSubjectReadRequest.java 62ab1a5bdeb99b9309dd31d37003d97f845bc1f3e18bc6c87cc4084b760f241d",
"backend/src/main/java/com/onecall/core/operations_iam/internal/trialpolicyread/DefaultOperationsTrialPolicyReadService.java 7ee0f302893066261886a9d7a7e1b30b822aa36b775236fa4c7766315db9302d",
"backend/src/main/java/com/onecall/core/operations_iam/internal/trialpolicyread/OperationsTrialPolicyCursorCodec.java cf48a37e6680894df2ba41172d07d7ddf83cea7c9612ab73d84d13ba9df718bf",
"backend/src/main/java/com/onecall/core/operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadConfiguration.java 80c75b7291452b6e2116c6b8179ddbbd7dddfda5c4a4267ef6ba625e837b5cb4",
"backend/src/main/java/com/onecall/core/operations_iam/internal/trialpolicyread/OperationsTrialPolicyReadRequest.java b8e13d8b5107024e85ee8ea00d93d81107fa06749b7d3ca82f26392bcb427a32",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/CatalogDraftRequestBinder.java 50c71051bb2e4ab1e9d7e1a6e0fb709016940f16f6c7e5210c1b1f6322e81c83",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsActivationReadController.java 53e36835bb13dba7f80ac02f6c0d40d670be74d917424d04e444af2a5600c80d",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsAuditReadController.java 077fdfe0e6820c5ea9d12a50ce8ace3304e24fd151fa10007c464858df6135ed",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsBoundaryFilter.java 5c2adb3ce8b00ee9004b523dce95d443bdd92583f58e13586c0e573c81c2bc3e",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsCatalogDraftController.java 0402703c5024db6b58a78e570e9da518f68110d3f3b8766d6cc160790efb9b0f",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsCatalogProductReadController.java dbe57748fad19dfc2b04d5d7add9f7ad613333020bdfe75d84fd3a9a8b388e9f",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsCatalogVersionController.java 5e04236630271a447783ea294252bc063cb146f7c434211113533d5ad120b365",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsIvrSessionReadController.java a052f257bb92ffb3a05118edae1ba920d35767a1efef8f14699835d7af7103ce",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsOrderReadController.java 6c980ca809070bf5120522085630bc493ffcb1892722c87b43331f0c5c9f04bf",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsProblemWriter.java 2a1609c96707d1a8be0cb6d11aae8a04df29868163c73964298b3571e5b01256",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsRequestPrincipal.java bca09da6465b390cb4fe58b50e003f90c9803ebefdcad58daa08c96f2566dcdd",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsSubjectLifecycleJsonBinder.java 02f0a5a12d2d89b147edc12a2e900c4177938efcad2a74dede28e49f1a79bc1b",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsSubjectReadController.java b469885f288bbfa736fe8a911ad57c736c18239f624d80e6b9757bd8db6f7c5d",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsSubjectsController.java 8724b0433d473cf6051de72730686b750c050d96953771de1e3ed94c40887ea4",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsTrialPolicyReadController.java 68ba06a5486392a89b0573dc0d8902ec0672a161b0742e3372f55c65af841e70",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsTrialPolicyWriteController.java a719865b8730ca606d208fe6f04a3b3a8ada5fcf6d18109a2bc13ae29ed33bf6",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/OperationsWebConfiguration.java fac7123469f705976331d9a72af33eeab9fd3074491cc174b12ae2360f3b8d06",
"backend/src/main/java/com/onecall/core/operations_iam/internal/web/TrialPolicyWriteRequestBinder.java 606f4ec9eaad32748a9f9e8b93317620522204380c708fa1e1dba6cd6bce8181",
"backend/src/main/java/com/onecall/core/operations_iam/operationscommand/OperationsCatalogDraftCommand.java a5aa352cec32377ceca1826948ce1ea0a2e8a6f42e0a0be549fadb02940a5139",
"backend/src/main/java/com/onecall/core/operations_iam/operationscommand/OperationsCatalogSaleCommand.java a99c6c711644fe4e9dcdae32b77e256108ec86a66d11dc47a73f36c5b8985b91",
"backend/src/main/java/com/onecall/core/operations_iam/operationscommand/package-info.java fbfa75f83eef307f9458a2202b80bbf2cebd91335f34f4ed7d512ac18c762c6d",
"backend/src/main/java/com/onecall/core/operations_iam/package-info.java 09574d6dd730fc57426f0828ed9ce3827bae5ff3de11b0d24df5e02ef6758eac",
"backend/src/main/java/com/onecall/core/operations_iam/subjectlifecycle/OperationsSubjectLifecycleService.java 34df02f1f89f178f7693e7ca5a18f12d8dd48e7a418585dc635b4193e1414041",
"backend/src/main/java/com/onecall/core/operations_iam/subjectlifecycle/package-info.java 20ee68689125f2cc017701dd95596e0fbb06367e5b4d9af3703d02d7cc594786",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsActivationReadPorts.java 74fbecc4a4d3f5141fda28162deb33d5baa66d61ff0caf8a74ca005d391964a3",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsActivationReadService.java 6fca57492b08a4001f3edbae574fde04d0338d7a30025b993e867e33da1e6205",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditAccessEventPort.java e5c980ef1c41b271a7663861c787b5955853da3cb580ad84c430b4124b65e43a",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditReadPorts.java a24419ba121a1abf5b62a5a85132edd2411b3ad334525453d73776f6729df95c",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsAuditReadService.java 257a760ed5017d470d5d90ef1006c2bf1896c672c9ae6a703303e4251bd6e256",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsCatalogProductReadPorts.java ed8da079f7c9e06ba7132fa85bbabc966a69110572a26a6500017cc627348cc7",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsCatalogProductReadService.java 86c5b73e86ae930fe622782caa8d4d55672329a305dc89415e28bbd93cb7bccb",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsIvrSessionReadPorts.java 2c204ebad08d12b7da02493bb770a6cb3f186156de419327d14f14a6c56931f4",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsIvrSessionReadService.java 5736f8112a1f47c99d3d9af5d311313fb8b6b681dffbb04ae556377d921de026",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsOrderReadPorts.java ab1b1e59352bb61014a6eec8810e041d65dd6647a04c2a6468c5ab2f1f57e209",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsOrderReadService.java d90cfe9d5ecd216d7ba3bb01424e5bf1629bd90eb3e3a367ea8c7522ce19c713",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsReadContext.java 30d63b98111356ba4a5063fd65172a93e7141bd457f3230e1fca7e397cc42fb4",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsSubjectReadPorts.java 4c0fba5dccaaf6ca8bbe858b85c3450928c531d08a4b724b015df034cbb4592b",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsSubjectReadService.java d4acabf31ee1cbfb3cfb2c8c3b3cb79cd9524803954580fa70d7c40eb8a77ce9",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsTrialPolicyReadPorts.java 0e80f4233e7ef27a29f742765732db8ee0d133250cb1c8c986df8c6c4e20db06",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/OperationsTrialPolicyReadService.java 3d856996ff9adc72c689d7de016283722887d296bd37367f7bb5b436a8036bbe",
"backend/src/main/java/com/onecall/core/operations_iam/subjectread/package-info.java 99087378fd57d523eaa8907509b33bebefdc91cc89358af51870717f326ae4c3",
"backend/src/main/java/com/onecall/core/operations_iam/trialpolicycommand/OperationsTrialPolicyCommand.java 07c64822bb731d05870a3e4da85d30ae0dcc03964f0e0fa02db4a625158dc89a",
"backend/src/main/java/com/onecall/core/operations_iam/trialpolicycommand/package-info.java 6e28f7a441af5de1b1a56069da045c77bfb9e53abdad2a6299628316981f1df0",
"backend/src/main/java/com/onecall/core/organization_access/ModuleMarker.java a36cda0bf966df7afce6fed0c53de985e03c61115d199d18a60ae952ba8406ab",
"backend/src/main/java/com/onecall/core/organization_access/package-info.java ea2202b9105fdbbc473f061cf0d8e9aad44cb01fbf10569983dc2406da835db4",
"backend/src/main/java/com/onecall/core/platform_reliability/ModuleMarker.java 307b65386aab09d0683f10af366252ae3e9a93e5d9e1952477f4a43b38f077c0",
"backend/src/main/java/com/onecall/core/platform_reliability/package-info.java b0ce6ae5c04158a94ca755d47bb3b62f5f51f496aac7e26d6be5724bd6f42738",
"backend/src/main/java/com/onecall/core/sharing/ModuleMarker.java 589b7a4083979a7164a66a99164a494843b89ae803b705034fb08857d205cca6",
"backend/src/main/java/com/onecall/core/sharing/internal/admission/DefaultShareAdmissionService.java ab748d5ef2ef908d2f65b53fb9f910ab0bb034ee1935d43d10565c1c12d2304f",
"backend/src/main/java/com/onecall/core/sharing/internal/admission/DefaultShareMediaAuthorizationService.java abb582a1c324452aba1530cc97bb1f6607ad2be6de471af9707ef70cdb161e07",
"backend/src/main/java/com/onecall/core/sharing/internal/admission/DesignatedMobileProofVerifier.java e40db31210763a4230e7c8c27005f49f2c3a4a3f1b174e8d2409c7d33e0d1a7e",
"backend/src/main/java/com/onecall/core/sharing/internal/admission/JooqShareAdmissionRepository.java e98328071d7731d5dc17beae73daa8e317867e4d3eb39b697c447b4425b29731",
"backend/src/main/java/com/onecall/core/sharing/internal/admission/ShareAdmissionCodeVerifier.java 775815cf99025c112bdf23d65e9d6d47d6b5b6b1cac851839d48a8d347013d71",
"backend/src/main/java/com/onecall/core/sharing/internal/admission/ShareAdmissionPolicyProvider.java dd3379563daabcf9f831b656941996f613f33d414a8ad7046285d0444c64d87e",
"backend/src/main/java/com/onecall/core/sharing/internal/admission/ShareAdmissionRepository.java bc6a3745c0cbfcfeb5ea01b3a9f21d501fcdcb1df6f3e8b1ba6642582e27be4b",
"backend/src/main/java/com/onecall/core/sharing/internal/admission/ShareAdmissionSha256Provider.java 753ca4348e36ae0e59a4f89bfba50ce2f1b237bc6e7d5a3dcf799f517024008c",
"backend/src/main/java/com/onecall/core/sharing/internal/admission/ShareAdmissionTicketProvider.java 99e0546cf9a0988f434c4e4eee65003b90299e9f9c069b430ac2d4a62951a061",
"backend/src/main/java/com/onecall/core/sharing/internal/admission/ShareMediaCredentialProvider.java f24cabf7eab2fd733f316aa1e97a72b01c07a06a02ff565492b3af4de78a4b3e",
"backend/src/main/java/com/onecall/core/sharing/internal/application/CustomerShareQueryService.java d825d5f1af12d2f5f2fda1ea09dbb22c620f3bac62d564d97c29e3b2af64ea71",
"backend/src/main/java/com/onecall/core/sharing/internal/application/ShareCursor.java 7a581a59288a9278e717d40ed277a91f13b90018d3659382ab65aac573368a76",
"backend/src/main/java/com/onecall/core/sharing/internal/application/SharePage.java 479600092d49a5f23f3ceeeb50e07d750561e6b885d5fa56eb7714eff07e7903",
"backend/src/main/java/com/onecall/core/sharing/internal/application/SharePageRequest.java 0dc74c3b61d88d54474dbfb2f488664fa6ed378c27cf0c5d10f5654e1dfdbc2f",
"backend/src/main/java/com/onecall/core/sharing/internal/application/ShareQueryDiagnostic.java b116b3c5a57f4d7bb9bdc7a04665c5210780f474f42913a94c8b4eaeb25fb2ff",
"backend/src/main/java/com/onecall/core/sharing/internal/application/ShareQueryException.java c1473ed79d78f23c071d1fc06ec5de1ef91148b30a7ee199bd25bb9843a16d4d",
"backend/src/main/java/com/onecall/core/sharing/internal/application/ShareSummary.java daba1db7b08f179046ceea81d5aab5c7814491c5b352b25441760601ecf20c28",
"backend/src/main/java/com/onecall/core/sharing/internal/application/TrustedShareCaller.java 52c634b1b33d64072e59c86e57d93a8143b384287761cfeeb9e48dcee7fda7e8",
"backend/src/main/java/com/onecall/core/sharing/internal/application/package-info.java 51c2c1bcb34255ee3b31c046d15d79ecc7a928680b3afe69d576610a155e5599",
"backend/src/main/java/com/onecall/core/sharing/internal/command/CustomerShareCommand.java cbd41d15fb13f6772d3dcfba7282a2bf6f7800d49c31e1e4f0824cf5c15d0858",
"backend/src/main/java/com/onecall/core/sharing/internal/command/CustomerShareCommandResult.java 7930b35bab0b43e39146953dda2bc3c99e49bded5144db16ba5d59adbdea3a4d",
"backend/src/main/java/com/onecall/core/sharing/internal/command/CustomerShareCommandService.java fe0d79b151a369ba5226a2a91f76b8485b3719d8ebfadf2572d62849b0ae3403",
"backend/src/main/java/com/onecall/core/sharing/internal/command/ShareCommandCaller.java 9457bb6cfdabbab652b888e78b3aff3dbab704ce2a377d6c9293457d5e705db0",
"backend/src/main/java/com/onecall/core/sharing/internal/command/ShareCommandException.java 92bb4871acf8d8a9de2d28553619e2ec237e92c74acb317e690624ab1b639b18",
"backend/src/main/java/com/onecall/core/sharing/internal/command/package-info.java bba4e90561535fef3c8f81e2c7ce7f7dcbd2701414df870bc7caf378b0cf4308",
"backend/src/main/java/com/onecall/core/sharing/internal/commandservice/DefaultCustomerShareCommandService.java fee79e17d1561a19fe54481c3d876a709e67d28666c4c1eca5ba9cacaa12a6b1",
"backend/src/main/java/com/onecall/core/sharing/internal/credential/MediaPlaybackCredentialAuthority.java 7dbbaaaa8f4562663676be715c02990d0c662d0001ca9718f40301b721b47208",
"backend/src/main/java/com/onecall/core/sharing/internal/credential/MediaPlaybackCredentialCodec.java a30b082e4a87ebec8ca01f75af61830733c6b7f6c24cf042657edc4ba0c855de",
"backend/src/main/java/com/onecall/core/sharing/internal/credential/MediaPlaybackSigningKeyProvider.java e0c9a284db66ff771d2060ddedd738dfe7c98deb093a0262522e9ec7ac2fac35",
"backend/src/main/java/com/onecall/core/sharing/internal/gateway/MediaGatewayConfiguration.java ce84220daa6dea0143ab12f8c6703bc287ad68d92260756e7f1f94a920a47ed6",
"backend/src/main/java/com/onecall/core/sharing/internal/gateway/MediaGatewayFilter.java babcd5ddeddad864814eb7222405965739a9a66279f372c28e5d0cbd330c1e79",
"backend/src/main/java/com/onecall/core/sharing/internal/gateway/MediaGatewayProblemWriter.java 9ca0e5bb47df307ae85d2301454d94df5155e086a2915551b9fbe1b5127fbc11",
"backend/src/main/java/com/onecall/core/sharing/internal/gateway/SingleByteRange.java 1ca901545b809cc5ac1af19f1a9faf0533a0714b9365bb8ec96765ea25faf0d9",
"backend/src/main/java/com/onecall/core/sharing/internal/keysource/FileMediaPlaybackSigningKeyProvider.java 3a58b091860ddb40e15e2620099341e1769f20aacd9849a570a69e4c0acf78fc",
"backend/src/main/java/com/onecall/core/sharing/internal/keysource/MediaPlaybackKeyBundleParser.java c54d653a9ac9e55de860b2b6638127db0741dcbcb2c977c0578774e44f250122",
"backend/src/main/java/com/onecall/core/sharing/internal/keysource/MediaPlaybackKeySourceConfiguration.java b15b3796b3bb54ae277625f4cbd34b4eafddc67faee22bfbd1a84372a3ca5e5a",
"backend/src/main/java/com/onecall/core/sharing/internal/keysource/TencentSsmMediaPlaybackSigningKeyProvider.java b481cda71ef7943eed41a26479e722d8fe5d5a0f09d2b0f719e056da5e08a12c",
"backend/src/main/java/com/onecall/core/sharing/internal/keysource/TencentSsmSecretStringClient.java 639dc952f6bfc587ef2bbd6e61eb7040c9126fa106ef065e6d1a2a7e66589f7c",
"backend/src/main/java/com/onecall/core/sharing/internal/persistence/JooqPublicShareQueryRepository.java 2ce3f1be0d298e75336188106e9e16e36884479d3d632541be8b3e04020bd09e",
"backend/src/main/java/com/onecall/core/sharing/internal/persistence/JooqShareQueryRepository.java 483c1a37b18ce2818d216e16fe2e16c75a8b311e33d95a185b3c49d51cd9cf87",
"backend/src/main/java/com/onecall/core/sharing/internal/persistence/JooqSharingCommandRepository.java 49ec3dcfb87b595a31ecee88f99e941cb2c78ead3560f40a270407ee8c84d2ba",
"backend/src/main/java/com/onecall/core/sharing/internal/persistence/PublicSharePersistenceConfiguration.java 14d4b1788f7e44634621aa1b09ca800f716e313a30fb54da8f4e773fedf45daa",
"backend/src/main/java/com/onecall/core/sharing/internal/persistence/PublicShareQueryRepository.java 7662e6beaa7b2f43b707b6e9efb8db2f2b101d2599eefa557d44509d81bc0260",
"backend/src/main/java/com/onecall/core/sharing/internal/persistence/ShareAdmissionPersistenceConfiguration.java 0f6a58f384ae6236bd1878326cdb8c7a5585fa005ed5679ba3efd636a8d663ac",
"backend/src/main/java/com/onecall/core/sharing/internal/persistence/ShareQueryRepository.java 83d0ff063808f9d18a92386f74c9bbabc69450af4ae0dd90ca20e39957f92030",
"backend/src/main/java/com/onecall/core/sharing/internal/persistence/SharingCommandPersistenceConfiguration.java 481d68d3c13ff0f734e7680d5d5b1b75ab34e1449f422aa151e18ff661920d4d",
"backend/src/main/java/com/onecall/core/sharing/internal/persistence/SharingCommandPersistenceProperties.java 25fcd0600902d9a75986495516733a76144eac7f9e4e651be50d8eacf9451663",
"backend/src/main/java/com/onecall/core/sharing/internal/persistence/SharingCommandRepository.java 7880395403cc80de38104814d3322e168f9f5095a9bdcb2dfdb1fe2c4810bc42",
"backend/src/main/java/com/onecall/core/sharing/internal/persistence/SharingPersistenceConfiguration.java 43b3a7e370a5042486f75374dab78e95057e24c00a09ebd80fc18369c0c3c283",
"backend/src/main/java/com/onecall/core/sharing/internal/persistence/SharingPersistenceProperties.java d400ee193b3f25bc79b528f2ee732483abd3b143f5d798cecf19424ac267f6c7",
"backend/src/main/java/com/onecall/core/sharing/internal/playback/ControlledMediaReader.java 983e51a1fd9b774d548ef11eb5a48d5d7fdd6ff1fcf011ee640e3ae581c4219c",
"backend/src/main/java/com/onecall/core/sharing/internal/playback/MediaCredentialVerifier.java f4c90a4407a4deb67e9480bd362502c232eaac2be2bd4794c33c39aed5daad07",
"backend/src/main/java/com/onecall/core/sharing/internal/playback/MediaPlaybackConfiguration.java f92db751676b52e6dfa9e07538119671d817dc39867f259ac8e8bb636f2c6762",
"backend/src/main/java/com/onecall/core/sharing/internal/playback/MediaPlaybackService.java 1b3b4ef2fcc3baa9da4390a6700e979444b88e228db3463b37f27fc714efc7b6",
"backend/src/main/java/com/onecall/core/sharing/internal/playback/OpaquePlaybackCredential.java dec333ab3364bd28fe577c797788b694dc752a702e1f2b78f2852f005b4e0591",
"backend/src/main/java/com/onecall/core/sharing/internal/playback/PlaybackStateReader.java acf6077c3476c7573ef9ca14c2ede07a24e0beb161551ff3987ab7961a24cd81",
"backend/src/main/java/com/onecall/core/sharing/internal/playback/SharingPlaybackStateReader.java 3914d3e7e6a07c173d2908b40667fb87e5223ee39330e743f1dfb29e40dd12e4",
"backend/src/main/java/com/onecall/core/sharing/internal/playback/VerifiedMediaClaim.java 8fd3bbbb84ac12cbbd81027199daadc00cc5c55d98014d7e59aa1c8d00bce549",
"backend/src/main/java/com/onecall/core/sharing/internal/provider/CapabilityTokenProvider.java d7eb4c18a18366b53ecf33034fca14a7fe43ca758018c4dd1bebb95701b7118a",
"backend/src/main/java/com/onecall/core/sharing/internal/provider/DesignatedMobileBindingProvider.java c45bee652e212852e45c27fdf93a9930bf7b20dc10b726d755d3ebb8d22409c7",
"backend/src/main/java/com/onecall/core/sharing/internal/provider/ExtractionCodeMaterial.java 1698cc785f80ccbbf9e93ad00256cf1144540a5123104ee061ebfa21a9203b20",
"backend/src/main/java/com/onecall/core/sharing/internal/provider/ProviderResult.java 676cb1a795ed6ab3ab7a72a82b0059e6595ac5c77e4d18c2d7827d5eeee18641",
"backend/src/main/java/com/onecall/core/sharing/internal/provider/Sha256Provider.java ec82993d4a20ec1016773130aa4e435a991741c8b582fe5ce008b569034f1aff",
"backend/src/main/java/com/onecall/core/sharing/internal/provider/ShareCreationPolicyProvider.java 92946571f23cf7ce55e11e792ded92a954384a5cb687543504a6aa7e8a3a5f79",
"backend/src/main/java/com/onecall/core/sharing/internal/provider/ShareExtractionCodeProvider.java d4d3653cdbf08bd666fcf34135c1b577262aa809bb67d92d65849cc9eff629b0",
"backend/src/main/java/com/onecall/core/sharing/internal/provider/ShareRotationPolicyProvider.java e7188679def45e0ae076e03d201fba57b660a63d5c80240fe4f4be518c6dda95",
"backend/src/main/java/com/onecall/core/sharing/internal/publicadmission/MediaAuthorizationRequest.java 35bd54e6c5e6a62f846b3ea96e1caf3762c0306f38c0bcb4fe1b150927314001",
"backend/src/main/java/com/onecall/core/sharing/internal/publicadmission/ShareAdmissionCapabilityToken.java d7bb8b57b42daae56a8d76de5ef7413fd46fcde3f6b84d59d0cdfbe877b1cd3b",
"backend/src/main/java/com/onecall/core/sharing/internal/publicadmission/ShareAdmissionException.java 59ed146889e158e432f7e797e278580071751cabfeb953e98a95d0fbe8d17144",
"backend/src/main/java/com/onecall/core/sharing/internal/publicadmission/ShareAdmissionJsonBinder.java 82cf549b0e30c2ccbf16960bf6d822ccb2bb12e7a3316a650ab0badfcade23fc",
"backend/src/main/java/com/onecall/core/sharing/internal/publicadmission/ShareAdmissionRequest.java 83d8d6a9c2f30708ad3506589597c6489ca56ccc597d9e96a7afd148160eaefe",
"backend/src/main/java/com/onecall/core/sharing/internal/publicadmission/ShareAdmissionService.java f87cf252e7ea751f3c63c3d40a72861470f0a9dc7bb33ec6066842d07ecbb292",
"backend/src/main/java/com/onecall/core/sharing/internal/publicadmission/ShareAdmissionView.java 9c0c1cff0d2a3dec6009c51923a9a7fa42dd81523079731b42bcab1e78e6f240",
"backend/src/main/java/com/onecall/core/sharing/internal/publicadmission/ShareMediaAuthorizationService.java 2efd95096e12e159d084f4d439944446b26c501efc943fa00d7948560012f6ba",
"backend/src/main/java/com/onecall/core/sharing/internal/publicadmission/TrustedShareAdmissionCaller.java 001c62ab809b4341a8c308b8aea2c3282419c1c277f26f53407eff89e963f6c5",
"backend/src/main/java/com/onecall/core/sharing/internal/publicadmission/package-info.java 01f782526937e05ae6a07cde945f516c877333b05fac9517d71771c4074885a6",
"backend/src/main/java/com/onecall/core/sharing/internal/publicquery/OpaqueCapabilityToken.java 2c48379237df2735b3e34bd919239de1d4b1a6ef9a54abb75bf04e8a8993d891",
"backend/src/main/java/com/onecall/core/sharing/internal/publicquery/PublicShareQueryException.java bff003c2ce788f364173ba201a5149f9a76ecdc4d771ec1033255b0a61997537",
"backend/src/main/java/com/onecall/core/sharing/internal/publicquery/PublicShareQueryService.java 3f5b03800d6a73afc008dd88baaded746e810d15935e11211573a6a12f47987c",
"backend/src/main/java/com/onecall/core/sharing/internal/publicquery/PublicShareView.java f996561a55a27cf20e487c31ccf70dcd518f2dacb747f7fed3f220fdd434daa0",
"backend/src/main/java/com/onecall/core/sharing/internal/publicquery/package-info.java ca3ec2020b9130226acbf6950db0b99b0a17f3b7172ac44338fbaecae4fef8f5",
"backend/src/main/java/com/onecall/core/sharing/package-info.java aa27cf807a442eed6d6675d2740d8f22c8501663655a9a328e51d9f69926c717",
"backend/src/main/java/com/onecall/core/subject_number/ModuleMarker.java 761a9b920cd979ad6496c4730541ba6594a57c58a105309204551b7b0fe5d6d0",
"backend/src/main/java/com/onecall/core/subject_number/customerclaim/CustomerSubjectClaimService.java 9d3b313d7738fe0d29d240e6c9a91e842aa965d4afd187c497b753f93fa3c31d",
"backend/src/main/java/com/onecall/core/subject_number/customerclaim/SubjectClaimException.java 3c90b438fee661e1a02085fb1668a67317a35163e2cf19a8d1c3b0262b615f24",
"backend/src/main/java/com/onecall/core/subject_number/customerclaim/package-info.java f3c498f9f7a5d73af278a92811647ffabf69cf092d5fee4b8afcda77ea62fff4",
"backend/src/main/java/com/onecall/core/subject_number/customerquery/CustomerBusinessNumberReader.java 691d5855f76762f72fb2f916c5db01243775677557b125b89b21ada9afd2fe97",
"backend/src/main/java/com/onecall/core/subject_number/customerquery/package-info.java eb3926dff8bcf6a3c1bd830550a37363911883a02a74767c790503d735cf1e43",
"backend/src/main/java/com/onecall/core/subject_number/customersubjectquery/CustomerSubjectAccessReader.java a18b369c1b50a484625ee5ca0a84d738c4d1fa6cda5bf623612c086deb3b070c",
"backend/src/main/java/com/onecall/core/subject_number/customersubjectquery/package-info.java a672dbc578eb43b7be1cfd0972a8f33fd19c9ed82750630975018430a5435106",
"backend/src/main/java/com/onecall/core/subject_number/internal/claim/DefaultCustomerSubjectClaimService.java 6c24a8dedc71644349430a4e207b9665a584d670fe422c24d07a1e61b0e5b6a9",
"backend/src/main/java/com/onecall/core/subject_number/internal/claim/JooqSubjectClaimRepository.java 6131cf77dabb7e49efffd4fe60c2a487d224ca4ab6c3a350cea69f73b6f9e34a",
"backend/src/main/java/com/onecall/core/subject_number/internal/claim/SubjectClaimPersistenceConfiguration.java a020b69003dde0df15eee9ef471ed210439c83f63a616a9f77be08b9cc51753a",
"backend/src/main/java/com/onecall/core/subject_number/internal/claim/SubjectClaimPersistenceProperties.java bfa2bb4bcb8449e183a559bc8c4f7e341eb0dbe635fa1ea3fe5e9dfc810aac9a",
"backend/src/main/java/com/onecall/core/subject_number/internal/claim/SubjectClaimProofVerifier.java 54ec29c5b5a0e8ca248f792e066032409d06785e1927f5a0e30fac385909e9c0",
"backend/src/main/java/com/onecall/core/subject_number/internal/claim/SubjectClaimProviderResult.java 2eb58481e1656684de18f28bc363282bf927c33364346ebf450df899795c712e",
"backend/src/main/java/com/onecall/core/subject_number/internal/claim/SubjectClaimReferenceCipher.java 335d4f6e27731f5c3927d13460c01b6510aaf22bb0e8b2081d4232e535253aa2",
"backend/src/main/java/com/onecall/core/subject_number/internal/claim/SubjectClaimRepository.java 57141c0764e8250469b57fb43a7b66bb6fe70342d70609d49ba54ef98984b2da",
"backend/src/main/java/com/onecall/core/subject_number/internal/claim/SubjectClaimVerificationReference.java 8939b8401ecebcd3d4cb659c38971bdcdf381a88d710b7277a0caca661f50508",
"backend/src/main/java/com/onecall/core/subject_number/internal/customerquery/CustomerBusinessNumberQueryConfiguration.java b3f8dac627909ec238ae13770ef13fecbc310ed2d213bbfdcac4d9dcf1198bc9",
"backend/src/main/java/com/onecall/core/subject_number/internal/customerquery/JooqCustomerBusinessNumberReader.java 3336a48affd74e6aacf5597c97e25f1f6bad83ba02b7f3f79cbb56b4837f10a2",
"backend/src/main/java/com/onecall/core/subject_number/internal/customerquery/JooqCustomerSubjectAccessReader.java 239cf223fe07b68ee0fadf59509c75abbe2fb98fde9080f40606bd4c9d691c2d",
"backend/src/main/java/com/onecall/core/subject_number/internal/operationsread/JooqOperationsSubjectReader.java f037197285a7d27638eceaf5ad13541bf5c5465f0d1e79618005deb2313aa1fa",
"backend/src/main/java/com/onecall/core/subject_number/package-info.java 7785c2b828aea48eb8c768088c04841d70201b29409eccefffcb03983fea9616",
"backend/src/main/resources/application-persistence.yml 9ebff8eef793433356997bd9472c2a17f4690f490c2d1d4df0fc501f0ed82efc",
"backend/src/main/resources/application-web.yml cb523d92cfd01018699d551e977ec7cab1144d19da12b892d8c96139de02080d",
"backend/src/main/resources/application.yml 0c048bbd592c904af067ea42c8ddd736b38543e3a7b2b3316eaff4a145bd1d15",
"backend/src/main/resources/db/migration/V001__platform_schemas_roles_idempotency_outbox_audit.sql 946a0a13e07a4bfe583587a8cf5b1a24c56e3dcfb8cfeca2e28e84427cf81045",
"backend/src/main/resources/db/migration/V002__identity_organization_and_employee.sql 534a0a06c9520856ef555275100e8b8a194de80556b336f6ed4c984c3d9795d5",
"backend/src/main/resources/db/migration/V003__subject_number_and_claim.sql 1d3ffb5ffd60d1be5f85b93b87f52c727e7b43dad5929280123cc567ab873fb1",
"backend/src/main/resources/db/migration/V004__catalog_order_and_payment.sql a7ba7a8cbaf5eecaf04f117b53c1b4bfd31c31b04e9432984d6c108b6e496edc",
"backend/src/main/resources/db/migration/V005__ivr_task_session_call.sql 2f4cdef48fd5b1cec9b5f4479e99df3359073c94bf2c45cbc5b2cf8e87ba9310",
"backend/src/main/resources/db/migration/V006__trial_entitlement_issuance_reservation_usage.sql 830ed14c0acab61bb2ce74fd2f3a314239fc133ef59b76d53b08e1f95f36c475",
"backend/src/main/resources/db/migration/V007__activation_and_consent.sql bd919cf367f6713d26c7e6f1f7148e81d275c838e5e307cde13ebd014e17d659",
"backend/src/main/resources/db/migration/V008__evidence_media.sql 2ea0c6fd2be335fddb566ce4c02fae29a0f76656538cef3592b75ca880468e7e",
"backend/src/main/resources/db/migration/V009__sharing.sql ac150576208a8ee3a44fdc111f00cc63ff03f6da8105fe01bade64e30c77b3ae",
"backend/src/main/resources/db/migration/V010__sharing_role_least_privilege.sql fadd30a3c058c8847d734f83b22af3a93b2c79ab92cba1b0d1a8a547e5f4a343",
"backend/src/main/resources/db/migration/V011__sharing_public_read_least_privilege.sql f5fddaf46a4a24bec427e5978364aa585f695b4ee9d03d5deb759eef0930e17b",
"backend/src/main/resources/db/migration/V012__sharing_admission_least_privilege.sql 13e6ae056134cd48b2fa8d840119a3268efe8bfc178d4fee24e7e3feac46f828",
"backend/src/main/resources/db/migration/V013__evidence_media_reader_role.sql 691f9a773e1a4c2d5f8c46b1be18515e1dccdbeadacfd15c5d113fcf1878e9f6",
"backend/src/main/resources/db/migration/V014__database_runtime_acl_rbac_hardening.sql e0e97abcc86a9e9db354e44f33925f336b3266b267cf7107e821e2420668b85a",
"backend/src/main/resources/db/migration/V015__customer_business_number_read_privileges.sql 1697a69fd39a61a9f8f7e0c1d2d699deda965840b58f7ff9937308f5670191c3",
"backend/src/main/resources/db/migration/V016__customer_subject_detail_read_privileges.sql 988a9876943ae07a32210bc0380128294fc823817f5b6c3d4a44a28dfdd4696f",
"backend/src/main/resources/db/migration/V017__customer_evidence_read_privileges.sql 57f1cac30dabdaee3e08fd43baaf6e696b453473ee8753f4c5da44cb0ecafbad",
"backend/src/main/resources/db/migration/V018__evidence_role_ivr_association_read_privileges.sql 892c607787c7bfeb0e8eed0a6235f14563fab515872ee6558263e2feada84817",
"backend/src/main/resources/db/migration/V019__customer_catalog_offer_read_privileges.sql 32fc494347cb88acca8b8f3d882cef5d357d76195e501df45cad056f9b50659e",
"backend/src/main/resources/db/migration/V020__customer_order_read_privileges.sql 804c46dda94cdfdf609b16057200fe5a9a526f288ef291ad82fc71edeeaf19dd",
"backend/src/main/resources/db/migration/V021__audit_access_event.sql 03085c9eb7e1c667fd96237088cdcd4f2c7946024b321425efdb87fa30eadd75",
"backend/src/main/resources/db/migration/V022__operations_trial_policy_drafts.sql b54a022c6afd98192136c6dc47e8010614799cafc79139cde4eb118f77352f8b")) + "\n";
    private static final String CURRENT_MANIFEST_HASH = "4efa8c18303939f9828c4bc9575ad64fc17ba77a10882cf2032a874e9e37cd71";
    public static boolean isNewTestIdentity(String identity) {
        if (IvrInboundResolveBoundaryTests.isNewTestIdentity(identity)) return true;
        return List.of(
                "com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemanticsTests#",
                "com.onecall.core.ivr.internal.customeroutboundtask.CustomerOutboundCallTaskServiceTests#",
                "com.onecall.core.ivr.internal.customeroutboundtask.JooqOutboundCallTaskRepositoryTests#",
                "com.onecall.archtests.CustomerOutboundCallTasksWebTests#",
                "com.onecall.archtests.CustomerOutboundCallTaskConfigurationTests#",
                "com.onecall.archtests.architecture.CustomerOutboundCallTaskBoundaryTests#",
                "com.onecall.core.subject_number.internal.outboundtaskdisplay.OutboundTaskBindingDisplayTests#",
                "com.onecall.core.activation_consent.internal.outboundtasklock.OutboundTaskActivationLockTests#",
                "com.onecall.archtests.container.CustomerOutboundCallTasksIT#",
                "com.onecall.archtests.container.CustomerOutboundCallTaskConcurrencyIT#",
                "com.onecall.archtests.container.CustomerOutboundCallTaskCancellationIT#",
                "com.onecall.archtests.container.OutboundTaskCancelIdentitySchemaIT#")
                .stream().anyMatch(identity::startsWith);
    }
    public static boolean isNewProductionPath(Path path) {
        if (IvrInboundResolveBoundaryTests.isNewProductionPath(path)) return true;
        String name = path.toString().replace('\\','/');
        return NEW_PRODUCTION.stream().anyMatch(name::endsWith);
    }
    private static final String PA50_DOC_HEADING = "## PA50 Current Outbound-Call Task Cancellation Boundary — 2026-12-10";
    private static final String PA49_DOC_HEADING = "## PA49 Current Provisioning and Trial-Policy Write Boundary — 2026-12-04";
    private static final String PA50_DOC_OVERLAY_HASH = "e5b364fcf47fb21ea7bbdf6415d468a9ae91a93b839f2141beeceb3183fa215d";
    private static final Map<String, List<String>> PA50_DOC_HASHES = Map.of(
            "README.md", List.of("54e0239ba1caa9c928648bfb54b36483f3829665f4d4707d15490b2cbefb7344", "913709e8ed49c39f897412cdfac7ea55a114644c08116732beda66f555a5d4db"),
            "pa25-production-database-identity-provisioning-runbook.md", List.of("e79688d720e2abe92a7ffc3e44aabe4eaa86dabbd736221bf0109da454f764c4", "c2428d180a55be7a971df73905ba46c121f8307b1f19753fcc69f023e46dc7cc"));
    private static byte[] preS3Documentation(Path path, byte[] bytes) {
        List<String> pins = PA50_DOC_HASHES.get(path.getFileName().toString());
        String incomingHash = hash(lf(bytes));
        if (pins != null && (incomingHash.equals(pins.get(1)) || path.getFileName().toString().equals("README.md") && incomingHash.equals(INVERSES.get("README.md").originalHash()))) return lf(bytes);
        bytes = IvrInboundResolveBoundaryTests.prePa51Source(path, bytes);
        if (pins == null) return bytes;
        String text = new String(bytes, StandardCharsets.UTF_8).replace("\r\n", "\n");
        String actual = hash(text.getBytes(StandardCharsets.UTF_8));
        if (actual.equals(pins.get(1)) || path.getFileName().toString().equals("README.md")
                && actual.equals(INVERSES.get("README.md").originalHash())) return text.getBytes(StandardCharsets.UTF_8);
        assertThat(actual).as(path + " exact PA50 S3 document").isEqualTo(pins.getFirst());
        int start = text.indexOf(PA50_DOC_HEADING), end = text.indexOf(PA49_DOC_HEADING);
        assertThat(start).isNotNegative().isEqualTo(text.lastIndexOf(PA50_DOC_HEADING));
        assertThat(end).isGreaterThan(start).isEqualTo(text.lastIndexOf(PA49_DOC_HEADING));
        assertThat(hash(text.substring(start, end).getBytes(StandardCharsets.UTF_8))).isEqualTo(PA50_DOC_OVERLAY_HASH);
        byte[] predecessor = (text.substring(0, start) + text.substring(end)).getBytes(StandardCharsets.UTF_8);
        assertThat(hash(predecessor)).as(path + " independently pinned PA49/S1 predecessor").isEqualTo(pins.get(1));
        return predecessor;
    }
    public static byte[] prePa50Source(Path path, byte[] bytes) {
        String incoming = hash(lf(bytes));
        String inputName = path.toString().replace('\\','/');
        if (INVERSES.entrySet().stream().anyMatch(entry -> (inputName.endsWith(entry.getKey()) || !inputName.contains("/") && entry.getKey().endsWith("/"+inputName)) && incoming.equals(entry.getValue().originalHash()))) return lf(bytes);
        bytes = preS3Documentation(path, bytes);
        String name = path.toString().replace('\\','/');
        var candidate = INVERSES.entrySet().stream().filter(entry -> name.endsWith(entry.getKey()) || !name.contains("/") && entry.getKey().endsWith("/" + name)).toList();
        if (candidate.isEmpty()) return bytes;
        assertThat(candidate).hasSize(1);
        Inverse inverse = candidate.getFirst().getValue();
        String text = new String(bytes, StandardCharsets.UTF_8).replace("\r\n","\n");
        if (hash(text.getBytes(StandardCharsets.UTF_8)).equals(inverse.originalHash())) return text.getBytes(StandardCharsets.UTF_8);
        assertThat(hash(text.getBytes(StandardCharsets.UTF_8))).as(name + " exact PA50 input").isEqualTo(inverse.currentHash());
        for (String[] change : inverse.changes()) {
            assertThat(text.indexOf(change[0])).isNotNegative().isEqualTo(text.lastIndexOf(change[0]));
            text = text.replace(change[0],change[1]);
        }
        assertThat(hash(text.getBytes(StandardCharsets.UTF_8))).isEqualTo(inverse.originalHash());
        return text.getBytes(StandardCharsets.UTF_8);
    }
    public static String preS3Pa25(String source) {
        if (!hash(lf(source.getBytes(StandardCharsets.UTF_8))).equals("8e6b7df6b00e7a5eec9e0e19ecde6157c19a7f30b5c4a2456e88004b57f51c6c"))
            source = new String(IvrInboundResolveBoundaryTests.prePa51Source(Path.of("ops/postgresql/pa25-runtime-identities.sql"), source.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
        String text = source.replace("\r\n", "\n");
        assertThat(hash(text.getBytes(StandardCharsets.UTF_8))).isEqualTo("8e6b7df6b00e7a5eec9e0e19ecde6157c19a7f30b5c4a2456e88004b57f51c6c");
        for (String[] change : List.<String[]>of(
                new String[]{"  [\"operations_iam_role\",\"routine\",\"audit.append_access_event(uuid,timestamp with time zone,text,text,uuid,text,text)\",\"\",\"EXECUTE\",\"audit_owner\",false],\n  [\"ivr_role\",\"column\",\"ivr.outbound_call_task\",\"cancel_idempotency_key\",\"UPDATE\",\"ivr_owner\",false],\n  [\"ivr_role\",\"column\",\"ivr.outbound_call_task\",\"cancel_request_fingerprint\",\"UPDATE\",\"ivr_owner\",false]\n", "  [\"operations_iam_role\",\"routine\",\"audit.append_access_event(uuid,timestamp with time zone,text,text,uuid,text,text)\",\"\",\"EXECUTE\",\"audit_owner\",false]\n"},
                new String[]{"  [\"022\",\"V022__operations_trial_policy_drafts.sql\",-1778894221,\"operations trial policy drafts\"],\n  [\"023\",\"V023__outbound_task_cancel_identity.sql\",-572904005,\"outbound task cancel identity\"]\n", "  [\"022\",\"V022__operations_trial_policy_drafts.sql\",-1778894221,\"operations trial policy drafts\"]\n"},
                new String[]{"        ) OR (SELECT count(*) FROM public.flyway_schema_history) <> 23 THEN\n", "        ) OR (SELECT count(*) FROM public.flyway_schema_history) <> 22 THEN\n"},
                new String[]{"        IF jsonb_array_length(expected_resolved) <> 452\n            OR (SELECT count(DISTINCT value) FROM jsonb_array_elements(expected_resolved)) <> 452 OR EXISTS (\n", "        IF jsonb_array_length(expected_resolved) <> 450\n            OR (SELECT count(DISTINCT value) FROM jsonb_array_elements(expected_resolved)) <> 450 OR EXISTS (\n"},
                new String[]{"        IF jsonb_array_length(coalesce(actual_acls, '[]'::jsonb)) <> 452 OR EXISTS (\n", "        IF jsonb_array_length(coalesce(actual_acls, '[]'::jsonb)) <> 450 OR EXISTS (\n"})) {
            assertThat(text.indexOf(change[0])).isNotNegative().isEqualTo(text.lastIndexOf(change[0]));
            text = text.replace(change[0], change[1]);
        }
        assertThat(hash(text.getBytes(StandardCharsets.UTF_8))).isEqualTo("5e7eab16f9d86773204323d086d8fe5062456d23ad5e2e42ed99ea9e9ff9eadc");
        return text;
    }
    @Test void publishesOnlyThreeNarrowOwnerInterfacesWithoutModuleCycle() {
        var modules = ApplicationModules.of(OneCallApplication.class); modules.verify();
        assertThat(modules.stream().mapToLong(module -> module.getDirectDependencies(modules).uniqueModules().count()).sum()).isEqualTo(19);
        assertThat(modules.getModuleByName("ivr").orElseThrow().getNamedInterfaces().getByName("customer-outbound-task")).isPresent();
        assertThat(modules.getModuleByName("subject_number").orElseThrow().getNamedInterfaces().getByName("outbound-task-binding-display")).isPresent();
        assertThat(modules.getModuleByName("activation_consent").orElseThrow().getNamedInterfaces().getByName("outbound-task-activation-lock")).isPresent();
        assertThat(com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.class.getDeclaredMethods()).extracting(java.lang.reflect.Method::getName).containsExactlyInAnyOrder("create","get","cancel");
    }
    @Test void pinsPrePa50ProductionResourceManifestAndRejectsInverseTamper() throws Exception {
        assertThat(hash(PRE_MANIFEST.getBytes(StandardCharsets.UTF_8))).isEqualTo("1039e5fce9029303a4ed70efeebb2827b67f7e98e4bfb0f58bd62f0c010d99bc");
        var old = new ArrayList<String>(); var current = new ArrayList<String>();
        for (String directory : List.of("src/main/java","src/main/resources")) try (var files = Files.walk(Path.of(directory))) {
            for (Path path : files.filter(Files::isRegularFile).toList()) {
                byte[] bytes = Files.readAllBytes(path); String name = "backend/" + path.toString().replace('\\','/');
                if (!IvrInboundResolveBoundaryTests.isNewProductionPath(path)) current.add(name + " " + hash(lf(IvrInboundResolveBoundaryTests.prePa51Source(path,bytes))));
                if (!isNewProductionPath(path) && !name.endsWith("/V023__outbound_task_cancel_identity.sql")) old.add(name + " " + hash(lf(prePa50Source(path,bytes))));
            }
        }
        Collections.sort(old); Collections.sort(current);
        assertThat(String.join("\n",old) + "\n").isEqualTo(PRE_MANIFEST);
        assertThat(current).hasSize(419); assertThat(hash((String.join("\n",current) + "\n").getBytes(StandardCharsets.UTF_8))).isEqualTo(CURRENT_MANIFEST_HASH);
        for (String name : PA50_DOC_HASHES.keySet()) {
            Path path = name.equals("README.md") ? Path.of(name) : Path.of("../docs/operations").resolve(name);
            String text = new String(IvrInboundResolveBoundaryTests.prePa51Source(path.toAbsolutePath(), Files.readAllBytes(path)), StandardCharsets.UTF_8).replace("\r\n", "\n");
            assertThat(hash(text.getBytes(StandardCharsets.UTF_8))).isEqualTo(PA50_DOC_HASHES.get(name).getFirst());
            byte[] predecessor = preS3Documentation(path, text.getBytes(StandardCharsets.UTF_8));
            assertThat(hash(predecessor)).isEqualTo(PA50_DOC_HASHES.get(name).get(1));
            assertThat(prePa50Source(path, text.getBytes(StandardCharsets.UTF_8)))
                    .isEqualTo(prePa50Source(path, predecessor));
            String marker = "\n<!-- PA36 HISTORICAL BODY -->\n\n";
            assertThat(text.indexOf(marker)).isPositive().isEqualTo(text.lastIndexOf(marker));
            for (String bad : List.of("X" + text, text + "X",
                    text.replace(PA50_DOC_HEADING, "PA50 Changed"),
                    text.replace(PA50_DOC_HEADING, PA50_DOC_HEADING + "\n" + PA50_DOC_HEADING),
                    text.replace("**452**", "**453**"), text.replace(marker, ""),
                    text.replace(PA49_DOC_HEADING, "PA49 Changed"),
                    text.replace(marker, marker + marker))) {
                assertThatThrownBy(() -> prePa50Source(path, bad.getBytes(StandardCharsets.UTF_8)))
                        .isInstanceOf(AssertionError.class);
            }
        }
        for (String path : INVERSES.keySet()) {
            byte[] bytes = Files.readAllBytes(Path.of(path)); byte[] corrupt = (new String(bytes,StandardCharsets.UTF_8) + " ").getBytes(StandardCharsets.UTF_8);
            assertThatThrownBy(() -> prePa50Source(Path.of(path),corrupt)).isInstanceOf(AssertionError.class);
        }
    }
    @Test void keepsControllersFreeOfSqlCryptoAndForeignInternalImports() throws Exception {
        try (var files = Files.walk(Path.of("src/main/java/com/onecall/core/customer_iam/internal"))) { assertThat(files.filter(Files::isRegularFile).count()).isEqualTo(62); }
        for (String path : NEW_PRODUCTION) if (path.contains("customer_iam")) {
            String source = Files.readString(Path.of(path));
            assertThat(source).doesNotContain("org.jooq", "java.sql", "javax.crypto", "core.ivr.internal", "Instant.now", "getSession(");
        }
    }
    @Test void enrollsExactSourceCiPomAndXmlIdentityContract() throws Exception {
        String plan = Files.readString(Path.of("../docs/gateflow/pa50-customer-outbound-call-task-foundation-plan.md"));
        String section = plan.substring(plan.indexOf("Existing tests allowed"),plan.indexOf("Migration/CI/build/documentation"));
        var actual = section.lines().filter(line -> line.startsWith("backend/src/test/")).toList();
        registry(actual);
        var matrix = plan.substring(plan.indexOf("### 10.4"),plan.indexOf("## 11."));
        for (String path : REGISTRY) { assertThat(matrix).contains("| `" + path + "` |"); assertThat(Files.isRegularFile(Path.of("..").resolve(path))).isTrue(); }
        for (int index = 0; index < REGISTRY.size(); index++) {
            var missing = new ArrayList<>(REGISTRY); missing.remove(index); assertThatThrownBy(() -> registry(missing)).isInstanceOf(AssertionError.class);
            var duplicate = new ArrayList<>(REGISTRY); duplicate.add(REGISTRY.get(index)); assertThatThrownBy(() -> registry(duplicate)).isInstanceOf(AssertionError.class);
        }
        String sharing = Files.readString(Path.of("src/test/java/com/onecall/archtests/architecture/SharingQueryBoundaryTests.java")).replace("\r\n","\n");
        assertThat(sharing.split(java.util.regex.Pattern.quote("\"catalog_order::customer-order-query\", \"ivr::customer-outbound-task\""),-1)).hasSize(2);
        String original = sharing.replace("\"catalog_order::customer-order-query\", \"ivr::customer-outbound-task\"", "\"catalog_order::customer-order-query\"");
        assertThat(hash(original.getBytes(StandardCharsets.UTF_8))).isEqualTo("9192112831e74ee07747d4796e0896a4def4ed037368aed04393efd5d6eaf9c6");
        String pom = Files.readString(Path.of("pom.xml"));
        assertThat(java.util.regex.Pattern.compile("<include>\\*\\*/[A-Za-z0-9]+IT\\.java</include>").matcher(pom).results().count()).isEqualTo(73);
        assertThat(Files.readString(Path.of("../.github/scripts/ci_validation.py"))).contains("UNIT_CLASSES = 184", "UNIT_METHODS = 1588", "integration_classes\": 73", "integration_methods\": 1024");
    }
    private static void registry(List<String> values) { assertThat(values).hasSize(66).doesNotHaveDuplicates().containsExactlyElementsOf(REGISTRY); }
    private static byte[] lf(byte[] bytes) { return new String(bytes,StandardCharsets.UTF_8).replace("\r\n","\n").getBytes(StandardCharsets.UTF_8); }
    private static String hash(byte[] bytes) { return OperationsTrialPolicyWriteBoundaryTests.sha(bytes); }
    @Test void forbidsCallEvidenceReservationSchedulerAndProviderNetworkWrites() throws Exception {
        for (String path : NEW_PRODUCTION) {
            String source = Files.readString(Path.of(path));
            assertThat(source).doesNotContain("INSERT INTO ivr.call_record", "UPDATE ivr.call_record", "INSERT INTO ivr.inbound_session", "UPDATE ivr.inbound_session", "INSERT INTO evidence.", "UPDATE evidence.", "INSERT INTO entitlement_metering.", "UPDATE entitlement_metering.", "@Scheduled", "ScheduledExecutor", "java.net.http", "java.net.Socket", "WebClient", "RestClient");
        }
        String repository = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/JooqOutboundCallTaskRepository.java"));
        assertThat(repository).contains("task.status='PENDING'", "task.expires_at<=decision.at", "task.expires_at>decision.at", "TASK_REPLACED", "TASK_CANCELLED").doesNotContain("SET status='CLAIMED'", "SET status='COMPLETED'", "appendExpired", "event_type='TASK_EXPIRED'");
    }

    @Test void pinsMinimalV023ChecksGuardIndexGrantAndImmutablePredecessors() throws Exception {
        byte[] bytes = lf(Files.readAllBytes(Path.of("src/main/resources/db/migration/V023__outbound_task_cancel_identity.sql")));
        assertThat(bytes).hasSize(4487);
        assertThat(hash(bytes)).isEqualTo("f797f04e10e7d764f63f98227b9b2b69d540f56482921e94d6815c9db032ed28");
        var crc = new java.util.zip.CRC32();
        new String(bytes, StandardCharsets.UTF_8).lines().forEach(line -> crc.update(line.getBytes(StandardCharsets.UTF_8)));
        assertThat((int) crc.getValue()).isEqualTo(-572904005);
        String sql = new String(bytes, StandardCharsets.UTF_8);
        assertThat(sql).contains("ADD COLUMN cancel_idempotency_key text", "ADD COLUMN cancel_request_fingerprint text", "ck_outbound_task_cancel_pair", "ck_outbound_task_cancel_key", "ck_outbound_task_cancel_fingerprint",
                "WHERE cancel_idempotency_key IS NOT NULL", "BEFORE INSERT OR UPDATE", "SECURITY INVOKER", "SET search_path = ivr, pg_temp", "OLD.status <> 'PENDING' OR NEW.status <> 'CANCELLED'")
                .doesNotContain("SECURITY DEFINER", "GRANT INSERT", "CREATE ROLE", "DELETE FROM");
        for (String line : PRE_MANIFEST.lines().filter(entry -> entry.startsWith("backend/src/main/resources/db/migration/")).toList()) {
            String[] entry = line.split(" ");
            assertThat(hash(lf(Files.readAllBytes(Path.of("..").resolve(entry[0]))))).as(entry[0]).isEqualTo(entry[1]);
        }
        for (String tampered : List.of(sql + "\n", sql.replace("BEFORE INSERT OR UPDATE", "BEFORE UPDATE"), sql.replace("SECURITY INVOKER", "SECURITY DEFINER"), sql.replace("BETWEEN 1 AND 512", "BETWEEN 1 AND 513")))
            assertThat(hash(lf(tampered.getBytes(StandardCharsets.UTF_8)))).isNotEqualTo("f797f04e10e7d764f63f98227b9b2b69d540f56482921e94d6815c9db032ed28");
    }
    @Test void keepsFrozenOpenApiAndExactOutboxPayloadRegistryUnchanged() throws Exception {
        assertThat(hash(Files.readAllBytes(Path.of("../api/openapi/onecall-v1.openapi.yaml")))).isEqualTo("d89f14bad0f98b73835d47562c38a19a175a2c7aeb61bfaf9b2bd73a3b1194a1");
        assertThat(hash(lf(IvrInboundResolveBoundaryTests.prePa51Source(Path.of("../docs/14-production-data-model-and-flyway-schema-spec.md"),Files.readAllBytes(Path.of("../docs/14-production-data-model-and-flyway-schema-spec.md")))))).isEqualTo("4c1a823d5a989d274fbd4eff0bbf3250bbb3ca80ccf85d25d6226d01a86f895f");
        String repository = Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/JooqOutboundCallTaskRepository.java"));
        String append = repository.substring(repository.indexOf("@Override public void appendCancelled"), repository.indexOf("@Override public boolean findCompetingCall"));
        var fields = java.util.regex.Pattern.compile("payload.put\\(\"([^\"]+)\"").matcher(append);
        var names = new TreeSet<String>(); while (fields.find()) assertThat(names.add(fields.group(1))).isTrue();
        assertThat(names).containsExactlyInAnyOrder("taskId", "subjectId", "ownerAccountId", "ownerOrganizationId", "reasonCode", "terminalAt");
        assertThat(append).contains("task.id()", ":cancelled", "NULL,?)", "sha256(canonical)").doesNotContain("clientReference", "cipher", "hmac", "cancelKey", "UUID.fromString");
    }
    @Test void rejectsProvisioningHistoryAclAndTriggerEnrollmentDrift() throws Exception {
        String currentScript = Files.readString(Path.of("ops/postgresql/pa25-runtime-identities.sql"));
        String script = new String(IvrInboundResolveBoundaryTests.prePa51Source(Path.of("ops/postgresql/pa25-runtime-identities.sql"), currentScript.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
        assertThat(hash(lf(script.getBytes(StandardCharsets.UTF_8)))).isEqualTo("8e6b7df6b00e7a5eec9e0e19ecde6157c19a7f30b5c4a2456e88004b57f51c6c");
        assertThat(script).contains("V023__outbound_task_cancel_identity.sql", "-572904005", "cancel_idempotency_key", "cancel_request_fingerprint", "ivr.guard_outbound_call_task");
        var oracle = Class.forName("com.onecall.archtests.container.OperationsAuditAccessEventRoleLeastPrivilegeIT").getDeclaredMethod("current452Oracle");
        oracle.setAccessible(true);
        @SuppressWarnings("unchecked") var tuples = (Set<String>) oracle.invoke(null);
        assertThat(tuples).hasSize(452).contains("ivr_role|column|ivr.outbound_call_task|cancel_idempotency_key|UPDATE|ivr_owner|false", "ivr_role|column|ivr.outbound_call_task|cancel_request_fingerprint|UPDATE|ivr_owner|false");
        for (String token : List.of("-572904005", "cancel_request_fingerprint", "ivr.guard_outbound_call_task"))
            assertThatThrownBy(() -> IvrInboundResolveBoundaryTests.prePa51Source(Path.of("ops/postgresql/pa25-runtime-identities.sql"), currentScript.replace(token, "TAMPER").getBytes(StandardCharsets.UTF_8))).isInstanceOf(AssertionError.class);
    }
}
