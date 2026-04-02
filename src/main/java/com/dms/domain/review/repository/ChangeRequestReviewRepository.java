package com.dms.domain.review.repository;

import com.dms.domain.review.entity.ChangeRequestReview;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChangeRequestReviewRepository extends JpaRepository<ChangeRequestReview, Long> {

    @EntityGraph(attributePaths = {"changeRequest", "reviewer"})
    List<ChangeRequestReview> findByChangeRequestIdOrderByCreatedAtAsc(Long changeRequestId);

    @EntityGraph(attributePaths = {"changeRequest", "reviewer"})
    List<ChangeRequestReview> findByChangeRequestIdInOrderByCreatedAtAsc(List<Long> changeRequestIds);
}
