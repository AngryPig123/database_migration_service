package com.dms.domain.user.service;

import com.dms.domain.user.entity.User;
import com.dms.domain.user.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class UserApiService {

    private final UserRepository userRepository;

    public UserApiService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> findAllActive() {
        return userRepository.findByUseYnOrderByCreatedAtDesc("Y");
    }
}
