package com.dms.domain.change.policy;

import com.dms.common.api.FieldValidationError;
import com.dms.common.error.RequestValidationException;
import com.dms.domain.change.dto.ChangeRequestCreateRequest;
import com.dms.domain.project.entity.ProjectEnvironment;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ChangeRequestPolicyValidator {

    public void validate(ChangeRequestCreateRequest request, ProjectEnvironment environment) {
        List<FieldValidationError> fieldErrors = new ArrayList<>();
        validateProjectEnvironmentScope(request, environment, fieldErrors);
        validateSql(request.sqlContent(), request.changeType().name(), fieldErrors);
        if (!fieldErrors.isEmpty()) {
            throw new RequestValidationException(
                    "CHANGE_REQUEST_VALIDATION_FAILED",
                    "Change request validation failed.",
                    fieldErrors
            );
        }
    }

    public String hash(String sqlContent) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(sqlContent.getBytes()));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is not available.", ex);
        }
    }

    private void validateProjectEnvironmentScope(ChangeRequestCreateRequest request,
                                                 ProjectEnvironment environment,
                                                 List<FieldValidationError> fieldErrors) {
        if (!environment.getProject().getId().equals(request.projectId())) {
            fieldErrors.add(new FieldValidationError(
                    "environmentId",
                    request.environmentId(),
                    "Selected environment does not belong to the selected project.",
                    "PROJECT_ENVIRONMENT_MISMATCH"
            ));
        }
    }

    private void validateSql(String sqlContent, String changeType, List<FieldValidationError> fieldErrors) {
        String normalized = sqlContent == null ? "" : sqlContent.trim();
        if (normalized.isEmpty()) {
            fieldErrors.add(new FieldValidationError("sqlContent", sqlContent, "SQL is required.", "SQL_REQUIRED"));
            return;
        }
        if (!normalized.endsWith(";")) {
            fieldErrors.add(new FieldValidationError(
                    "sqlContent",
                    sqlContent,
                    "SQL must end with a semicolon.",
                    "SQL_MISSING_SEMICOLON"
            ));
        }
        String upper = normalized.toUpperCase();
        if (upper.contains("DROP DATABASE") || upper.contains("DROP SCHEMA")) {
            fieldErrors.add(new FieldValidationError(
                    "sqlContent",
                    sqlContent,
                    "DROP DATABASE and DROP SCHEMA statements are not allowed.",
                    "SQL_FORBIDDEN_STATEMENT"
            ));
        }
        if ("DML".equals(changeType) && upper.contains("DELETE FROM") && !upper.contains("WHERE")) {
            fieldErrors.add(new FieldValidationError(
                    "sqlContent",
                    sqlContent,
                    "DELETE statements for DML changes must include a WHERE clause.",
                    "SQL_UNSAFE_DML"
            ));
        }
    }
}
