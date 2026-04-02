package com.dms.domain.change.policy;

import org.springframework.stereotype.Component;

@Component
public class SelfApprovalPolicy {

    public boolean isSelfApproval(Long requesterId, Long approverId) {
        return requesterId != null && requesterId.equals(approverId);
    }
}
