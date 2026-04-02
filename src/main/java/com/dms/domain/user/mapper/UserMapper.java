package com.dms.domain.user.mapper;

import com.dms.domain.user.dto.UserResponse;
import com.dms.domain.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getEmail(),
                user.getUseYn()
        );
    }
}
