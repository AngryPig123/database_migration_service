package com.dms.domain.project.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.dms.common.error.DuplicateResourceException;
import com.dms.domain.project.dto.DbEnvironmentCreateRequest;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.repository.ConnectionTestHistoryRepository;
import com.dms.domain.project.repository.ProjectEnvironmentRepository;
import com.dms.domain.project.repository.ProjectRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DbEnvironmentServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectEnvironmentRepository environmentRepository;

    @Mock
    private ConnectionTestHistoryRepository connectionTestHistoryRepository;

    private DbEnvironmentService dbEnvironmentService;

    @BeforeEach
    void setUp() {
        dbEnvironmentService = new DbEnvironmentService(
                projectRepository,
                environmentRepository,
                connectionTestHistoryRepository
        );
    }

    @Test
    void createShouldRejectDuplicateConnectionTarget() {
        Project project = new Project("BILLING", "Billing", "desc");
        when(projectRepository.findByIdAndUseYn(1L, "Y")).thenReturn(Optional.of(project));
        when(environmentRepository.existsByDbTypeAndHostAndPortAndDbName("POSTGRESQL", "localhost", 5432, "billing"))
                .thenReturn(true);

        DbEnvironmentCreateRequest request = new DbEnvironmentCreateRequest(
                "DEV",
                "Development",
                "POSTGRESQL",
                "localhost",
                5432,
                "billing",
                "dev_user",
                "dev_pass",
                "desc",
                false
        );

        assertThatThrownBy(() -> dbEnvironmentService.create(1L, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("same DB type");
    }
}
