package com.dms.interfaceweb.viewmodel;

public record UserView(
        Long id,
        String username,
        String displayName,
        String email,
        String useYn
) {
}
