package com.dms.domain.change.entity;

import static org.assertj.core.api.Assertions.assertThat;

import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.migration.entity.MigrationStatus;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.user.entity.User;
import com.dms.domain.user.entity.UserStatus;
import org.junit.jupiter.api.Test;

class ChangeRequestStateMachineTest {

    @Test
    void rejectedExecutionCannotReenterExecuteFlow() {
        ChangeRequest changeRequest = changeRequest();
        changeRequest.submit();
        changeRequest.markReviewed();
        changeRequest.approve();
        changeRequest.markMigrationFailed();

        assertThat(changeRequest.canExecuteMigration()).isTrue();
        assertThat(changeRequest.canRejectExecution()).isTrue();

        changeRequest.rejectExecution();

        assertThat(changeRequest.getMigrationStatus()).isEqualTo(MigrationStatus.REJECTED);
        assertThat(changeRequest.getExecutionStatus()).isEqualTo(ExecutionStatus.REJECTED);
        assertThat(changeRequest.canExecuteMigration()).isFalse();
        assertThat(changeRequest.canRejectExecution()).isFalse();
    }

    @Test
    void reviewAndApprovalTransitionsFollowIndependentStageStates() {
        ChangeRequest changeRequest = changeRequest();

        assertThat(changeRequest.canStartReview()).isFalse();
        changeRequest.submit();
        assertThat(changeRequest.canStartReview()).isTrue();

        changeRequest.startReview();
        assertThat(changeRequest.canApproveReview()).isTrue();
        assertThat(changeRequest.canApproveApproval()).isFalse();

        changeRequest.markReviewed();
        assertThat(changeRequest.canApproveApproval()).isTrue();
    }

    private ChangeRequest changeRequest() {
        Project project = new Project("BILLING", "Billing", "desc");
        ProjectEnvironment environment = new ProjectEnvironment(project, "DEV", "Development", "POSTGRESQL",
                "localhost", 5432, "billing", "dev_user", "dev_pass", "desc");
        User requester = new User("requester", "pw", "Requester", "requester@test.com", UserStatus.ACTIVE);
        return new ChangeRequest(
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
    }
}
