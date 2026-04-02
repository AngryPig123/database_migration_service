package com.dms.common.api;

public record FieldValidationError(
        String field,
        Object rejectedValue,
        String message,
        String code
) {
}
