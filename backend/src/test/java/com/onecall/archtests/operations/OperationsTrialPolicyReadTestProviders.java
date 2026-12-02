package com.onecall.archtests.operations;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.onecall.archtests.support.SyntheticEmployeeSessions;
import com.onecall.core.customer_iam.internal.security.*;
import com.onecall.core.customer_iam.internal.web.*;
import com.onecall.core.operations_iam.internal.security.*;
import com.onecall.core.operations_iam.internal.subjectread.OperationsSubjectReadProperties;
import com.onecall.core.operations_iam.internal.trialpolicyread.*;
import com.onecall.core.operations_iam.internal.web.*;
import com.onecall.core.operations_iam.subjectlifecycle.OperationsSubjectLifecycleService.Caller;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadPorts.*;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService;
import com.onecall.core.operations_iam.subjectread.OperationsTrialPolicyReadService.*;
import com.onecall.core.operations_iam.subjectread.OperationsReadContext;
import java.sql.Connection;
import java.time.Instant;
import java.util.*;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

public final class OperationsTrialPolicyReadTestProviders {
    public static final String BASE = "/api/v1/operations/trial-policies";
    public static final UUID EMPLOYEE = new UUID(1, 1), POLICY = new UUID(2, 1);
    public static final Instant TIME = Instant.parse("2026-11-27T00:00:00.123456Z");
    public final DefaultListableBeanFactory beans = new DefaultListableBeanFactory();
    public final PolicyReader policies = mock(PolicyReader.class);
    public final DSLContext dsl = mock(DSLContext.class);
    public final Record employee = mock(Record.class);
    public final OperationsReadContext scope = mock(OperationsReadContext.class);
    public final DataSource source = mock(DataSource.class);
    public final Connection connection = mock(Connection.class);
    public final TransactionTemplate transaction;
    public final DefaultOperationsTrialPolicyReadService service;
    public final Caller caller = new Caller(EMPLOYEE, EmployeeBearerAuthenticator.AUDIENCE);
    public final SyntheticEmployeeSessions sessions = new SyntheticEmployeeSessions();
    public final MockMvc mvc;

    public OperationsTrialPolicyReadTestProviders() throws Exception {
        when(source.getConnection()).thenReturn(connection);
        when(connection.getAutoCommit()).thenReturn(true);
        transaction = new TransactionTemplate(new DataSourceTransactionManager(source));
        transaction.setReadOnly(true);
        transaction.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transaction.setTimeout(5);
        when(employee.get("id", UUID.class)).thenReturn(EMPLOYEE);
        when(employee.get("status", String.class)).thenReturn("ACTIVE");
        when(employee.get("role", String.class)).thenReturn("ADMIN");
        when(employee.get("revision", Integer.class)).thenReturn(1);
        when(dsl.fetchOne(anyString(), any(Object[].class))).thenReturn(employee);
        when(policies.fetchPolicies(any(), anyInt())).thenReturn(List.of(policy()));
        beans.registerSingleton("policies", policies);
        beans.registerSingleton("properties", properties());
        service = new DefaultOperationsTrialPolicyReadService(transaction, dsl, scope,
                beans.getBeanProvider(OperationsSubjectReadProperties.class), beans.getBeanProvider(PolicyReader.class));
        beans.registerSingleton("service", service);
        sessions.sessions.put("valid", new VerifiedEmployeeSession(EMPLOYEE, EmployeeBearerAuthenticator.AUDIENCE));
        sessions.sessions.put("wrong", new VerifiedEmployeeSession(EMPLOYEE, "customer"));
        beans.registerSingleton("verifier", sessions);
        var problems = new OperationsProblemWriter();
        mvc = MockMvcBuilders.standaloneSetup(new OperationsTrialPolicyReadController(beans.getBeanProvider(OperationsTrialPolicyReadService.class), problems))
                .addFilters(new OperationsBoundaryFilter(new EmployeeBearerAuthenticator(beans.getBeanProvider(EmployeeSessionVerifier.class)), problems, new org.springframework.beans.factory.support.DefaultListableBeanFactory().getBeanProvider(com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort.class)),
                        new CustomerBoundaryFilter(new CustomerBearerAuthenticator(beans.getBeanProvider(CustomerSessionVerifier.class)), new CustomerProblemWriter())).build();
    }
    public static OperationsSubjectReadProperties properties() {
        var key = new OperationsSubjectReadProperties.KeyEntry("Test-44", Base64.getUrlEncoder().withoutPadding().encodeToString(new byte[32]));
        return new OperationsSubjectReadProperties(true, null, new OperationsSubjectReadProperties.Cursor(key.id(), List.of(key)));
    }
    public static RawListRequest raw(Map<String, List<String>> query) { return new RawListRequest(query, List.of()); }
    public static PolicyFacts policy() {
        return new PolicyFacts(POLICY, "FIRST-TRIAL", 3, 3600, 30, true, TIME, 1);
    }
    public static PolicyFacts draft() {
        return new PolicyFacts(new UUID(2, 2), "FIRST-TRIAL", 2, 1800, 14, false, null, 1);
    }
    public static PolicyFacts published() {
        return new PolicyFacts(new UUID(2, 3), "FIRST-TRIAL", 1, 900, 7, true, TIME.minusSeconds(60), 2);
    }
}
