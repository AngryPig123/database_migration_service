package com.dms.domain.change.policy;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dms.common.error.RequestValidationException;
import com.dms.domain.change.dto.ChangeRequestCreateRequest;
import com.dms.domain.change.entity.ChangeType;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class ChangeRequestPolicyValidatorTest {

    private final ChangeRequestPolicyValidator validator = new ChangeRequestPolicyValidator();

    @Test
    void validateShouldPassForSafeSql() {
        Project project = new Project("BILLING", "Billing", "desc");
        ReflectionTestUtils.setField(project, "id", 1L);
        ProjectEnvironment environment = new ProjectEnvironment(
                project,
                "DEV",
                "Development",
                "POSTGRESQL",
                "localhost",
                5432,
                "billing",
                "dev_user",
                "dev_pass",
                "desc"
        );
        ReflectionTestUtils.setField(environment, "id", 10L);
        ChangeRequestCreateRequest request = new ChangeRequestCreateRequest(
                1L,
                10L,
                "Add table",
                "Create a new table",
                ChangeType.DDL,
                "create table sample(id bigint);",
                "drop table sample;",
                "new table",
                "TICKET-1",
                true
        );

        assertThatCode(() -> validator.validate(request, environment))
                .doesNotThrowAnyException();
    }

    @Test
    void validateShouldRejectForbiddenSql() {
        Project project = new Project("BILLING", "Billing", "desc");
        ReflectionTestUtils.setField(project, "id", 1L);
        ProjectEnvironment environment = new ProjectEnvironment(
                project,
                "DEV",
                "Development",
                "POSTGRESQL",
                "localhost",
                5432,
                "billing",
                "dev_user",
                "dev_pass",
                "desc"
        );
        ReflectionTestUtils.setField(environment, "id", 10L);
        ChangeRequestCreateRequest request = new ChangeRequestCreateRequest(
                1L,
                10L,
                "Drop schema",
                "dangerous",
                ChangeType.DDL,
                "drop schema public;",
                null,
                null,
                null,
                true
        );

        assertThatThrownBy(() -> validator.validate(request, environment))
                .isInstanceOf(RequestValidationException.class)
                .hasMessageContaining("validation failed");
    }
}
