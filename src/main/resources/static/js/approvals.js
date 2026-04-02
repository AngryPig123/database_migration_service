document.addEventListener("DOMContentLoaded", () => {
    if (!window.dmsHttp || !window.dmsUi) {
        return;
    }

    const page = document.querySelector(".js-approval-page");
    const detailRoot = document.querySelector(".js-approval-detail-root");

    const showMessage = (selector, message) => {
        const box = document.querySelector(selector);
        if (!box) {
            return;
        }
        box.textContent = message;
        box.classList.remove("is-hidden");
    };

    const hideMessage = (selector) => {
        const box = document.querySelector(selector);
        if (!box) {
            return;
        }
        box.textContent = "";
        box.classList.add("is-hidden");
    };

    const openRejectModal = (context) => {
        const modal = document.querySelector(".js-reject-modal");
        if (!modal) {
            return;
        }
        modal.classList.remove("is-hidden");
        modal.dataset.rejectUrl = context.rejectUrl;
        modal.dataset.rowId = context.rowId || "";
        modal.dataset.detailMode = context.detailMode ? "true" : "false";
        modal.querySelector('[name="changeRequestId"]')?.setAttribute("value", context.changeRequestId || "");
        modal.querySelector('[name="comment"]')?.focus();
    };

    const closeRejectModal = () => {
        const modal = document.querySelector(".js-reject-modal");
        const form = modal?.querySelector(".js-reject-form");
        if (!modal || !form) {
            return;
        }
        modal.classList.add("is-hidden");
        modal.dataset.rejectUrl = "";
        modal.dataset.rowId = "";
        modal.dataset.detailMode = "false";
        form.reset();
        window.dmsUi.clearFieldErrors(form);
        const globalError = modal.querySelector(".js-reject-global-error");
        globalError?.classList.add("is-hidden");
        if (globalError) {
            globalError.textContent = "";
        }
    };

    const applyDecisionToRow = (row, action, currentStatus) => {
        if (!row) {
            return;
        }
        row.dataset.status = currentStatus;
        const statusCell = row.querySelector(".js-approval-status-cell");
        if (statusCell) {
            statusCell.innerHTML = window.dmsUi.renderStatusBadge(currentStatus, action === "APPROVED" ? "APPROVED" : "REJECTED");
        }
        row.querySelectorAll(".js-approve-action, .js-reject-action").forEach((button) => {
            button.disabled = true;
        });
    };

    const submitApproval = async (row, approveUrl, button) => {
        hideMessage(".js-approval-global-error");
        hideMessage(".js-approval-global-success");
        window.dmsUi.setButtonLoading(button, true, "승인 중...");
        try {
            const { response, payload } = await window.dmsHttp.postJson(approveUrl, { comment: "Approved from UI" });
            if (!response.ok || !payload?.success) {
                throw new Error(payload?.error?.message || "승인 처리에 실패했습니다.");
            }
            applyDecisionToRow(row, payload.data.action, payload.data.currentStatus);
            showMessage(".js-approval-global-success", `${payload.data.requestNo} 요청을 승인했습니다.`);
            if (detailRoot) {
                loadApprovalDetail();
            }
        } catch (error) {
            showMessage(".js-approval-global-error", error.message || "승인 처리 중 오류가 발생했습니다.");
        } finally {
            window.dmsUi.setButtonLoading(button, false);
        }
    };

    const bindRejectModal = () => {
        const modal = document.querySelector(".js-reject-modal");
        const form = modal?.querySelector(".js-reject-form");
        if (!modal || !form) {
            return;
        }
        modal.querySelectorAll(".js-modal-cancel").forEach((button) => {
            button.addEventListener("click", closeRejectModal);
        });
        modal.addEventListener("click", (event) => {
            if (event.target === modal) {
                closeRejectModal();
            }
        });
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            window.dmsUi.clearFieldErrors(form);
            const globalError = modal.querySelector(".js-reject-global-error");
            globalError.classList.add("is-hidden");
            globalError.textContent = "";

            const submitButton = form.querySelector(".js-modal-submit");
            window.dmsUi.setButtonLoading(submitButton, true, submitButton.dataset.loadingText);
            try {
                const body = {
                    comment: form.comment.value,
                    reason: form.reason.value
                };
                const { response, payload } = await window.dmsHttp.postJson(modal.dataset.rejectUrl, body);
                if (!response.ok || !payload?.success) {
                    if (payload?.error?.fieldErrors?.length) {
                        window.dmsUi.applyFieldErrors(form, payload.error.fieldErrors);
                    }
                    throw new Error(payload?.error?.message || "반려 처리에 실패했습니다.");
                }
                if (modal.dataset.detailMode === "true") {
                    showMessage(".js-approval-detail-success", `${payload.data.requestNo} 요청을 반려했습니다.`);
                    loadApprovalDetail();
                } else {
                    const row = document.querySelector(`[data-change-request-id="${modal.dataset.rowId}"]`);
                    applyDecisionToRow(row, payload.data.action, payload.data.currentStatus);
                    showMessage(".js-approval-global-success", `${payload.data.requestNo} 요청을 반려했습니다.`);
                }
                closeRejectModal();
            } catch (error) {
                if (!globalError.textContent) {
                    globalError.textContent = error.message || "반려 처리 중 오류가 발생했습니다.";
                }
                globalError.classList.remove("is-hidden");
            } finally {
                window.dmsUi.setButtonLoading(submitButton, false);
            }
        });
    };

    if (page) {
        page.querySelectorAll("tr[data-change-request-id]").forEach((row) => {
            const approveButton = row.querySelector(".js-approve-action");
            const rejectButton = row.querySelector(".js-reject-action");
            approveButton?.addEventListener("click", async () => {
                if (!window.confirm("이 요청을 승인하시겠습니까?")) {
                    return;
                }
                await submitApproval(row, row.dataset.approveUrl, approveButton);
            });
            rejectButton?.addEventListener("click", () => {
                openRejectModal({
                    rejectUrl: row.dataset.rejectUrl,
                    rowId: row.dataset.changeRequestId,
                    changeRequestId: row.dataset.changeRequestId,
                    detailMode: false
                });
            });
        });
    }

    const loadApprovalDetail = async () => {
        if (!detailRoot) {
            return;
        }
        hideMessage(".js-approval-detail-error");
        const { response, payload } = await window.dmsHttp.getJson(detailRoot.dataset.reviewUrl);
        if (!response.ok || !payload?.success) {
            showMessage(".js-approval-detail-error", payload?.error?.message || "승인 상세 정보를 불러오지 못했습니다.");
            return;
        }
        const data = payload.data;
        detailRoot.querySelector(".js-approval-title").textContent = data.title;
        detailRoot.querySelector(".js-approval-subtitle").textContent = `${data.projectCode} / ${data.environmentCode} / ${data.requestNo}`;
        detailRoot.querySelector(".js-meta-request-no").textContent = data.requestNo;
        detailRoot.querySelector(".js-meta-project").textContent = `${data.projectCode} · ${data.projectName}`;
        detailRoot.querySelector(".js-meta-environment").textContent = `${data.environmentCode} · ${data.environmentName}`;
        detailRoot.querySelector(".js-meta-requester").textContent = `${data.requesterDisplayName} (${data.requesterUsername})`;
        detailRoot.querySelector(".js-meta-validation").textContent = data.validationResult || "-";
        detailRoot.querySelector(".js-approval-sql").textContent = data.sqlContent || "--";
        const statusBox = detailRoot.querySelector(".js-meta-status");
        statusBox.innerHTML = window.dmsUi.renderStatusBadge(data.status === "REVIEWED" ? "PENDING" : data.status);
        const actionable = detailRoot.dataset.canApprove === "true" && data.status === "REVIEWED";
        detailRoot.querySelector(".js-approval-detail-approve").disabled = !actionable;
        detailRoot.querySelector(".js-approval-detail-reject").disabled = !actionable;
    };

    if (detailRoot) {
        detailRoot.querySelector(".js-approval-detail-approve")?.addEventListener("click", async (event) => {
            if (!window.confirm("이 요청을 승인하시겠습니까?")) {
                return;
            }
            hideMessage(".js-approval-detail-error");
            hideMessage(".js-approval-detail-success");
            const button = event.currentTarget;
            window.dmsUi.setButtonLoading(button, true, "승인 중...");
            try {
                const { response, payload } = await window.dmsHttp.postJson(detailRoot.dataset.approveUrl, { comment: "Approved from detail page" });
                if (!response.ok || !payload?.success) {
                    throw new Error(payload?.error?.message || "승인 처리에 실패했습니다.");
                }
                showMessage(".js-approval-detail-success", `${payload.data.requestNo} 요청을 승인했습니다.`);
                await loadApprovalDetail();
            } catch (error) {
                showMessage(".js-approval-detail-error", error.message || "승인 처리에 실패했습니다.");
            } finally {
                window.dmsUi.setButtonLoading(button, false);
            }
        });
        detailRoot.querySelector(".js-approval-detail-reject")?.addEventListener("click", () => {
            openRejectModal({
                rejectUrl: detailRoot.dataset.rejectUrl,
                changeRequestId: "",
                detailMode: true
            });
        });
        loadApprovalDetail();
    }

    bindRejectModal();
});
