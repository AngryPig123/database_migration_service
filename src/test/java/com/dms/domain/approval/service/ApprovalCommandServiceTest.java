package com.dms.domain.approval.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.dms.common.error.BusinessRuleViolationException;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.approval.dto.ApproveChangeRequestRequest;
import com.dms.domain.approval.repository.ApprovalHistoryRepository;
import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.change.entity.ChangeType;
import com.dms.domain.change.policy.SelfApprovalPolicy;
import com.dms.domain.change.repository.ChangeRequestRepository;
import com.dms.domain.change.repository.ChangeRequestRevisionRepository;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.review.repository.ChangeRequestReviewRepository;
import com.dms.domain.user.entity.User;
import com.dms.domain.user.entity.UserStatus;
import com.dms.domain.user.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApprovalCommandServiceTest {

    @Mock
    private ChangeRequestRepository changeRequestRepository;

    @Mock
    private ChangeRequestRevisionRepository revisionRepository;

    @Mock
    private ChangeRequestReviewRepository reviewRepository;

    @Mock
    private ApprovalHistoryRepository approvalHistoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccessControlService accessControlService;

    @Mock
    private SelfApprovalPolicy selfApprovalPolicy;

    private ApprovalCommandService approvalCommandService;

    @BeforeEach
    void setUp() {
        approvalCommandService = new ApprovalCommandService(
                changeRequestRepository,
                revisionRepository,
                reviewRepository,
                approvalHistoryRepository,
                userRepository,
                accessControlService,
                selfApprovalPolicy
        );
    }

    @Test
    void approveShouldRejectNonReviewedStatus() {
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
        User approver = new User("admin", "pw", "Admin", "admin@test.com", UserStatus.ACTIVE);
        when(changeRequestRepository.findForUpdate(1L)).thenReturn(Optional.of(changeRequest));
        when(accessControlService.currentUsername()).thenReturn("admin");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(approver));

        assertThatThrownBy(() -> approvalCommandService.approve(1L, new ApproveChangeRequestRequest("ok")))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("REVIEWED");
        verifyNoInteractions(reviewRepository, approvalHistoryRepository);
    }
}
