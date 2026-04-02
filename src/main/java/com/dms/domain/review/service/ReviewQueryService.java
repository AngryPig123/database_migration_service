package com.dms.domain.review.service;

import com.dms.common.error.ResourceNotFoundException;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.approval.repository.ApprovalHistoryRepository;
import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.change.entity.ChangeRequestRevision;
import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.change.repository.ChangeRequestRepository;
import com.dms.domain.change.repository.ChangeRequestRevisionRepository;
import com.dms.domain.review.dto.ApprovalHistoryItemResponse;
import com.dms.domain.review.dto.ReviewDetailResponse;
import com.dms.domain.review.dto.ReviewHistoryItemResponse;
import com.dms.domain.review.dto.ReviewListItemResponse;
import com.dms.domain.review.repository.ChangeRequestReviewRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReviewQueryService {

    private final ChangeRequestRepository changeRequestRepository;
    private final ChangeRequestRevisionRepository revisionRepository;
    private final ChangeRequestReviewRepository reviewRepository;
    private final ApprovalHistoryRepository approvalHistoryRepository;
    private final AccessControlService accessControlService;

    public ReviewQueryService(ChangeRequestRepository changeRequestRepository,
                              ChangeRequestRevisionRepository revisionRepository,
                              ChangeRequestReviewRepository reviewRepository,
                              ApprovalHistoryRepository approvalHistoryRepository,
                              AccessControlService accessControlService) {
        this.changeRequestRepository = changeRequestRepository;
        this.revisionRepository = revisionRepository;
        this.reviewRepository = reviewRepository;
        this.approvalHistoryRepository = approvalHistoryRepository;
        this.accessControlService = accessControlService;
    }

    public List<ReviewListItemResponse> findVisibleReviews() {
        return changeRequestRepository.findByUseYnOrderByUpdatedAtDesc("Y").stream()
                .filter(changeRequest -> changeRequest.getStatus() != ChangeRequestStatus.DRAFT
                        && changeRequest.getStatus() != ChangeRequestStatus.CANCELLED)
                .filter(changeRequest -> accessControlService.isAdmin()
                        || accessControlService.hasEnvironmentReadAccess(changeRequest.getEnvironment().getId()))
                .map(changeRequest -> new ReviewListItemResponse(
                        changeRequest.getId(),
                        changeRequest.getRequestNo(),
                        changeRequest.getTitle(),
                        changeRequest.getStatus(),
                        changeRequest.getProject().getId(),
                        changeRequest.getProject().getCode(),
                        changeRequest.getProject().getName(),
                        changeRequest.getEnvironment().getId(),
                        changeRequest.getEnvironment().getCode(),
                        changeRequest.getEnvironment().getName(),
                        changeRequest.getRequester().getId(),
                        changeRequest.getRequester().getUsername(),
                        changeRequest.getRequester().getDisplayName(),
                        changeRequest.getRequestedAt(),
                        changeRequest.getUpdatedAt()
                ))
                .toList();
    }

    public ReviewDetailResponse findDetail(Long changeRequestId) {
        ChangeRequest changeRequest = changeRequestRepository.findByIdAndUseYn(changeRequestId, "Y")
                .orElseThrow(() -> new ResourceNotFoundException("Change request not found."));
        accessControlService.checkReviewRead(changeRequest.getEnvironment().getId());

        ChangeRequestRevision latestRevision = revisionRepository.findTopByChangeRequestIdOrderByRevisionNoDesc(changeRequestId)
                .orElse(null);
        List<ReviewHistoryItemResponse> reviews = reviewRepository.findByChangeRequestIdOrderByCreatedAtAsc(changeRequestId).stream()
                .map(review -> new ReviewHistoryItemResponse(
                        review.getId(),
                        review.getReviewer().getId(),
                        review.getReviewer().getUsername(),
                        review.getReviewer().getDisplayName(),
                        review.getReviewType(),
                        review.getComment(),
                        review.getReviewedRevisionNo(),
                        review.getCreatedAt()
                ))
                .toList();
        List<ApprovalHistoryItemResponse> approvals = approvalHistoryRepository.findByChangeRequestIdOrderByActedAtAsc(changeRequestId).stream()
                .map(history -> new ApprovalHistoryItemResponse(
                        history.getId(),
                        history.getActor().getId(),
                        history.getActor().getUsername(),
                        history.getActor().getDisplayName(),
                        history.getAction(),
                        history.getPreviousStatus(),
                        history.getCurrentStatus(),
                        history.getComment(),
                        history.getReason(),
                        history.getActedAt()
                ))
                .toList();

        boolean canReviewScope = accessControlService.hasReviewActionAccess(
                changeRequest.getProject().getId(),
                changeRequest.getEnvironment().getId()
        );
        boolean canStartReview = canReviewScope
                && (changeRequest.getStatus() == ChangeRequestStatus.REQUESTED
                || changeRequest.getStatus() == ChangeRequestStatus.CHANGES_REQUESTED);
        boolean canRequestChanges = canReviewScope && changeRequest.getStatus() == ChangeRequestStatus.IN_REVIEW;
        boolean canCompleteReview = canReviewScope && changeRequest.getStatus() == ChangeRequestStatus.IN_REVIEW;

        String reviewActionBlockedReason = null;
        if (canReviewScope) {
            if (changeRequest.getStatus() == ChangeRequestStatus.APPROVED
                    || changeRequest.getStatus() == ChangeRequestStatus.REJECTED
                    || changeRequest.getStatus() == ChangeRequestStatus.GENERATED
                    || changeRequest.getStatus() == ChangeRequestStatus.APPLIED
                    || changeRequest.getStatus() == ChangeRequestStatus.FAILED) {
                reviewActionBlockedReason = "This request is already processed and can no longer be reviewed.";
            } else if (changeRequest.getStatus() == ChangeRequestStatus.REVIEWED) {
                reviewActionBlockedReason = "This request is already review-complete and ready for approval.";
            } else if (changeRequest.getStatus() == ChangeRequestStatus.DRAFT
                    || changeRequest.getStatus() == ChangeRequestStatus.CANCELLED) {
                reviewActionBlockedReason = "Only submitted requests can enter the review workflow.";
            }
        }

        boolean canApproveScope = accessControlService.hasApprovalAccess(
                changeRequest.getProject().getId(),
                changeRequest.getEnvironment().getId()
        );
        boolean selfApprovalTarget = accessControlService.currentUsername().equals(changeRequest.getRequester().getUsername());
        boolean alreadyProcessed = switch (changeRequest.getStatus()) {
            case APPROVED, REJECTED, GENERATED, APPLIED, FAILED -> true;
            default -> false;
        };
        boolean canApprove = canApproveScope
                && changeRequest.getStatus() == ChangeRequestStatus.REVIEWED
                && !selfApprovalTarget
                && !alreadyProcessed;
        boolean canReject = canApproveScope
                && changeRequest.getStatus() == ChangeRequestStatus.REVIEWED
                && !alreadyProcessed;

        String approvalBlockedReason = null;
        if (canApproveScope) {
            if (alreadyProcessed) {
                approvalBlockedReason = "This request has already been processed.";
            } else if (changeRequest.getStatus() != ChangeRequestStatus.REVIEWED) {
                approvalBlockedReason = "Only REVIEWED requests can be approved or rejected.";
            } else if (selfApprovalTarget) {
                approvalBlockedReason = "You cannot approve your own request.";
            }
        }

        return new ReviewDetailResponse(
                changeRequest.getId(),
                changeRequest.getRequestNo(),
                changeRequest.getTitle(),
                changeRequest.getDescription(),
                changeRequest.getChangeType(),
                changeRequest.getStatus(),
                changeRequest.getProject().getId(),
                changeRequest.getProject().getCode(),
                changeRequest.getProject().getName(),
                changeRequest.getEnvironment().getId(),
                changeRequest.getEnvironment().getCode(),
                changeRequest.getEnvironment().getName(),
                changeRequest.getRequester().getId(),
                changeRequest.getRequester().getUsername(),
                changeRequest.getRequester().getDisplayName(),
                changeRequest.getCurrentSql(),
                changeRequest.getRollbackPlan(),
                changeRequest.getImpactSummary(),
                changeRequest.getTicketRef(),
                latestRevision != null ? latestRevision.getRevisionNo() : null,
                latestRevision != null ? latestRevision.getValidationResult() : "NOT_VALIDATED",
                changeRequest.getRequestedAt(),
                changeRequest.getReviewedAt(),
                changeRequest.getApprovedAt(),
                changeRequest.getRejectedAt(),
                changeRequest.getCreatedAt(),
                canStartReview,
                canRequestChanges,
                canCompleteReview,
                reviewActionBlockedReason,
                canApprove,
                canReject,
                selfApprovalTarget,
                alreadyProcessed,
                approvalBlockedReason,
                reviews,
                approvals
        );
    }
}
