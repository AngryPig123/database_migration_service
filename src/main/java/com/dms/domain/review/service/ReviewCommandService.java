package com.dms.domain.review.service;

import com.dms.common.error.BusinessRuleViolationException;
import com.dms.common.error.ResourceNotFoundException;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.change.repository.ChangeRequestRepository;
import com.dms.domain.change.repository.ChangeRequestRevisionRepository;
import com.dms.domain.review.dto.CompleteReviewRequest;
import com.dms.domain.review.dto.RequestChangesRequest;
import com.dms.domain.review.dto.ReviewActionResponse;
import com.dms.domain.review.dto.StartReviewRequest;
import com.dms.domain.review.entity.ChangeRequestReview;
import com.dms.domain.review.entity.ReviewType;
import com.dms.domain.review.entity.ReviewStatus;
import com.dms.domain.review.repository.ChangeRequestReviewRepository;
import com.dms.domain.user.entity.User;
import com.dms.domain.user.repository.UserRepository;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewCommandService {

    private final ChangeRequestRepository changeRequestRepository;
    private final ChangeRequestRevisionRepository revisionRepository;
    private final ChangeRequestReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final AccessControlService accessControlService;

    public ReviewCommandService(ChangeRequestRepository changeRequestRepository,
                                ChangeRequestRevisionRepository revisionRepository,
                                ChangeRequestReviewRepository reviewRepository,
                                UserRepository userRepository,
                                AccessControlService accessControlService) {
        this.changeRequestRepository = changeRequestRepository;
        this.revisionRepository = revisionRepository;
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.accessControlService = accessControlService;
    }

    @Transactional
    public ReviewActionResponse startReview(Long changeRequestId, StartReviewRequest request) {
        ChangeRequest changeRequest = loadForReview(changeRequestId);
        validateStartReview(changeRequest);
        User actor = currentUser();
        ReviewStatus previousStatus = changeRequest.getReviewStatus();
        changeRequest.startReview();
        ChangeRequestReview review = reviewRepository.save(new ChangeRequestReview(
                changeRequest,
                actor,
                ReviewType.REVIEW_STARTED,
                request.comment(),
                latestRevisionNo(changeRequestId)
        ));
        return toResponse(changeRequest, previousStatus, actor, review.getReviewType(), review.getComment(), review.getCreatedAt());
    }

    @Transactional
    public ReviewActionResponse requestChanges(Long changeRequestId, RequestChangesRequest request) {
        ChangeRequest changeRequest = loadForReview(changeRequestId);
        validateInReview(changeRequest, "Only review items in IN_PROGRESS status can be rejected.");
        User actor = currentUser();
        ReviewStatus previousStatus = changeRequest.getReviewStatus();
        changeRequest.requestChanges();
        ChangeRequestReview review = reviewRepository.save(new ChangeRequestReview(
                changeRequest,
                actor,
                ReviewType.CHANGES_REQUESTED,
                request.comment(),
                latestRevisionNo(changeRequestId)
        ));
        return toResponse(changeRequest, previousStatus, actor, review.getReviewType(), review.getComment(), review.getCreatedAt());
    }

    @Transactional
    public ReviewActionResponse completeReview(Long changeRequestId, CompleteReviewRequest request) {
        ChangeRequest changeRequest = loadForReview(changeRequestId);
        validateInReview(changeRequest, "Only review items in IN_PROGRESS status can be approved.");
        User actor = currentUser();
        ReviewStatus previousStatus = changeRequest.getReviewStatus();
        changeRequest.markReviewed();
        ChangeRequestReview review = reviewRepository.save(new ChangeRequestReview(
                changeRequest,
                actor,
                ReviewType.REVIEW_COMPLETED,
                request.comment(),
                latestRevisionNo(changeRequestId)
        ));
        return toResponse(changeRequest, previousStatus, actor, review.getReviewType(), review.getComment(), review.getCreatedAt());
    }

    private ChangeRequest loadForReview(Long changeRequestId) {
        ChangeRequest changeRequest = changeRequestRepository.findForUpdate(changeRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Change request not found."));
        accessControlService.checkReviewAction(changeRequest.getProject().getId(), changeRequest.getEnvironment().getId());
        return changeRequest;
    }

    private void validateStartReview(ChangeRequest changeRequest) {
        if (!changeRequest.canStartReview()) {
            throw new BusinessRuleViolationException("Only submitted requests with a pending or rejected review can start review.");
        }
    }

    private void validateInReview(ChangeRequest changeRequest, String message) {
        if (!changeRequest.canRequestChanges()) {
            throw new BusinessRuleViolationException(message);
        }
    }

    private Integer latestRevisionNo(Long changeRequestId) {
        return revisionRepository.findTopByChangeRequestIdOrderByRevisionNoDesc(changeRequestId)
                .map(revision -> revision.getRevisionNo())
                .orElse(1);
    }

    private User currentUser() {
        return userRepository.findByUsername(accessControlService.currentUsername())
                .filter(User::isUseYn)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private ReviewActionResponse toResponse(ChangeRequest changeRequest,
                                            ReviewStatus previousStatus,
                                            User actor,
                                            ReviewType reviewType,
                                            String comment,
                                            Instant actedAt) {
        return new ReviewActionResponse(
                changeRequest.getId(),
                changeRequest.getRequestNo(),
                reviewType,
                previousStatus,
                changeRequest.getReviewStatus(),
                actor.getId(),
                actor.getUsername(),
                actor.getDisplayName(),
                comment,
                actedAt
        );
    }
}
