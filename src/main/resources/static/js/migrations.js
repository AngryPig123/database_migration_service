document.addEventListener("DOMContentLoaded", () => {
    const page = document.querySelector(".js-migration-page");
    if (!page || !window.dmsHttp || !window.dmsUi) {
        return;
    }

    const globalError = document.querySelector(".js-migration-global-error");
    const globalSuccess = document.querySelector(".js-migration-global-success");

    const hideBox = (element) => {
        if (!element) {
            return;
        }
        element.textContent = "";
        element.classList.add("is-hidden");
    };

    const showBox = (element, message) => {
        if (!element) {
            return;
        }
        element.textContent = message;
        element.classList.remove("is-hidden");
    };

    const resetMessages = () => {
        hideBox(globalError);
        hideBox(globalSuccess);
    };

    const renderStatus = (row, detail) => {
        const migrationCell = row.querySelector(".js-request-status-cell");
        const executionBox = row.querySelector(".js-migration-status-box");
        const executeButton = row.querySelector(".js-execute-migration");
        const rejectButton = row.querySelector(".js-reject-migration");

        if (migrationCell) {
            migrationCell.innerHTML = window.dmsUi.renderStatusBadge(detail.migrationStatus);
        }
        if (executionBox) {
            executionBox.innerHTML = `${window.dmsUi.renderStatusBadge(detail.latestExecutionStatus || detail.executionStatus || "NOT_STARTED")} <span class="table-muted">${window.dmsUi.escapeHtml(detail.latestErrorMessage || detail.blockedReason || "")}</span>`;
        }
        if (executeButton) {
            executeButton.disabled = !detail.canExecute;
            executeButton.classList.toggle("is-hidden", false);
        }
        if (rejectButton) {
            rejectButton.disabled = !detail.canReject;
            rejectButton.classList.toggle("is-hidden", false);
        }
    };

    const loadStatus = async (row) => {
        const executionBox = row.querySelector(".js-migration-status-box");
        executionBox.textContent = "Loading status...";
        try {
            const { response, payload } = await window.dmsHttp.getJson(row.dataset.statusUrl);
            if (!response.ok || !payload?.success) {
                throw new Error(payload?.error?.message || "Failed to load migration status.");
            }
            renderStatus(row, payload.data);
        } catch (error) {
            executionBox.textContent = error.message || "Failed to load status.";
            executionBox.classList.add("inline-message--error");
        }
    };

    const rejectExecution = async (row, button) => {
        if (button.disabled || !window.confirm("Reject this failed execution?")) {
            return;
        }
        resetMessages();
        window.dmsUi.setButtonLoading(button, true, "Rejecting...");
        try {
            const { response, payload } = await window.dmsHttp.postJson(row.dataset.rejectUrl, {
                comment: "Rejected from Migrations UI",
                reason: "Execution was explicitly rejected after failure."
            });
            if (!response.ok || !payload?.success) {
                throw new Error(payload?.error?.message || "Failed to reject execution.");
            }
            renderStatus(row, payload.data);
            showBox(globalSuccess, `${payload.data.requestNo} execution was rejected.`);
        } catch (error) {
            showBox(globalError, error.message || "Failed to reject execution.");
        } finally {
            window.dmsUi.setButtonLoading(button, false);
            loadStatus(row);
        }
    };

    page.querySelectorAll("tr[data-change-request-id]").forEach((row) => {
        loadStatus(row);

        const executeButton = row.querySelector(".js-execute-migration");
        executeButton?.addEventListener("click", async () => {
            if (executeButton.disabled || !window.confirm("Execute this migration?")) {
                return;
            }
            resetMessages();
            window.dmsUi.setButtonLoading(executeButton, true, "Executing...");
            try {
                const { response, payload } = await window.dmsHttp.postJson(row.dataset.executeUrl, {});
                if (!response.ok || !payload?.success) {
                    throw new Error(payload?.error?.message || "Migration execution failed.");
                }
                showBox(globalSuccess, `${payload.data.requestNo} migration executed successfully.`);
            } catch (error) {
                showBox(globalError, error.message || "Migration execution failed.");
            } finally {
                window.dmsUi.setButtonLoading(executeButton, false);
                loadStatus(row);
            }
        });

        const rejectButton = row.querySelector(".js-reject-migration");
        rejectButton?.addEventListener("click", () => rejectExecution(row, rejectButton));
    });
});
