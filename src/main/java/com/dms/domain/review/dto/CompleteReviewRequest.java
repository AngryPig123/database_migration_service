package com.dms.domain.review.dto;

import jakarta.validation.constraints.Size;

public record CompleteReviewRequest(
        @Size(max = 500) String comment
) {
}
