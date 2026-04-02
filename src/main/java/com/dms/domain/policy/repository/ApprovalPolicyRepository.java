package com.dms.domain.policy.repository;

import com.dms.domain.policy.entity.ApprovalPolicy;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalPolicyRepository extends JpaRepository<ApprovalPolicy, Long> {

    Optional<ApprovalPolicy> findFirstByEnvironmentIdAndActiveTrue(Long environmentId);
}
