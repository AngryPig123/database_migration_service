package com.dms.domain.user.repository;

import com.dms.domain.user.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByIdAndUseYn(Long id, String useYn);

    List<User> findByUseYnOrderByCreatedAtDesc(String useYn);
}
