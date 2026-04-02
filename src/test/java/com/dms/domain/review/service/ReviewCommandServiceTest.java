package com.dms.domain.review.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.dms.common.error.BusinessRuleViolationException;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.change.entity.ChangeType;
import com.dms.domain.change.repository.ChangeRequestRepository;
import com.dms.domain.change.repository.ChangeRequestRevisionRepository;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.review.dto.CompleteReviewRequest;
import com.dms.domain.review.dto.StartReviewRequest;
import com.dms.domain.review.entity.ChangeRequestReview;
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
class ReviewCommandServiceTest {

    @Mock
    private ChangeRequestRepository changeRequestRepository;

    @Mock
    private ChangeRequestRevisionRepository revisionRepository;

    @Mock
    private ChangeRequestReviewRepository reviewRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccessControlService accessControlService;

    private ReviewCommandService reviewCommandService;

    @BeforeEach
    void setUp() {
        reviewCommandService = new ReviewCommandService(
                changeRequestRepository,
                revisionRepository,
                reviewRepository,
                userRepository,
                accessControlService
        );
    }

    @Test
    void startReviewShouldMoveRequestedToInReview() {
        ChangeRequest changeRequest = requestedChangeRequest();
        User reviewer = new User("reviewer", "pw", "Reviewer", "reviewer@test.com", UserStatus.ACTIVE);

        when(changeRequestRepository.findForUpdate(1L)).thenReturn(Optional.of(changeRequest));
        when(accessControlService.currentUsername()).thenReturn("reviewer");
        when(userRepository.findByUsername("reviewer")).thenReturn(Optional.of(reviewer));
        when(reviewRepository.save(any(ChangeRequestReview.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = reviewCommandService.startReview(1L, new StartReviewRequest("Start review"));

        assertThat(changeRequest.getStatus()).isEqualTo(ChangeRequestStatus.IN_REVIEW);
        assertThat(response.currentStatus()).isEqualTo(ChangeRequestStatus.IN_REVIEW);
        verify(reviewRepository).save(any(ChangeRequestReview.class));
    }

    @Test
    void completeReviewShouldRejectNonInReviewStatus() {
        ChangeRequest changeRequest = requestedChangeRequest();
        when(changeRequestRepository.findForUpdate(1L)).thenReturn(Optional.of(changeRequest));

        assertThatThrownBy(() -> reviewCommandService.completeReview(1L, new CompleteReviewRequest("done")))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("IN_REVIEW");
    }

    private ChangeRequest requestedChangeRequest() {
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
        return changeRequest;
    }
}
