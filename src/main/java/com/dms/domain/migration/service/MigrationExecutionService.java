package com.dms.domain.migration.service;

import com.dms.common.error.BusinessRuleViolationException;
import com.dms.common.error.ResourceNotFoundException;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.change.repository.ChangeRequestRepository;
import com.dms.domain.execution.entity.ExecutionHistory;
import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.execution.entity.ExecutionType;
import com.dms.domain.execution.repository.ExecutionHistoryRepository;
import com.dms.domain.migration.dto.MigrationExecuteResponse;
import com.dms.domain.migration.dto.MigrationExecutionStatusResponse;
import com.dms.domain.migration.entity.MigrationGeneratedStatus;
import com.dms.domain.migration.entity.MigrationMapping;
import com.dms.domain.migration.repository.MigrationMappingRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import org.flywaydb.core.Flyway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class MigrationExecutionService {

    private static final DateTimeFormatter VERSION_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneOffset.UTC);

    private final ChangeRequestRepository changeRequestRepository;
    private final MigrationMappingRepository migrationMappingRepository;
    private final ExecutionHistoryRepository executionHistoryRepository;
    private final AccessControlService accessControlService;
    private final TransactionTemplate transactionTemplate;

    public MigrationExecutionService(ChangeRequestRepository changeRequestRepository,
                                     MigrationMappingRepository migrationMappingRepository,
                                     ExecutionHistoryRepository executionHistoryRepository,
                                     AccessControlService accessControlService,
                                     PlatformTransactionManager transactionManager) {
        this.changeRequestRepository = changeRequestRepository;
        this.migrationMappingRepository = migrationMappingRepository;
        this.executionHistoryRepository = executionHistoryRepository;
        this.accessControlService = accessControlService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public MigrationExecuteResponse execute(Long changeRequestId) {
        ExecutionPreparation preparation = transactionTemplate.execute(status -> prepareExecution(changeRequestId));
        try {
            runFlyway(preparation);
            return transactionTemplate.execute(status -> markExecutionSuccess(preparation));
        } catch (RuntimeException ex) {
            transactionTemplate.executeWithoutResult(status -> markExecutionFailure(preparation, ex));
            throw new BusinessRuleViolationException("Migration execution failed. " + userSafeMessage(ex));
        }
    }

    public MigrationExecutionStatusResponse getStatus(Long changeRequestId) {
        ChangeRequest changeRequest = changeRequestRepository.findByIdAndUseYn(changeRequestId, "Y")
                .orElseThrow(() -> new ResourceNotFoundException("Change request not found."));
        accessControlService.checkEnvironmentRead(changeRequest.getEnvironment().getId());

        MigrationMapping mapping = migrationMappingRepository.findByChangeRequest_Id(changeRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Migration mapping not found."));
        Optional<ExecutionHistory> latestExecution = executionHistoryRepository
                .findTopByMigrationMapping_IdOrderByExecutedAtDesc(mapping.getId());

        return new MigrationExecutionStatusResponse(
                changeRequest.getId(),
                changeRequest.getRequestNo(),
                mapping.getId(),
                mapping.getFlywayVersion(),
                mapping.getFileName(),
                mapping.getGeneratedStatus(),
                changeRequest.getEnvironment().getId(),
                changeRequest.getEnvironment().getCode(),
                changeRequest.getEnvironment().getName(),
                latestExecution.map(ExecutionHistory::getId).orElse(null),
                latestExecution.map(ExecutionHistory::getExecutionStatus).orElse(null),
                latestExecution.map(ExecutionHistory::getExecutedAt).orElse(null),
                latestExecution.map(ExecutionHistory::getErrorMessage).orElse(null)
        );
    }

    private ExecutionPreparation prepareExecution(Long changeRequestId) {
        ChangeRequest changeRequest = changeRequestRepository.findForUpdate(changeRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Change request not found."));
        accessControlService.checkMigrationExecution(changeRequest.getProject().getId(), changeRequest.getEnvironment().getId());
        validateExecutable(changeRequest);

        MigrationMapping mapping = migrationMappingRepository.findByChangeRequest_Id(changeRequestId)
                .orElseGet(() -> createMigrationMapping(changeRequest));
        ExecutionHistory executionHistory = executionHistoryRepository.save(new ExecutionHistory(
                mapping,
                changeRequest.getEnvironment(),
                ExecutionStatus.RUNNING,
                ExecutionType.MANUAL,
                mapping.getFlywayVersion(),
                mapping.getFlywayDescription(),
                accessControlService.currentUsername(),
                Instant.now(),
                false,
                null,
                null,
                null,
                false,
                null
        ));
        executionHistory.markRunning();

        return new ExecutionPreparation(
                changeRequest.getId(),
                mapping.getId(),
                executionHistory.getId(),
                Path.of(mapping.getFilePath()).getParent().toString(),
                changeRequest.getEnvironment().getDbType(),
                changeRequest.getEnvironment().getHost(),
                changeRequest.getEnvironment().getPort(),
                changeRequest.getEnvironment().getDbName(),
                changeRequest.getEnvironment().getUsername(),
                changeRequest.getEnvironment().getPasswordEnc()
        );
    }

    private MigrationExecuteResponse markExecutionSuccess(ExecutionPreparation preparation) {
        MigrationMapping mapping = migrationMappingRepository.findById(preparation.migrationId())
                .orElseThrow(() -> new ResourceNotFoundException("Migration mapping not found."));
        ExecutionHistory executionHistory = executionHistoryRepository.findById(preparation.executionId())
                .orElseThrow(() -> new ResourceNotFoundException("Execution history not found."));
        ChangeRequest changeRequest = changeRequestRepository.findForUpdate(preparation.changeRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Change request not found."));

        executionHistory.markSuccess();
        changeRequest.markApplied();

        return new MigrationExecuteResponse(
                changeRequest.getId(),
                changeRequest.getRequestNo(),
                mapping.getId(),
                mapping.getFlywayVersion(),
                mapping.getFileName(),
                mapping.getFilePath(),
                mapping.getGeneratedStatus(),
                executionHistory.getId(),
                executionHistory.getExecutionStatus(),
                executionHistory.getExecutedAt(),
                "Migration executed successfully."
        );
    }

    private void markExecutionFailure(ExecutionPreparation preparation, Exception ex) {
        ExecutionHistory executionHistory = executionHistoryRepository.findById(preparation.executionId())
                .orElseThrow(() -> new ResourceNotFoundException("Execution history not found."));
        ChangeRequest changeRequest = changeRequestRepository.findForUpdate(preparation.changeRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Change request not found."));
        executionHistory.markFailure(errorCode(ex), userSafeMessage(ex), technicalMessage(ex));
        changeRequest.markFailed();
    }

    private void runFlyway(ExecutionPreparation preparation) {
        Flyway.configure()
                .dataSource(
                        jdbcUrl(preparation.dbType(), preparation.host(), preparation.port(), preparation.dbName()),
                        preparation.username(),
                        preparation.password()
                )
                .locations("filesystem:" + preparation.location())
                .baselineOnMigrate(true)
                .load()
                .migrate();
    }

    private MigrationMapping createMigrationMapping(ChangeRequest changeRequest) {
        String version = VERSION_FORMATTER.format(Instant.now()) + "_" + changeRequest.getId();
        String description = sanitizeDescription(changeRequest.getTitle());
        String fileName = "V" + version + "__" + description + ".sql";
        Path directory = Path.of("flyway-migrations", changeRequest.getProject().getCode());
        Path filePath = directory.resolve(fileName);

        try {
            Files.createDirectories(directory);
            Files.writeString(filePath, changeRequest.getCurrentSql() + System.lineSeparator(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new BusinessRuleViolationException("Failed to create migration file.");
        }

        String checksum = checksum(changeRequest.getCurrentSql());
        MigrationMapping mapping = migrationMappingRepository.save(new MigrationMapping(
                changeRequest,
                changeRequest.getProject(),
                changeRequest.getEnvironment(),
                version,
                changeRequest.getTitle(),
                fileName,
                filePath.toAbsolutePath().toString(),
                changeRequest.getCurrentSqlHash(),
                checksum,
                MigrationGeneratedStatus.GENERATED,
                Instant.now(),
                accessControlService.currentUsername()
        ));
        mapping.markGenerated(checksum, filePath.toAbsolutePath().toString(), accessControlService.currentUsername());
        changeRequest.markGenerated();
        return mapping;
    }

    private void validateExecutable(ChangeRequest changeRequest) {
        if (changeRequest.getStatus() != ChangeRequestStatus.APPROVED
                && changeRequest.getStatus() != ChangeRequestStatus.GENERATED
                && changeRequest.getStatus() != ChangeRequestStatus.FAILED) {
            throw new BusinessRuleViolationException("Only APPROVED, GENERATED, or FAILED change requests can be executed.");
        }
        String environmentCode = changeRequest.getEnvironment().getCode().toUpperCase(Locale.ROOT);
        if (environmentCode.equals("PRD") || environmentCode.equals("PROD")) {
            throw new BusinessRuleViolationException("Automatic migration execution is disabled for production environments.");
        }
    }

    private String jdbcUrl(String dbType, String host, int port, String dbName) {
        if (!"POSTGRESQL".equalsIgnoreCase(dbType)) {
            throw new BusinessRuleViolationException("Only PostgreSQL Flyway execution is currently supported.");
        }
        return "jdbc:postgresql://" + host + ":" + port + "/" + dbName;
    }

    private String sanitizeDescription(String title) {
        return title.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
    }

    private String checksum(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(content.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is not available.", ex);
        }
    }

    private String errorCode(Exception ex) {
        return "MIGRATION_EXECUTION_FAILED";
    }

    private String userSafeMessage(Exception ex) {
        String message = ex.getMessage();
        if (message == null || message.isBlank()) {
            return "Migration execution failed.";
        }
        return message.length() > 300 ? message.substring(0, 300) : message;
    }

    private String technicalMessage(Exception ex) {
        String message = ex.toString();
        return message.length() > 2000 ? message.substring(0, 2000) : message;
    }

    private record ExecutionPreparation(
            Long changeRequestId,
            Long migrationId,
            Long executionId,
            String location,
            String dbType,
            String host,
            Integer port,
            String dbName,
            String username,
            String password
    ) {
    }
}
