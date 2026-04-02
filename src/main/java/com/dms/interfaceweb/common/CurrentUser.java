package com.dms.interfaceweb.common;

import com.dms.common.security.AuthUserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

public record CurrentUser(@AuthenticationPrincipal AuthUserPrincipal principal) {

    public Long userId() {
        return principal != null ? principal.getUserId() : null;
    }

    public String username() {
        return principal != null ? principal.getUsername() : "anonymous";
    }
}
