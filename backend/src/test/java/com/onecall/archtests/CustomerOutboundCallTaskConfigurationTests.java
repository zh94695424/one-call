package com.onecall.archtests;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.onecall.core.ivr.internal.customeroutboundtask.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class CustomerOutboundCallTaskConfigurationTests {
    @Test void keepsDefaultApplicationNonWebAndWithoutOutboundTaskPool() {
        new ApplicationContextRunner().withUserConfiguration(OutboundTaskPersistenceConfiguration.class)
                .run(context -> assertThat(context).doesNotHaveBean("outboundTaskDataSource"));
    }
    @Test void keepsWebOnlyRoutesLazyAndUnavailableWithoutPersistence() throws Exception {
        new ApplicationContextRunner().withPropertyValues("spring.profiles.active=web", "onecall.outbound-task.enabled=true")
                .withUserConfiguration(OutboundTaskPersistenceConfiguration.class).run(context -> assertThat(context).doesNotHaveBean("outboundTaskDataSource"));
        assertThat(Files.readString(Path.of("src/main/java/com/onecall/core/customer_iam/internal/web/CustomerWebConfiguration.java")))
                .contains("@org.springframework.context.annotation.Lazy", "customerOutboundCallTaskApplicationService");
    }
    @Test void requiresExplicitOptInAndExternalQualifiedRuntimeCredentials() {
        for (var properties : List.of(new OutboundTaskPersistenceProperties(null, null, null), new OutboundTaskPersistenceProperties("jdbc:postgresql:x", "", "x"), new OutboundTaskPersistenceProperties("jdbc:postgresql:x", "fixture", "")))
            assertThatThrownBy(properties::validate).hasMessage("Outbound task runtime credentials required").hasNoCause();
        var valid = new OutboundTaskPersistenceProperties("jdbc:postgresql:fixture", "fixture", "SECRET"); valid.validate();
        assertThat(valid.toString()).doesNotContain("SECRET", "jdbc:");
    }
    @Test void bindsTemplatesAndOwnerSeamsToSameQualifiedDataSource() throws Exception {
        String configuration = source("OutboundTaskPersistenceConfiguration");
        assertThat(configuration).contains("setMaximumPoolSize(2)", "setMinimumIdle(0)", "setConnectionTimeout(2000)", "setRollbackOnCommitFailure(true)", "PROPAGATION_REQUIRES_NEW", "ISOLATION_READ_COMMITTED", "setTimeout(5)", "new TransactionAwareDataSourceProxy(source)", "manager.getDataSource() != source", "repository.validateStartup()", "withExecuteLogging(false)", "StatementType.PREPARED_STATEMENT");
        for (String path : List.of("subject_number/internal/outboundtaskdisplay/OutboundTaskBindingDisplayConfiguration", "activation_consent/internal/outboundtasklock/OutboundTaskActivationLockConfiguration"))
            assertThat(Files.readString(Path.of("src/main/java/com/onecall/core/" + path + ".java"))).contains("@Qualifier(\"outboundTaskDataSource\")", "@Qualifier(\"outboundTaskDsl\")", "@Qualifier(\"outboundTaskTransactionManager\")", "manager.getDataSource() != source");
    }
    @Test void failsClosedForMissingDuplicateOrThrowingPhoneCipher() throws Exception {
        var caller = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.Caller(UUID.randomUUID(), "WEB", "PERSONAL", null);
        var command = new com.onecall.core.ivr.customeroutboundtask.CustomerOutboundCallTaskService.CreateCommand(UUID.randomUUID(), "123456", null, null, "key");
        var repository = mock(OutboundCallTaskRepository.class);
        var service = new DefaultCustomerOutboundCallTaskService(null, null, repository,
                mock(com.onecall.core.subject_number.outboundtaskdisplay.OutboundTaskBindingDisplay.class), mock(com.onecall.core.activation_consent.outboundtasklock.OutboundTaskActivationLock.class), null, new OutboundTaskDisplaySettings("400***12"));
        assertThatThrownBy(() -> service.create(command, caller)).hasMessage("SERVICE_UNAVAILABLE"); verifyNoInteractions(repository);
        assertThat(source("OutboundTaskPersistenceConfiguration")).contains("ciphers.stream().count() != 1", "ciphers.getObject() != cipher");
    }
    @Test void rejectsUntrustedMissingRawOrMalformedAccessDisplay() {
        for (String display : Arrays.asList(null, "", "12345678901", "123456*01", "CALL*ME", "400***12\n", "400***12\0", "*".repeat(65), "４００***12"))
            assertThatThrownBy(() -> new OutboundTaskDisplaySettings(display).validated()).hasMessage("SERVICE_UNAVAILABLE");
        for (String display : List.of("400***12", "+1 (234) ***-01", "*")) assertThat(new OutboundTaskDisplaySettings(display).validated()).isEqualTo(display);
    }
    private static String source(String name) throws Exception { return Files.readString(Path.of("src/main/java/com/onecall/core/ivr/internal/customeroutboundtask/" + name + ".java")); }
}
