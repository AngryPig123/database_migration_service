package com.dms.domain.permission.repository;

import com.dms.domain.permission.entity.UserProjectEnvironmentPermission;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProjectEnvironmentPermissionRepository extends JpaRepository<UserProjectEnvironmentPermission, Long> {

    List<UserProjectEnvironmentPermission> findByUserIdAndActiveTrue(Long userId);

    Optional<UserProjectEnvironmentPermission> findByUserIdAndEnvironmentIdAndActiveTrue(Long userId, Long environmentId);
}
