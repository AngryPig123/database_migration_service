package com.dms.domain.change.entity;

import com.dms.common.jpa.BaseAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "change_request_revisions")
public class ChangeRequestRevision extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "change_request_id", nullable = false)
    private ChangeRequest changeRequest;

    @Column(nullable = false)
    private Integer revisionNo;

    @Column(nullable = false, columnDefinition = "text")
    private String sqlContent;

    @Column(nullable = false, length = 128)
    private String sqlHash;

    @Column(length = 500)
    private String changeSummary;

    @Column(columnDefinition = "text")
    private String validationResult;

    protected ChangeRequestRevision() {
    }

    public ChangeRequestRevision(ChangeRequest changeRequest, Integer revisionNo, String sqlContent, String sqlHash,
                                 String changeSummary, String validationResult) {
        this.changeRequest = changeRequest;
        this.revisionNo = revisionNo;
        this.sqlContent = sqlContent;
        this.sqlHash = sqlHash;
        this.changeSummary = changeSummary;
        this.validationResult = validationResult;
    }

    public Long getId() {
        return super.getId();
    }

    public ChangeRequest getChangeRequest() {
        return changeRequest;
    }

    public Integer getRevisionNo() {
        return revisionNo;
    }

    public String getSqlContent() {
        return sqlContent;
    }

    public String getSqlHash() {
        return sqlHash;
    }

    public String getChangeSummary() {
        return changeSummary;
    }

    public String getValidationResult() {
        return validationResult;
    }
}
