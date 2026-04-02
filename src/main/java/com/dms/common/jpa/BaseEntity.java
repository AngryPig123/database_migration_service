package com.dms.common.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class BaseEntity extends BaseAuditEntity {

    @Column(name = "use_yn", nullable = false, length = 1)
    private String useYn = "Y";

    public String getUseYn() {
        return useYn;
    }

    public boolean isUseYn() {
        return "Y".equalsIgnoreCase(useYn);
    }

    public void markDeleted() {
        this.useYn = "N";
    }
}
