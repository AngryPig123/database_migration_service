document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector(".js-dashboard-filter");
    if (!form || !window.dmsHttp || typeof Chart === "undefined") {
        return;
    }

    const errorBox = document.querySelector(".js-dashboard-error");
    const projectSelect = form.querySelector(".js-dashboard-project");
    const environmentSelect = form.querySelector(".js-dashboard-environment");
    const charts = {};

    const syncEnvironmentOptions = () => {
        const selectedProjectId = projectSelect.value;
        Array.from(environmentSelect.options).forEach((option) => {
            const projectId = option.dataset.projectId;
            if (!projectId) {
                option.hidden = false;
                return;
            }
            const visible = !selectedProjectId || projectId === selectedProjectId;
            option.hidden = !visible;
            if (!visible && option.selected) {
                environmentSelect.value = "";
            }
        });
    };

    const buildChart = (canvasId, chartData, title) => {
        const canvas = document.getElementById(canvasId);
        const emptyState = canvas.closest(".chart-panel").querySelector(".js-chart-empty");
        if (!chartData || !Array.isArray(chartData.labels) || !Array.isArray(chartData.series)) {
            emptyState.textContent = "The dashboard response format is invalid.";
            emptyState.classList.remove("is-hidden");
            return;
        }

        const hasData = chartData.series.some((series) => Array.isArray(series.data) && series.data.some((value) => value > 0));
        emptyState.classList.toggle("is-hidden", hasData);

        if (charts[canvasId]) {
            charts[canvasId].destroy();
        }

        charts[canvasId] = new Chart(canvas, {
            type: "line",
            data: {
                labels: chartData.labels,
                datasets: chartData.series.map((series, index) => ({
                    label: series.name,
                    data: series.data,
                    borderWidth: 2,
                    tension: 0.25,
                    fill: false,
                    borderColor: ["#1d4ed8", "#059669", "#b45309", "#b91c1c"][index % 4],
                    backgroundColor: ["#1d4ed8", "#059669", "#b45309", "#b91c1c"][index % 4]
                }))
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    title: { display: true, text: title },
                    legend: { display: true, position: "bottom" }
                },
                scales: {
                    x: { title: { display: true, text: "Date" } },
                    y: { beginAtZero: true, title: { display: true, text: "Count" } }
                }
            }
        });
    };

    const loadDashboard = async () => {
        errorBox.classList.add("is-hidden");
        errorBox.textContent = "";
        const submitButton = form.querySelector('button[type="submit"]');
        const originalText = submitButton.textContent;
        submitButton.disabled = true;
        submitButton.textContent = submitButton.dataset.loadingText || "Loading...";

        try {
            const query = new URLSearchParams(new FormData(form));
            const { response, payload } = await window.dmsHttp.request(`${form.dataset.dashboardUrl}?${query.toString()}`);
            if (!response.ok || !payload?.success) {
                throw new Error(payload?.error?.message || "Failed to load dashboard data.");
            }
            buildChart("projectTrendChart", payload.data.projectTrend, "Project Trend");
            buildChart("environmentTrendChart", payload.data.environmentTrend, "DB Environment Connectivity");
            buildChart("changeRequestTrendChart", payload.data.changeRequestTrend, "Change Request Trend");
            buildChart("executionTrendChart", payload.data.executionTrend, "Execution Trend");
        } catch (error) {
            errorBox.textContent = error.message || "Unable to load dashboard data.";
            errorBox.classList.remove("is-hidden");
        } finally {
            submitButton.disabled = false;
            submitButton.textContent = originalText;
        }
    };

    projectSelect.addEventListener("change", syncEnvironmentOptions);
    form.addEventListener("submit", (event) => {
        event.preventDefault();
        loadDashboard();
    });

    syncEnvironmentOptions();
    loadDashboard();
});
