package com.dms.api.approval;

import com.dms.common.api.ApiResponse;
import com.dms.domain.approval.dto.ApprovalDecisionResponse;
import com.dms.domain.approval.dto.ApproveChangeRequestRequest;
import com.dms.domain.approval.dto.RejectChangeRequestRequest;
import com.dms.domain.approval.service.ApprovalCommandService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalApiController {

    private final ApprovalCommandService approvalCommandService;

    public ApprovalApiController(ApprovalCommandService approvalCommandService) {
        this.approvalCommandService = approvalCommandService;
    }

    @PostMapping("/{changeRequestId}/approve")
    public ApiResponse<ApprovalDecisionResponse> approve(@PathVariable Long changeRequestId,
                                                         @Valid @RequestBody ApproveChangeRequestRequest request) {
        return ApiResponse.success(approvalCommandService.approve(changeRequestId, request));
    }

    @PostMapping("/{changeRequestId}/reject")
    public ApiResponse<ApprovalDecisionResponse> reject(@PathVariable Long changeRequestId,
                                                        @Valid @RequestBody RejectChangeRequestRequest request) {
        return ApiResponse.success(approvalCommandService.reject(changeRequestId, request));
    }
}
