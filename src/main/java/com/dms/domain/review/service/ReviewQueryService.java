package com.dms.domain.review.service;

import com.dms.common.error.ResourceNotFoundException;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.approval.entity.ApprovalStatus;
import com.dms.domain.approval.repository.ApprovalHistoryRepository;
import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.change.entity.ChangeRequestRevision;
import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.change.repository.ChangeRequestRepository;
import com.dms.domain.change.repository.ChangeRequestRevisionRepository;
import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.migration.entity.MigrationStatus;
import com.dms.domain.review.dto.ApprovalHistoryItemResponse;
import com.dms.domain.review.dto.ReviewDetailResponse;
import com.dms.domain.review.dto.ReviewHistoryItemResponse;
import com.dms.domain.review.dto.ReviewListItemResponse;
import com.dms.domain.review.entity.ReviewStatus;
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
                .filter(changeRequest -> changeRequest.getStatus() == ChangeRequestStatus.SUBMITTED)
                .filter(changeRequest -> accessControlService.isAdmin()
                        || accessControlService.hasEnvironmentReadAccess(changeRequest.getEnvironment().getId()))
                .map(changeRequest -> new ReviewListItemResponse(
                        changeRequest.getId(),
                        changeRequest.getRequestNo(),
                        changeRequest.getTitle(),
                        changeRequest.getStatus(),
                        changeRequest.getReviewStatus(),
                        changeRequest.getApprovalStatus(),
                        changeRequest.getMigrationStatus(),
                        changeRequest.getExecutionStatus(),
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
        boolean canStartReview = canReviewScope && changeRequest.canStartReview();
        boolean canRequestChanges = canReviewScope && changeRequest.canRequestChanges();
        boolean canCompleteReview = canReviewScope && changeRequest.canApproveReview();

        String reviewActionBlockedReason = null;
        if (canReviewScope) {
            if (changeRequest.getStatus() != ChangeRequestStatus.SUBMITTED) {
                reviewActionBlockedReason = "Only submitted requests can enter the review workflow.";
            } else if (changeRequest.getReviewStatus() == ReviewStatus.APPROVED) {
                reviewActionBlockedReason = "This request is already review-approved and ready for approval.";
            }
        }

        boolean canApproveScope = accessControlService.hasApprovalAccess(
                changeRequest.getProject().getId(),
                changeRequest.getEnvironment().getId()
        );
        boolean selfApprovalTarget = accessControlService.currentUsername().equals(changeRequest.getRequester().getUsername());
        boolean alreadyProcessed = changeRequest.getApprovalStatus() == ApprovalStatus.APPROVED
                || changeRequest.getApprovalStatus() == ApprovalStatus.REJECTED;
        boolean canApprove = canApproveScope
                && changeRequest.canApproveApproval()
                && !selfApprovalTarget
                && !alreadyProcessed;
        boolean canReject = canApproveScope
                && changeRequest.canRejectApproval()
                && !alreadyProcessed;

        String approvalBlockedReason = null;
        if (canApproveScope) {
            if (alreadyProcessed) {
                approvalBlockedReason = "This request has already been processed.";
            } else if (changeRequest.getReviewStatus() != ReviewStatus.APPROVED
                    || changeRequest.getApprovalStatus() != ApprovalStatus.PENDING) {
                approvalBlockedReason = "Only review-approved requests with pending approval can be approved or rejected.";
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
                changeRequest.getReviewStatus(),
                changeRequest.getApprovalStatus(),
                changeRequest.getMigrationStatus(),
                changeRequest.getExecutionStatus(),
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
