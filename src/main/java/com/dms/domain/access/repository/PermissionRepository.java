package com.dms.domain.access.repository;

import com.dms.domain.access.entity.Permission;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

    List<Permission> findByUserIdAndUseYnOrderByCreatedAtDesc(Long userId, String useYn);

    List<Permission> findByUserUsernameAndUseYn(String username, String useYn);

    Optional<Permission> findByIdAndUseYn(Long id, String useYn);
}
