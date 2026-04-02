package com.dms.domain.access.repository;

import com.dms.domain.access.entity.Permission;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

    @EntityGraph(attributePaths = {"user", "project", "environment"})
    List<Permission> findByUserIdAndUseYnOrderByCreatedAtDesc(Long userId, String useYn);

    @EntityGraph(attributePaths = {"user", "project", "environment"})
    List<Permission> findByUserUsernameAndUseYn(String username, String useYn);

    @EntityGraph(attributePaths = {"user", "project", "environment"})
    Optional<Permission> findByIdAndUseYn(Long id, String useYn);
}
