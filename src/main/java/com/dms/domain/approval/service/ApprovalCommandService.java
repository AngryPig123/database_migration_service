package com.dms.domain.approval.service;

import com.dms.common.error.BusinessRuleViolationException;
import com.dms.common.error.ResourceNotFoundException;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.approval.dto.ApprovalDecisionResponse;
import com.dms.domain.approval.dto.ApproveChangeRequestRequest;
import com.dms.domain.approval.dto.RejectChangeRequestRequest;
import com.dms.domain.approval.entity.ApprovalAction;
import com.dms.domain.approval.entity.ApprovalHistory;
import com.dms.domain.approval.repository.ApprovalHistoryRepository;
import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.change.policy.SelfApprovalPolicy;
import com.dms.domain.change.repository.ChangeRequestRepository;
import com.dms.domain.change.repository.ChangeRequestRevisionRepository;
import com.dms.domain.review.entity.ChangeRequestReview;
import com.dms.domain.review.entity.ReviewType;
import com.dms.domain.review.repository.ChangeRequestReviewRepository;
import com.dms.domain.user.entity.User;
import com.dms.domain.user.repository.UserRepository;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApprovalCommandService {

    private final ChangeRequestRepository changeRequestRepository;
    private final ChangeRequestRevisionRepository revisionRepository;
    private final ChangeRequestReviewRepository reviewRepository;
    private final ApprovalHistoryRepository approvalHistoryRepository;
    private final UserRepository userRepository;
    private final AccessControlService accessControlService;
    private final SelfApprovalPolicy selfApprovalPolicy;

    public ApprovalCommandService(ChangeRequestRepository changeRequestRepository,
                                  ChangeRequestRevisionRepository revisionRepository,
                                  ChangeRequestReviewRepository reviewRepository,
                                  ApprovalHistoryRepository approvalHistoryRepository,
                                  UserRepository userRepository,
                                  AccessControlService accessControlService,
                                  SelfApprovalPolicy selfApprovalPolicy) {
        this.changeRequestRepository = changeRequestRepository;
        this.revisionRepository = revisionRepository;
        this.reviewRepository = reviewRepository;
        this.approvalHistoryRepository = approvalHistoryRepository;
        this.userRepository = userRepository;
        this.accessControlService = accessControlService;
        this.selfApprovalPolicy = selfApprovalPolicy;
    }

    @Transactional
    public ApprovalDecisionResponse approve(Long changeRequestId, ApproveChangeRequestRequest request) {
        ChangeRequest changeRequest = loadForApproval(changeRequestId);
        User actor = currentUser();
        validateApproval(changeRequest, actor);

        ChangeRequestStatus previousStatus = changeRequest.getStatus();
        changeRequest.approve();
        Integer revisionNo = revisionRepository.findTopByChangeRequestIdOrderByRevisionNoDesc(changeRequestId)
                .map(revision -> revision.getRevisionNo())
                .orElse(1);

        reviewRepository.save(new ChangeRequestReview(
                changeRequest,
                actor,
                ReviewType.APPROVAL,
                request.comment(),
                revisionNo
        ));
        ApprovalHistory history = approvalHistoryRepository.save(new ApprovalHistory(
                changeRequest,
                actor,
                ApprovalAction.APPROVED,
                previousStatus,
                changeRequest.getStatus(),
                request.comment(),
                null,
                Instant.now()
        ));
        return toResponse(changeRequest, history, actor);
    }

    @Transactional
    public ApprovalDecisionResponse reject(Long changeRequestId, RejectChangeRequestRequest request) {
        ChangeRequest changeRequest = loadForApproval(changeRequestId);
        User actor = currentUser();
        validateApproval(changeRequest, actor);

        ChangeRequestStatus previousStatus = changeRequest.getStatus();
        changeRequest.reject();
        Integer revisionNo = revisionRepository.findTopByChangeRequestIdOrderByRevisionNoDesc(changeRequestId)
                .map(revision -> revision.getRevisionNo())
                .orElse(1);

        reviewRepository.save(new ChangeRequestReview(
                changeRequest,
                actor,
                ReviewType.REJECTION,
                request.comment(),
                revisionNo
        ));
        ApprovalHistory history = approvalHistoryRepository.save(new ApprovalHistory(
                changeRequest,
                actor,
                ApprovalAction.REJECTED,
                previousStatus,
                changeRequest.getStatus(),
                request.comment(),
                request.reason(),
                Instant.now()
        ));
        return toResponse(changeRequest, history, actor);
    }

    private ChangeRequest loadForApproval(Long changeRequestId) {
        ChangeRequest changeRequest = changeRequestRepository.findForUpdate(changeRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Change request not found."));
        accessControlService.checkApprovalAction(changeRequest.getProject().getId(), changeRequest.getEnvironment().getId());
        return changeRequest;
    }

    private void validateApproval(ChangeRequest changeRequest, User actor) {
        if (changeRequest.getStatus() != ChangeRequestStatus.REVIEWED) {
            throw new BusinessRuleViolationException("Only change requests in REVIEWED status can be approved or rejected.");
        }
        if (selfApprovalPolicy.isSelfApproval(changeRequest.getRequesterId(), actor.getId())) {
            throw new BusinessRuleViolationException("You cannot approve or reject your own change request.");
        }
    }

    private User currentUser() {
        return userRepository.findByUsername(accessControlService.currentUsername())
                .filter(User::isUseYn)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private ApprovalDecisionResponse toResponse(ChangeRequest changeRequest, ApprovalHistory history, User actor) {
        return new ApprovalDecisionResponse(
                changeRequest.getId(),
                changeRequest.getRequestNo(),
                history.getAction(),
                history.getPreviousStatus(),
                history.getCurrentStatus(),
                actor.getId(),
                actor.getUsername(),
                actor.getDisplayName(),
                history.getComment(),
                history.getReason(),
                history.getActedAt()
        );
    }
}
