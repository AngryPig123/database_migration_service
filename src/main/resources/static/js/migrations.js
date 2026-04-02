document.addEventListener("DOMContentLoaded", () => {
    const page = document.querySelector(".js-migration-page");
    if (!page || !window.dmsHttp || !window.dmsUi) {
        return;
    }

    const showError = (message) => {
        const box = document.querySelector(".js-migration-global-error");
        box.textContent = message;
        box.classList.remove("is-hidden");
    };
    const showSuccess = (message) => {
        const box = document.querySelector(".js-migration-global-success");
        box.textContent = message;
        box.classList.remove("is-hidden");
    };
    const hideMessages = () => {
        document.querySelectorAll(".js-migration-global-error, .js-migration-global-success").forEach((element) => {
            element.textContent = "";
            element.classList.add("is-hidden");
        });
    };

    const renderStatus = (row, payload) => {
        const box = row.querySelector(".js-migration-status-box");
        if (!box) {
            return;
        }
        const status = payload?.latestExecutionStatus || payload?.generatedStatus || "PENDING";
        box.innerHTML = `${window.dmsUi.renderStatusBadge(status)} <span class="table-muted">${window.dmsUi.escapeHtml(payload?.latestErrorMessage || payload?.fileName || "")}</span>`;
    };

    const loadStatus = async (row) => {
        const box = row.querySelector(".js-migration-status-box");
        box.textContent = "상태 확인 중...";
        try {
            const { response, payload } = await window.dmsHttp.getJson(row.dataset.statusUrl);
            if (!response.ok || !payload?.success) {
                throw new Error(payload?.error?.message || "실행 상태를 불러오지 못했습니다.");
            }
            renderStatus(row, payload.data);
        } catch (error) {
            box.textContent = error.message || "상태 조회 실패";
            box.classList.add("inline-message--error");
        }
    };

    page.querySelectorAll("tr[data-change-request-id]").forEach((row) => {
        loadStatus(row);
        const button = row.querySelector(".js-execute-migration");
        button?.addEventListener("click", async () => {
            if (!window.confirm("이 migration을 실행하시겠습니까?")) {
                return;
            }
            hideMessages();
            window.dmsUi.setButtonLoading(button, true, "실행 중...");
            const statusBox = row.querySelector(".js-migration-status-box");
            statusBox.innerHTML = window.dmsUi.renderStatusBadge("RUNNING");
            try {
                const { response, payload } = await window.dmsHttp.postJson(row.dataset.executeUrl, {});
                if (!response.ok || !payload?.success) {
                    throw new Error(payload?.error?.message || "Migration 실행에 실패했습니다.");
                }
                renderStatus(row, payload.data);
                showSuccess(`${payload.data.requestNo} 요청 실행이 완료되었습니다.`);
            } catch (error) {
                statusBox.innerHTML = window.dmsUi.renderStatusBadge("FAILED") + ` <span class="table-muted">${window.dmsUi.escapeHtml(error.message || "실행 실패")}</span>`;
                showError(error.message || "Migration 실행에 실패했습니다.");
            } finally {
                window.dmsUi.setButtonLoading(button, false);
                loadStatus(row);
            }
        });
    });
});
