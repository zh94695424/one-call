package com.onecall.archtests.operations;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.onecall.archtests.support.SyntheticEmployeeSessions;
import com.onecall.core.customer_iam.internal.security.*;
import com.onecall.core.customer_iam.internal.web.*;
import com.onecall.core.operations_iam.internal.security.*;
import com.onecall.core.operations_iam.internal.subjectread.OperationsSubjectReadProperties;
import com.onecall.core.operations_iam.internal.auditread.*;
import com.onecall.core.operations_iam.internal.web.*;
import com.onecall.core.operations_iam.subjectlifecycle.OperationsSubjectLifecycleService.Caller;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadPorts.*;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadService;
import com.onecall.core.operations_iam.subjectread.OperationsAuditReadService.*;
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

public final class OperationsAuditReadTestProviders {
    public static final String BASE = "/api/v1/operations/audit";
    public static final UUID EMPLOYEE = new UUID(1, 1), AUDIT = new UUID(2, 1), OBJECT = new UUID(3, 1);
    public static final Instant TIME = Instant.parse("2026-11-30T00:00:00.123456Z");
    public static final String TRACE = new UUID(7, 1).toString();
    public static final String VALID_BEFORE = "{\"status\":\"ACTIVE\",\"revision\":3,\"reasonCode\":\"ABUSE_REPORT\"}";
    public static final String VALID_AFTER = "{\"status\":\"SUSPENDED\",\"revision\":4,\"reasonCode\":\"ABUSE_REPORT\"}";
    public final DefaultListableBeanFactory beans = new DefaultListableBeanFactory();
    public final com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort accessEvents = mock(com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort.class);
    public final AuditReader facts = mock(AuditReader.class);
    public final DSLContext dsl = mock(DSLContext.class);
    public final Record employee = mock(Record.class);
    public final OperationsReadContext scope = mock(OperationsReadContext.class);
    public final DataSource source = mock(DataSource.class);
    public final Connection connection = mock(Connection.class);
    public final TransactionTemplate transaction;
    public final DefaultOperationsAuditReadService service;
    public final Caller caller = new Caller(EMPLOYEE, EmployeeBearerAuthenticator.AUDIENCE);
    public final SyntheticEmployeeSessions sessions = new SyntheticEmployeeSessions();
    public final MockMvc mvc;

    public OperationsAuditReadTestProviders() throws Exception {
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
        when(facts.fetchFacts(any(), anyInt())).thenReturn(List.of(fact()));
        beans.registerSingleton("facts", facts);
        when(accessEvents.append(any())).thenReturn(UUID.randomUUID());
        beans.registerSingleton("accessEvents", accessEvents);
        beans.registerSingleton("properties", properties());
        service = new DefaultOperationsAuditReadService(transaction, dsl, scope,
                beans.getBeanProvider(OperationsSubjectReadProperties.class), beans.getBeanProvider(AuditReader.class), beans.getBeanProvider(com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort.class));
        beans.registerSingleton("service", service);
        sessions.sessions.put("valid", new VerifiedEmployeeSession(EMPLOYEE, EmployeeBearerAuthenticator.AUDIENCE));
        sessions.sessions.put("wrong", new VerifiedEmployeeSession(EMPLOYEE, "customer"));
        beans.registerSingleton("verifier", sessions);
        var problems = new OperationsProblemWriter();
        mvc = MockMvcBuilders.standaloneSetup(new OperationsAuditReadController(beans.getBeanProvider(OperationsAuditReadService.class), problems))
                .addFilters(new OperationsBoundaryFilter(new EmployeeBearerAuthenticator(beans.getBeanProvider(EmployeeSessionVerifier.class)), problems, beans.getBeanProvider(com.onecall.core.operations_iam.subjectread.OperationsAuditAccessEventPort.class)),
                        new CustomerBoundaryFilter(new CustomerBearerAuthenticator(beans.getBeanProvider(CustomerSessionVerifier.class)), new CustomerProblemWriter())).build();
    }
    public static OperationsSubjectReadProperties properties() {
        var key = new OperationsSubjectReadProperties.KeyEntry("Test-45", Base64.getUrlEncoder().withoutPadding().encodeToString(new byte[32]));
        return new OperationsSubjectReadProperties(true, null, new OperationsSubjectReadProperties.Cursor(key.id(), List.of(key)));
    }
    public static RawListRequest raw(Map<String, List<String>> query) { return new RawListRequest(query, List.of()); }
    public static AuditFacts fact() {
        return new AuditFacts(AUDIT, TIME, "EMPLOYEE", EMPLOYEE, "SUBJECT_SUSPEND", "SUBJECT", OBJECT,
                "ABUSE_REPORT", VALID_BEFORE, VALID_AFTER, TRACE);
    }
    public static AuditFacts row(UUID auditId, Instant occurredAt, String before, String after) {
        return new AuditFacts(auditId, occurredAt, "SYSTEM", null, "SEED_FACT", "SYSTEM", null, null, before, after, TRACE);
    }
    public static AuditFacts snapshotRow(long sequence, String before, String after) {
        return row(new UUID(9, sequence), TIME.minusSeconds(sequence), before, after);
    }
}
