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
import com.dms.domain.review.entity.ChangeRequestReview;
import com.dms.domain.review.repository.ChangeRequestReviewRepository;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ReviewQueryService {

    private static final List<ChangeRequestStatus> REVIEW_VISIBLE_STATUSES = EnumSet.complementOf(
            EnumSet.of(ChangeRequestStatus.DRAFT, ChangeRequestStatus.CANCELLED)
    ).stream().toList();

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
        List<ChangeRequest> changeRequests = changeRequestRepository
                .findByStatusInAndUseYnOrderByUpdatedAtDesc(REVIEW_VISIBLE_STATUSES, "Y")
                .stream()
                .filter(changeRequest -> accessControlService.hasEnvironmentReadAccess(changeRequest.getEnvironment().getId()))
                .toList();

        List<Long> changeRequestIds = changeRequests.stream().map(ChangeRequest::getId).toList();
        Map<Long, List<ChangeRequestReview>> reviewsByRequestId = changeRequestIds.isEmpty()
                ? Map.of()
                : reviewRepository.findByChangeRequestIdInOrderByCreatedAtAsc(changeRequestIds).stream()
                .collect(Collectors.groupingBy(review -> review.getChangeRequest().getId()));

        return changeRequests.stream()
                .map(changeRequest -> {
                    List<ChangeRequestReview> reviews = reviewsByRequestId.getOrDefault(changeRequest.getId(), List.of());
                    ChangeRequestReview latestReview = reviews.isEmpty() ? null : reviews.get(reviews.size() - 1);
                    return new ReviewListItemResponse(
                            changeRequest.getId(),
                            changeRequest.getRequestNo(),
                            changeRequest.getProject().getId(),
                            changeRequest.getProject().getCode(),
                            changeRequest.getProject().getName(),
                            changeRequest.getEnvironment().getId(),
                            changeRequest.getEnvironment().getCode(),
                            changeRequest.getEnvironment().getName(),
                            changeRequest.getRequesterId(),
                            changeRequest.getRequester().getUsername(),
                            changeRequest.getRequester().getDisplayName(),
                            changeRequest.getTitle(),
                            changeRequest.getStatus(),
                            reviews.size(),
                            latestReview != null ? latestReview.getReviewType() : null,
                            latestReview != null ? latestReview.getCreatedAt() : null,
                            changeRequest.getCreatedAt()
                    );
                })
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
                changeRequest.getRequesterId(),
                changeRequest.getRequester().getUsername(),
                changeRequest.getRequester().getDisplayName(),
                changeRequest.getCurrentSql(),
                changeRequest.getRollbackPlan(),
                changeRequest.getImpactSummary(),
                changeRequest.getTicketRef(),
                latestRevision != null ? latestRevision.getRevisionNo() : null,
                latestRevision != null ? latestRevision.getValidationResult() : null,
                changeRequest.getRequestedAt(),
                changeRequest.getReviewedAt(),
                changeRequest.getApprovedAt(),
                changeRequest.getRejectedAt(),
                changeRequest.getCreatedAt(),
                reviews,
                approvals
        );
    }
}
