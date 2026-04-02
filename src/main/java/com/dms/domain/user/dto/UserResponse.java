package com.dms.domain.user.dto;

public record UserResponse(
        Long userId,
        String username,
        String displayName,
        String email,
        String useYn
) {
}
