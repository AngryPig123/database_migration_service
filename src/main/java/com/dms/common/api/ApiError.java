package com.dms.common.api;

import java.time.Instant;
import java.util.List;

public record ApiError(
        String code,
        String message,
        List<FieldValidationError> fieldErrors,
        Instant timestamp
) {

    public static ApiError of(String code, String message) {
        return new ApiError(code, message, List.of(), Instant.now());
    }

    public static ApiError of(String code, String message, List<FieldValidationError> fieldErrors) {
        return new ApiError(code, message, fieldErrors, Instant.now());
    }
}
