package com.dms.domain.dashboard.service;

import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.change.repository.ChangeRequestRepository;
import com.dms.domain.dashboard.dto.DashboardChartResponse;
import com.dms.domain.dashboard.dto.DashboardFilters;
import com.dms.domain.dashboard.dto.DashboardResponse;
import com.dms.domain.dashboard.dto.DashboardSeriesResponse;
import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.execution.repository.ExecutionHistoryRepository;
import com.dms.domain.project.repository.ConnectionTestHistoryRepository;
import com.dms.domain.project.repository.ProjectRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final ProjectRepository projectRepository;
    private final ConnectionTestHistoryRepository connectionTestHistoryRepository;
    private final ChangeRequestRepository changeRequestRepository;
    private final ExecutionHistoryRepository executionHistoryRepository;

    public DashboardService(ProjectRepository projectRepository,
                            ConnectionTestHistoryRepository connectionTestHistoryRepository,
                            ChangeRequestRepository changeRequestRepository,
                            ExecutionHistoryRepository executionHistoryRepository) {
        this.projectRepository = projectRepository;
        this.connectionTestHistoryRepository = connectionTestHistoryRepository;
        this.changeRequestRepository = changeRequestRepository;
        this.executionHistoryRepository = executionHistoryRepository;
    }

    public DashboardSummary getSummary() {
        return new DashboardSummary(
                projectRepository.count(),
                changeRequestRepository.count(),
                executionHistoryRepository.count()
        );
    }

    public DashboardResponse getDashboard(DashboardFilters filters) {
        LocalDate fromDate = filters.from() != null ? filters.from() : LocalDate.now().minusDays(6);
        LocalDate toDate = filters.to() != null ? filters.to() : LocalDate.now();
        Instant from = fromDate.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant to = toDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).minusMillis(1);
        List<String> labels = buildLabels(fromDate, toDate);

        DashboardChartResponse projectTrend = toSingleSeriesChart(
                labels,
                "Projects",
                projectRepository.aggregateProjectTrend(from, to, filters.projectId())
        );
        DashboardChartResponse environmentTrend = toBooleanSeriesChart(
                labels,
                connectionTestHistoryRepository.aggregateEnvironmentTrend(from, to, filters.environmentId()),
                "Connection Success",
                "Connection Failure"
        );
        DashboardChartResponse changeRequestTrend = toEnumSeriesChart(
                labels,
                changeRequestRepository.aggregateStatusTrend(from, to, filters.projectId()),
                List.of(ChangeRequestStatus.DRAFT.name(), ChangeRequestStatus.SUBMITTED.name(), ChangeRequestStatus.CANCELLED.name())
        );
        DashboardChartResponse executionTrend = toEnumSeriesChart(
                labels,
                executionHistoryRepository.aggregateExecutionTrend(from, to, filters.projectId(), filters.environmentId()),
                List.of(
                        ExecutionStatus.SUCCESS.name(),
                        ExecutionStatus.FAILED.name(),
                        ExecutionStatus.REJECTED.name(),
                        ExecutionStatus.RUNNING.name()
                )
        );
        return new DashboardResponse(projectTrend, environmentTrend, changeRequestTrend, executionTrend);
    }

    private DashboardChartResponse toSingleSeriesChart(List<String> labels, String name, List<Object[]> rows) {
        Map<String, Long> valueByDate = new LinkedHashMap<>();
        for (String label : labels) {
            valueByDate.put(label, 0L);
        }
        for (Object[] row : rows) {
            valueByDate.put(row[0].toString(), ((Number) row[1]).longValue());
        }
        return new DashboardChartResponse(labels, List.of(new DashboardSeriesResponse(name, new ArrayList<>(valueByDate.values()))));
    }

    private DashboardChartResponse toBooleanSeriesChart(List<String> labels,
                                                        List<Object[]> rows,
                                                        String trueName,
                                                        String falseName) {
        Map<String, Long> trueSeries = zeroFilled(labels);
        Map<String, Long> falseSeries = zeroFilled(labels);
        for (Object[] row : rows) {
            String label = row[0].toString();
            boolean success = (Boolean) row[1];
            long count = ((Number) row[2]).longValue();
            if (success) {
                trueSeries.put(label, count);
            } else {
                falseSeries.put(label, count);
            }
        }
        return new DashboardChartResponse(labels, List.of(
                new DashboardSeriesResponse(trueName, new ArrayList<>(trueSeries.values())),
                new DashboardSeriesResponse(falseName, new ArrayList<>(falseSeries.values()))
        ));
    }

    private DashboardChartResponse toEnumSeriesChart(List<String> labels, List<Object[]> rows, List<String> names) {
        Map<String, Map<String, Long>> seriesMap = new LinkedHashMap<>();
        for (String name : names) {
            seriesMap.put(name, zeroFilled(labels));
        }
        for (Object[] row : rows) {
            String label = row[0].toString();
            String status = row[1].toString();
            long count = ((Number) row[2]).longValue();
            if (seriesMap.containsKey(status)) {
                seriesMap.get(status).put(label, count);
            }
        }
        return new DashboardChartResponse(labels, seriesMap.entrySet().stream()
                .map(entry -> new DashboardSeriesResponse(entry.getKey(), new ArrayList<>(entry.getValue().values())))
                .toList());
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

    public record DashboardSummary(long projectCount, long changeRequestCount, long executionCount) {
    }
}
