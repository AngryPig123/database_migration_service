document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector(".js-execution-filter");
    if (!form || !window.dmsHttp || !window.dmsUi || typeof Chart === "undefined") {
        return;
    }

    const errorBox = document.querySelector(".js-execution-error");
    const emptyBox = document.querySelector(".js-execution-empty");
    const tableBody = document.querySelector(".js-execution-table-body");
    const projectSelect = form.querySelector(".js-execution-project");
    const environmentSelect = form.querySelector(".js-execution-environment");
    const chartEmpty = document.querySelector(".js-chart-empty");
    const chartCanvas = document.getElementById("executionHistoryChart");
    let chart;

    const syncEnvironmentOptions = () => {
        const projectId = projectSelect.value;
        Array.from(environmentSelect.options).forEach((option) => {
            const optionProjectId = option.dataset.projectId;
            if (!optionProjectId) {
                option.hidden = false;
                return;
            }
            const visible = !projectId || optionProjectId === projectId;
            option.hidden = !visible;
            if (!visible && option.selected) {
                environmentSelect.value = "";
            }
        });
    };

    const renderRows = (items) => {
        if (!items.length) {
            tableBody.innerHTML = '<tr><td colspan="5" class="empty-cell">선택한 조건에 해당하는 실행 이력이 없습니다.</td></tr>';
            emptyBox.classList.remove("is-hidden");
            return;
        }
        emptyBox.classList.add("is-hidden");
        tableBody.innerHTML = items.map((item) => `
            <tr>
                <td>${window.dmsUi.renderStatusBadge(item.executionStatus)}</td>
                <td>
                    <div>${window.dmsUi.escapeHtml(item.requestNo || "-")}</div>
                    <div class="table-muted">${window.dmsUi.escapeHtml(item.flywayVersion || "-")} · ${window.dmsUi.escapeHtml(item.flywayDescription || "-")}</div>
                </td>
                <td>
                    <div>${window.dmsUi.escapeHtml(item.projectCode || "-")} / ${window.dmsUi.escapeHtml(item.environmentCode || "-")}</div>
                    <div class="table-muted">${window.dmsUi.escapeHtml(item.projectName || "-")} / ${window.dmsUi.escapeHtml(item.environmentName || "-")}</div>
                </td>
                <td>
                    <div>${window.dmsUi.escapeHtml(item.executedBy || "-")}</div>
                    <div class="table-muted">${window.dmsUi.escapeHtml(item.executedAt || "-")}</div>
                </td>
                <td>${window.dmsUi.escapeHtml(item.errorMessage || "-")}</td>
            </tr>
        `).join("");
    };

    const renderChart = (data) => {
        const labels = Array.isArray(data?.labels) ? data.labels : [];
        const datasets = Array.isArray(data?.datasets) ? data.datasets : [];
        const hasData = datasets.some((dataset) => Array.isArray(dataset.data) && dataset.data.some((value) => value > 0));
        chartEmpty.classList.toggle("is-hidden", hasData);

        if (chart) {
            chart.destroy();
        }
        chart = new Chart(chartCanvas, {
            type: "line",
            data: {
                labels,
                datasets: datasets.map((dataset, index) => ({
                    label: dataset.label,
                    data: dataset.data,
                    borderColor: ["#166534", "#b91c1c", "#7c2d12", "#1d4ed8"][index % 4],
                    backgroundColor: ["#166534", "#b91c1c", "#7c2d12", "#1d4ed8"][index % 4],
                    borderWidth: 2,
                    tension: 0.25,
                    fill: false
                }))
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { position: "bottom" }
                },
                scales: {
                    x: { title: { display: true, text: "Date" } },
                    y: { beginAtZero: true, title: { display: true, text: "Execution Count" } }
                }
            }
        });
    };

    const loadAll = async () => {
        errorBox.classList.add("is-hidden");
        errorBox.textContent = "";
        const submitButton = form.querySelector('button[type="submit"]');
        window.dmsUi.setButtonLoading(submitButton, true, submitButton.dataset.loadingText);
        try {
            const query = new URLSearchParams(new FormData(form));
            const [listResult, dashboardResult] = await Promise.all([
                window.dmsHttp.getJson(`${form.dataset.apiUrl}?${query.toString()}`),
                window.dmsHttp.getJson(`${form.dataset.dashboardUrl}?${query.toString()}`)
            ]);
            if (!listResult.response.ok || !listResult.payload?.success) {
                throw new Error(listResult.payload?.error?.message || "실행 이력을 불러오지 못했습니다.");
            }
            if (!dashboardResult.response.ok || !dashboardResult.payload?.success) {
                throw new Error(dashboardResult.payload?.error?.message || "실행 차트를 불러오지 못했습니다.");
            }
            renderRows(listResult.payload.data || []);
            renderChart(dashboardResult.payload.data || { labels: [], datasets: [] });
        } catch (error) {
            errorBox.textContent = error.message || "실행 정보를 불러오지 못했습니다.";
            errorBox.classList.remove("is-hidden");
            tableBody.innerHTML = '<tr><td colspan="5" class="empty-cell">데이터를 불러오지 못했습니다.</td></tr>';
            chartEmpty.classList.remove("is-hidden");
        } finally {
            window.dmsUi.setButtonLoading(submitButton, false);
        }
    };

    projectSelect.addEventListener("change", syncEnvironmentOptions);
    form.addEventListener("submit", (event) => {
        event.preventDefault();
        loadAll();
    });

    syncEnvironmentOptions();
    loadAll();
});
