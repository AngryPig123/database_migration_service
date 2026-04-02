package com.dms.common.error;

import com.dms.common.api.FieldValidationError;
import java.util.List;

public class RequestValidationException extends RuntimeException {

    private final String code;
    private final List<FieldValidationError> fieldErrors;

    public RequestValidationException(String code, String message, List<FieldValidationError> fieldErrors) {
        super(message);
        this.code = code;
        this.fieldErrors = List.copyOf(fieldErrors);
    }

    public String getCode() {
        return code;
    }

    public List<FieldValidationError> getFieldErrors() {
        return fieldErrors;
    }
}
