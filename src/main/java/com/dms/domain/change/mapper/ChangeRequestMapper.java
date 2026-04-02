package com.dms.domain.change.mapper;

import com.dms.domain.change.dto.ChangeRequestResponse;
import com.dms.domain.change.entity.ChangeRequest;
import org.springframework.stereotype.Component;

@Component
public class ChangeRequestMapper {

    public ChangeRequestResponse toResponse(ChangeRequest changeRequest) {
        return new ChangeRequestResponse(
                changeRequest.getId(),
                changeRequest.getRequestNo(),
                changeRequest.getProject().getId(),
                changeRequest.getEnvironment().getId(),
                changeRequest.getRequesterId(),
                changeRequest.getTitle(),
                changeRequest.getDescription(),
                changeRequest.getChangeType(),
                changeRequest.getStatus(),
                changeRequest.getReviewStatus(),
                changeRequest.getApprovalStatus(),
                changeRequest.getMigrationStatus(),
                changeRequest.getExecutionStatus(),
                changeRequest.getCurrentSql(),
                changeRequest.getRollbackPlan(),
                changeRequest.getImpactSummary(),
                changeRequest.getTicketRef(),
                changeRequest.getRequestedAt(),
                changeRequest.getCreatedAt()
        );
    }
}
