package com.dms.api.review;

import com.dms.common.api.ApiResponse;
import com.dms.domain.review.dto.CompleteReviewRequest;
import com.dms.domain.review.dto.RequestChangesRequest;
import com.dms.domain.review.dto.ReviewActionResponse;
import com.dms.domain.review.dto.ReviewDetailResponse;
import com.dms.domain.review.dto.ReviewListItemResponse;
import com.dms.domain.review.dto.StartReviewRequest;
import com.dms.domain.review.service.ReviewCommandService;
import com.dms.domain.review.service.ReviewQueryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
public class ReviewApiController {

    private final ReviewQueryService reviewQueryService;
    private final ReviewCommandService reviewCommandService;

    public ReviewApiController(ReviewQueryService reviewQueryService,
                               ReviewCommandService reviewCommandService) {
        this.reviewQueryService = reviewQueryService;
        this.reviewCommandService = reviewCommandService;
    }

    @GetMapping
    public ApiResponse<List<ReviewListItemResponse>> list() {
        return ApiResponse.success(reviewQueryService.findVisibleReviews());
    }

    @GetMapping("/{changeRequestId}")
    public ApiResponse<ReviewDetailResponse> detail(@PathVariable Long changeRequestId) {
        return ApiResponse.success(reviewQueryService.findDetail(changeRequestId));
    }

    @PostMapping("/{changeRequestId}/start")
    public ApiResponse<ReviewActionResponse> startReview(@PathVariable Long changeRequestId,
                                                         @Valid @RequestBody StartReviewRequest request) {
        return ApiResponse.success(reviewCommandService.startReview(changeRequestId, request));
    }

    @PostMapping("/{changeRequestId}/request-changes")
    public ApiResponse<ReviewActionResponse> requestChanges(@PathVariable Long changeRequestId,
                                                            @Valid @RequestBody RequestChangesRequest request) {
        return ApiResponse.success(reviewCommandService.requestChanges(changeRequestId, request));
    }

    @PostMapping("/{changeRequestId}/complete")
    public ApiResponse<ReviewActionResponse> completeReview(@PathVariable Long changeRequestId,
                                                            @Valid @RequestBody CompleteReviewRequest request) {
        return ApiResponse.success(reviewCommandService.completeReview(changeRequestId, request));
    }
}
