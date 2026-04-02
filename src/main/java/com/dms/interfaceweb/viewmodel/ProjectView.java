package com.dms.interfaceweb.viewmodel;

public record ProjectView(
        Long id,
        String code,
        String name,
        String description,
        String useYn
) {
}
