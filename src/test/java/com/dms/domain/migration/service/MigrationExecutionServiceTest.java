package com.dms.domain.migration.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.dms.common.error.BusinessRuleViolationException;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.change.entity.ChangeType;
import com.dms.domain.change.repository.ChangeRequestRepository;
import com.dms.domain.execution.entity.ExecutionHistory;
import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.execution.entity.ExecutionType;
import com.dms.domain.execution.repository.ExecutionHistoryRepository;
import com.dms.domain.migration.dto.RejectExecutionRequest;
import com.dms.domain.migration.entity.MigrationGeneratedStatus;
import com.dms.domain.migration.entity.MigrationMapping;
import com.dms.domain.migration.entity.MigrationStatus;
import com.dms.domain.migration.repository.MigrationMappingRepository;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.user.entity.User;
import com.dms.domain.user.entity.UserStatus;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;

@ExtendWith(MockitoExtension.class)
class MigrationExecutionServiceTest {

    @Mock
    private ChangeRequestRepository changeRequestRepository;

    @Mock
    private MigrationMappingRepository migrationMappingRepository;

    @Mock
    private ExecutionHistoryRepository executionHistoryRepository;

    @Mock
    private AccessControlService accessControlService;

    @Mock
    private PlatformTransactionManager transactionManager;

    private MigrationExecutionService migrationExecutionService;

    @BeforeEach
    void setUp() {
        TransactionStatus tx = new SimpleTransactionStatus();
        lenient().when(transactionManager.getTransaction(any(TransactionDefinition.class))).thenReturn(tx);
        migrationExecutionService = new MigrationExecutionService(
                changeRequestRepository,
                migrationMappingRepository,
                executionHistoryRepository,
                accessControlService,
                transactionManager
        );
    }

    @Test
    void failedExecutionCanBeRejectedAndCannotBeExecutedAgain() {
        ChangeRequest changeRequest = approvedFailedRequest();
        MigrationMapping mapping = migrationMapping(changeRequest);
        ExecutionHistory executionHistory = failedExecution(mapping, changeRequest.getEnvironment());

        when(changeRequestRepository.findForUpdate(1L)).thenReturn(Optional.of(changeRequest));
        when(changeRequestRepository.findByIdAndUseYn(1L, "Y")).thenReturn(Optional.of(changeRequest));
        when(migrationMappingRepository.findByChangeRequest_Id(1L)).thenReturn(Optional.of(mapping));
        when(executionHistoryRepository.findTopByMigrationMapping_IdOrderByExecutedAtDesc(mapping.getId())).thenReturn(Optional.of(executionHistory));

        var status = migrationExecutionService.rejectExecution(1L, new RejectExecutionRequest("stop", "manual reject"));

        assertThat(changeRequest.getExecutionStatus()).isEqualTo(ExecutionStatus.REJECTED);
        assertThat(changeRequest.getMigrationStatus()).isEqualTo(MigrationStatus.REJECTED);
        assertThat(mapping.getMigrationStatus()).isEqualTo(MigrationStatus.REJECTED);
        assertThat(executionHistory.getExecutionStatus()).isEqualTo(ExecutionStatus.REJECTED);
        assertThat(status.canExecute()).isFalse();
        assertThat(status.canReject()).isFalse();
        assertThatThrownBy(() -> migrationExecutionService.execute(1L))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("Rejected executions cannot be run again.");
    }

    @Test
    void failedExecutionStatusExposesRejectAction() {
        ChangeRequest changeRequest = approvedFailedRequest();
        MigrationMapping mapping = migrationMapping(changeRequest);
        ExecutionHistory executionHistory = failedExecution(mapping, changeRequest.getEnvironment());

        when(changeRequestRepository.findByIdAndUseYn(1L, "Y")).thenReturn(Optional.of(changeRequest));
        when(migrationMappingRepository.findByChangeRequest_Id(1L)).thenReturn(Optional.of(mapping));
        when(executionHistoryRepository.findTopByMigrationMapping_IdOrderByExecutedAtDesc(mapping.getId())).thenReturn(Optional.of(executionHistory));

        var status = migrationExecutionService.getStatus(1L);

        assertThat(status.canExecute()).isTrue();
        assertThat(status.canReject()).isTrue();
        assertThat(status.latestExecutionStatus()).isEqualTo(ExecutionStatus.FAILED);
    }

    private ChangeRequest approvedFailedRequest() {
        Project project = new Project("BILLING", "Billing", "desc");
        ProjectEnvironment environment = new ProjectEnvironment(project, "DEV", "Development", "POSTGRESQL",
                "localhost", 5432, "billing", "dev_user", "dev_pass", "desc");
        User requester = new User("requester", "pw", "Requester", "requester@test.com", UserStatus.ACTIVE);
        ChangeRequest changeRequest = new ChangeRequest(
                "CR-001",
                project,
                environment,
                requester,
                "Add table",
                "desc",
                ChangeType.DDL,
                "create table sample(id bigint);",
                "hash",
                null,
                null,
                null
        );
        changeRequest.submit();
        changeRequest.markReviewed();
        changeRequest.approve();
        changeRequest.markMigrationFailed();
        return changeRequest;
    }

    private MigrationMapping migrationMapping(ChangeRequest changeRequest) {
        MigrationMapping mapping = new MigrationMapping(
                changeRequest,
                changeRequest.getProject(),
                changeRequest.getEnvironment(),
                "20260402000000_1",
                "create table",
                "V20260402000000_1__create_table.sql",
                "D:\\database_migration_service\\flyway-migrations\\V20260402000000_1__create_table.sql",
                "hash",
                "checksum",
                MigrationGeneratedStatus.GENERATED,
                Instant.now(),
                "admin"
        );
        mapping.markGenerated("checksum", "D:\\database_migration_service\\flyway-migrations\\V20260402000000_1__create_table.sql", "admin");
        mapping.markExecutionFailed();
        return mapping;
    }

    private ExecutionHistory failedExecution(MigrationMapping mapping, ProjectEnvironment environment) {
        ExecutionHistory history = new ExecutionHistory(
                mapping,
                environment,
                ExecutionStatus.FAILED,
                ExecutionType.MANUAL,
                mapping.getFlywayVersion(),
                mapping.getFlywayDescription(),
                "admin",
                Instant.now(),
                false,
                "ERR",
                "boom",
                "stack",
                false,
                null
        );
        history.markFailure("ERR", "boom", "stack");
        return history;
    }
}
