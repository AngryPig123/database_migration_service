package com.dms.domain.review.entity;

import com.dms.common.jpa.BaseAuditEntity;
import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "change_request_reviews")
public class ChangeRequestReview extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "change_request_id", nullable = false)
    private ChangeRequest changeRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReviewType reviewType;

    @Column(columnDefinition = "text")
    private String comment;

    @Column(nullable = false)
    private Integer reviewedRevisionNo;

    protected ChangeRequestReview() {
    }

    public ChangeRequestReview(ChangeRequest changeRequest, User reviewer, ReviewType reviewType, String comment,
                               Integer reviewedRevisionNo) {
        this.changeRequest = changeRequest;
        this.reviewer = reviewer;
        this.reviewType = reviewType;
        this.comment = comment;
        this.reviewedRevisionNo = reviewedRevisionNo;
    }

    public Long getId() {
        return super.getId();
    }

    public ChangeRequest getChangeRequest() {
        return changeRequest;
    }

    public User getReviewer() {
        return reviewer;
    }

    public ReviewType getReviewType() {
        return reviewType;
    }

    public String getComment() {
        return comment;
    }

    public Integer getReviewedRevisionNo() {
        return reviewedRevisionNo;
    }
}
