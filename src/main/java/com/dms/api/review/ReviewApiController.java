package com.dms.api.review;

import com.dms.common.api.ApiResponse;
import com.dms.domain.review.dto.ReviewDetailResponse;
import com.dms.domain.review.dto.ReviewListItemResponse;
import com.dms.domain.review.service.ReviewQueryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
public class ReviewApiController {

    private final ReviewQueryService reviewQueryService;

    public ReviewApiController(ReviewQueryService reviewQueryService) {
        this.reviewQueryService = reviewQueryService;
    }

    @GetMapping
    public ApiResponse<List<ReviewListItemResponse>> list() {
        return ApiResponse.success(reviewQueryService.findVisibleReviews());
    }

    @GetMapping("/{changeRequestId}")
    public ApiResponse<ReviewDetailResponse> detail(@PathVariable Long changeRequestId) {
        return ApiResponse.success(reviewQueryService.findDetail(changeRequestId));
    }
}
