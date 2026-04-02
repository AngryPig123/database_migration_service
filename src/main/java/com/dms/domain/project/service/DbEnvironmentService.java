package com.dms.domain.project.service;

import com.dms.common.error.DbConnectionTestException;
import com.dms.common.error.DuplicateResourceException;
import com.dms.common.error.ResourceNotFoundException;
import com.dms.domain.project.dto.DbConnectionTestRequest;
import com.dms.domain.project.dto.DbConnectionTestResponse;
import com.dms.domain.project.dto.DbEnvironmentCreateRequest;
import com.dms.domain.project.dto.DbEnvironmentUpdateRequest;
import com.dms.domain.project.entity.ConnectionTestHistory;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.project.repository.ConnectionTestHistoryRepository;
import com.dms.domain.project.repository.ProjectEnvironmentRepository;
import com.dms.domain.project.repository.ProjectRepository;
import jakarta.transaction.Transactional;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class DbEnvironmentService {

    private static final int CONNECTION_TIMEOUT_SECONDS = 5;

    private final ProjectRepository projectRepository;
    private final ProjectEnvironmentRepository environmentRepository;
    private final ConnectionTestHistoryRepository connectionTestHistoryRepository;

    public DbEnvironmentService(ProjectRepository projectRepository,
                                ProjectEnvironmentRepository environmentRepository,
                                ConnectionTestHistoryRepository connectionTestHistoryRepository) {
        this.projectRepository = projectRepository;
        this.environmentRepository = environmentRepository;
        this.connectionTestHistoryRepository = connectionTestHistoryRepository;
    }

    @Transactional
    public ProjectEnvironment create(Long projectId, DbEnvironmentCreateRequest request) {
        Project project = projectRepository.findByIdAndUseYn(projectId, "Y")
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));
        validateDuplicate(request.dbType(), request.host(), request.port(), request.dbName(), null);
        if (Boolean.TRUE.equals(request.testConnectionRequired())) {
            DbConnectionTestResult testResult = executeConnectionTest(toTestRequest(request));
            if (!testResult.success()) {
                throw new DbConnectionTestException(testResult.exposedMessage(), null);
            }
        }

        ProjectEnvironment environment = new ProjectEnvironment(
                project,
                request.envCode(),
                request.envName(),
                request.dbType(),
                request.host(),
                request.port(),
                request.dbName(),
                request.username(),
                request.password(),
                request.description()
        );
        try {
            return environmentRepository.save(environment);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("A DB environment with the same connection target already exists.");
        }
    }

    public List<ProjectEnvironment> findByProject(Long projectId) {
        return environmentRepository.findByProjectIdAndUseYnOrderBySequenceNoAsc(projectId, "Y");
    }

    public ProjectEnvironment findActive(Long environmentId) {
        return environmentRepository.findByIdAndUseYn(environmentId, "Y")
                .orElseThrow(() -> new ResourceNotFoundException("DB environment not found."));
    }

    @Transactional
    public ProjectEnvironment update(Long environmentId, DbEnvironmentUpdateRequest request) {
        ProjectEnvironment environment = findActive(environmentId);
        validateDuplicate(request.dbType(), request.host(), request.port(), request.dbName(), environmentId);
        if (Boolean.TRUE.equals(request.testConnectionRequired())) {
            DbConnectionTestResult testResult = executeConnectionTest(toTestRequest(request));
            if (!testResult.success()) {
                throw new DbConnectionTestException(testResult.exposedMessage(), null);
            }
        }

        environment.update(
                request.envName(),
                request.dbType(),
                request.host(),
                request.port(),
                request.dbName(),
                request.username(),
                request.password(),
                request.description()
        );
        return environment;
    }

    @Transactional
    public ProjectEnvironment delete(Long environmentId) {
        ProjectEnvironment environment = findActive(environmentId);
        environment.markDeleted();
        return environment;
    }

    @Transactional
    public DbConnectionTestResponse connectionTest(Long environmentId) {
        ProjectEnvironment environment = findActive(environmentId);
        DbConnectionTestResult result = executeConnectionTest(new DbConnectionTestRequest(
                environment.getDbType(),
                environment.getHost(),
                environment.getPort(),
                environment.getDbName(),
                environment.getUsername(),
                environment.getPasswordEnc()
        ));
        saveHistory(environment, result);
        return result.toResponse(environmentId);
    }

    public DbConnectionTestResponse connectionTest(DbConnectionTestRequest request) {
        return executeConnectionTest(request).toResponse(null);
    }

    private void validateDuplicate(String dbType, String host, Integer port, String dbName, Long excludeId) {
        boolean exists = excludeId == null
                ? environmentRepository.existsByDbTypeAndHostAndPortAndDbName(dbType, host, port, dbName)
                : environmentRepository.existsByDbTypeAndHostAndPortAndDbNameAndIdNot(dbType, host, port, dbName, excludeId);
        if (exists) {
            throw new DuplicateResourceException(
                    "A DB environment with the same DB type, host, port, and database name already exists.");
        }
    }

    private DbConnectionTestRequest toTestRequest(DbEnvironmentCreateRequest request) {
        return new DbConnectionTestRequest(
                request.dbType(),
                request.host(),
                request.port(),
                request.dbName(),
                request.username(),
                request.password()
        );
    }

    private DbConnectionTestRequest toTestRequest(DbEnvironmentUpdateRequest request) {
        return new DbConnectionTestRequest(
                request.dbType(),
                request.host(),
                request.port(),
                request.dbName(),
                request.username(),
                request.password()
        );
    }

    private DbConnectionTestResult executeConnectionTest(DbConnectionTestRequest request) {
        Instant start = Instant.now();
        try {
            DriverManager.setLoginTimeout(CONNECTION_TIMEOUT_SECONDS);
            try (Connection ignored = DriverManager.getConnection(
                    buildJdbcUrl(request.dbType(), request.host(), request.port(), request.dbName()),
                    request.username(),
                    request.password())) {
                long elapsed = Duration.between(start, Instant.now()).toMillis();
                return new DbConnectionTestResult(true, "Connection successful.", null, elapsed, null);
            }
        } catch (Exception ex) {
            long elapsed = Math.max(Duration.between(start, Instant.now()).toMillis(), 0L);
            String exposedMessage = toExposedMessage(ex);
            String errorCode = toErrorCode(ex);
            return new DbConnectionTestResult(false, exposedMessage, ex.getMessage(), elapsed, errorCode);
        }
    }

    private void saveHistory(ProjectEnvironment environment, DbConnectionTestResult result) {
        connectionTestHistoryRepository.save(new ConnectionTestHistory(
                environment,
                environment.getDbType(),
                environment.getHost(),
                environment.getPort(),
                environment.getDbName(),
                result.success(),
                result.exposedMessage(),
                result.internalMessage(),
                result.elapsedMs(),
                Instant.now()
        ));
    }

    private String buildJdbcUrl(String dbType, String host, Integer port, String dbName) {
        if ("POSTGRESQL".equalsIgnoreCase(dbType)) {
            return "jdbc:postgresql://" + host + ":" + port + "/" + dbName + "?connectTimeout=5&socketTimeout=5";
        }
        throw new DbConnectionTestException("Unsupported DB type: " + dbType, null);
    }

    private String toExposedMessage(Exception ex) {
        String message = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
        if (message.contains("timeout")) {
            return "Connection timed out.";
        }
        if (message.contains("authentication") || message.contains("password")) {
            return "Database authentication failed.";
        }
        if (message.contains("refused") || message.contains("unknown host") || message.contains("no route")) {
            return "Unable to reach the database host.";
        }
        return "Database connection test failed.";
    }

    private String toErrorCode(Exception ex) {
        String message = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
        if (message.contains("timeout")) {
            return "TIMEOUT";
        }
        if (message.contains("authentication") || message.contains("password")) {
            return "AUTH_FAILED";
        }
        if (message.contains("refused") || message.contains("unknown host") || message.contains("no route")) {
            return "HOST_UNREACHABLE";
        }
        return "CONNECTION_FAILED";
    }

    private record DbConnectionTestResult(
            boolean success,
            String exposedMessage,
            String internalMessage,
            long elapsedMs,
            String errorCode
    ) {
        private DbConnectionTestResponse toResponse(Long environmentId) {
            return new DbConnectionTestResponse(environmentId, success, exposedMessage, elapsedMs, errorCode);
        }
    }
}
