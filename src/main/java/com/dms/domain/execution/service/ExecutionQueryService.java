package com.dms.domain.execution.service;

import com.dms.common.error.AccessDeniedBusinessException;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.execution.dto.ExecutionDashboardDatasetResponse;
import com.dms.domain.execution.dto.ExecutionDashboardResponse;
import com.dms.domain.execution.dto.ExecutionHistoryResponse;
import com.dms.domain.execution.entity.ExecutionHistory;
import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.execution.repository.ExecutionHistoryRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ExecutionQueryService {

    private final ExecutionHistoryRepository executionHistoryRepository;
    private final AccessControlService accessControlService;

    public ExecutionQueryService(ExecutionHistoryRepository executionHistoryRepository,
                                 AccessControlService accessControlService) {
        this.executionHistoryRepository = executionHistoryRepository;
        this.accessControlService = accessControlService;
    }

    public List<ExecutionHistoryResponse> findExecutions(Long projectId,
                                                         Long environmentId,
                                                         LocalDate from,
                                                         LocalDate to,
                                                         ExecutionStatus status) {
        assertScopeAccess(projectId, environmentId);

        Instant fromInstant = from != null ? from.atStartOfDay().toInstant(ZoneOffset.UTC) : null;
        Instant toInstant = to != null ? to.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).minusMillis(1) : null;
        return executionHistoryRepository.search(projectId, environmentId, status, fromInstant, toInstant).stream()
                .map(this::toResponse)
                .toList();
    }

    public ExecutionDashboardResponse getExecutionDashboard(Long projectId,
                                                            Long environmentId,
                                                            LocalDate from,
                                                            LocalDate to) {
        assertScopeAccess(projectId, environmentId);

        LocalDate fromDate = from != null ? from : LocalDate.now().minusDays(6);
        LocalDate toDate = to != null ? to : LocalDate.now();
        Instant fromInstant = fromDate.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant toInstant = toDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).minusMillis(1);
        List<String> labels = buildLabels(fromDate, toDate);

        Map<String, Map<String, Long>> datasets = new LinkedHashMap<>();
        for (ExecutionStatus executionStatus : List.of(
                ExecutionStatus.SUCCESS,
                ExecutionStatus.FAILED,
                ExecutionStatus.REJECTED,
                ExecutionStatus.RUNNING
        )) {
            datasets.put(executionStatus.name(), zeroFilled(labels));
        }
        for (Object[] row : executionHistoryRepository.aggregateExecutionTrend(fromInstant, toInstant, projectId, environmentId)) {
            String label = row[0].toString();
            String status = row[1].toString();
            long count = ((Number) row[2]).longValue();
            if (datasets.containsKey(status)) {
                datasets.get(status).put(label, count);
            }
        }

        return new ExecutionDashboardResponse(
                labels,
                datasets.entrySet().stream()
                        .map(entry -> new ExecutionDashboardDatasetResponse(entry.getKey(), new ArrayList<>(entry.getValue().values())))
                        .toList()
        );
    }

    private void assertScopeAccess(Long projectId, Long environmentId) {
        if (environmentId != null) {
            accessControlService.checkEnvironmentRead(environmentId);
            return;
        }
        if (projectId != null) {
            accessControlService.checkProjectRead(projectId);
            return;
        }
        if (!accessControlService.isAdmin()) {
            throw new AccessDeniedBusinessException("A scoped projectId or environmentId is required.");
        }
    }

    private ExecutionHistoryResponse toResponse(ExecutionHistory executionHistory) {
        return new ExecutionHistoryResponse(
                executionHistory.getId(),
                executionHistory.getMigrationMapping().getId(),
                executionHistory.getMigrationMapping().getChangeRequestId(),
                executionHistory.getMigrationMapping().getChangeRequest().getRequestNo(),
                executionHistory.getEnvironment().getProject().getId(),
                executionHistory.getEnvironment().getProject().getCode(),
                executionHistory.getEnvironment().getProject().getName(),
                executionHistory.getEnvironment().getId(),
                executionHistory.getEnvironment().getCode(),
                executionHistory.getEnvironment().getName(),
                executionHistory.getFlywayVersion(),
                executionHistory.getFlywayDescription(),
                executionHistory.getExecutionStatus(),
                executionHistory.getExecutionType(),
                executionHistory.getExecutedBy(),
                executionHistory.getExecutedAt(),
                executionHistory.isSuccess(),
                executionHistory.getErrorCode(),
                executionHistory.getErrorMessage(),
                executionHistory.isDriftDetected()
        );
    }

    private Map<String, Long> zeroFilled(List<String> labels) {
        Map<String, Long> values = new LinkedHashMap<>();
        for (String label : labels) {
            values.put(label, 0L);
        }
        return values;
    }

    private List<String> buildLabels(LocalDate fromDate, LocalDate toDate) {
        List<String> labels = new ArrayList<>();
        LocalDate cursor = fromDate;
        while (!cursor.isAfter(toDate)) {
            labels.add(cursor.toString());
            cursor = cursor.plusDays(1);
        }
        return labels;
    }
}
