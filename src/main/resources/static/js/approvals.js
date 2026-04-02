document.addEventListener("DOMContentLoaded", () => {
    if (!window.dmsHttp || !window.dmsUi) {
        return;
    }

    const listPage = document.querySelector(".js-approval-page");
    const detailRoot = document.querySelector(".js-approval-detail-root");
    const rejectModal = document.querySelector(".js-reject-modal");
    const rejectForm = rejectModal?.querySelector(".js-reject-form");
    let rejectContext = null;

    const hideMessage = (selector) => {
        const element = document.querySelector(selector);
        if (!element) {
            return;
        }
        element.textContent = "";
        element.classList.add("is-hidden");
    };

    const showMessage = (selector, message) => {
        const element = document.querySelector(selector);
        if (!element) {
            return;
        }
        element.textContent = message;
        element.classList.remove("is-hidden");
    };

    const applyRowStatus = (row, status) => {
        if (!row) {
            return;
        }
        const statusCell = row.querySelector(".js-approval-status-cell");
        if (statusCell) {
            statusCell.innerHTML = window.dmsUi.renderStatusBadge(status === "REVIEWED" ? "PENDING" : status);
        }
        row.querySelectorAll(".js-approve-action, .js-reject-action").forEach((button) => {
            button.disabled = status !== "REVIEWED";
        });
    };

    const openRejectModal = (context) => {
        if (!rejectModal || !rejectForm) {
            return;
        }
        rejectContext = context;
        rejectModal.classList.remove("is-hidden");
        rejectForm.reset();
        window.dmsUi.clearFieldErrors(rejectForm);
        hideMessage(".js-reject-global-error");
        rejectForm.reason?.focus();
    };

    const closeRejectModal = () => {
        if (!rejectModal || !rejectForm) {
            return;
        }
        rejectModal.classList.add("is-hidden");
        rejectForm.reset();
        window.dmsUi.clearFieldErrors(rejectForm);
        hideMessage(".js-reject-global-error");
        rejectContext = null;
    };

    const submitApprove = async (approveUrl, button, onSuccess) => {
        window.dmsUi.setButtonLoading(button, true, "Approving...");
        try {
            const { response, payload } = await window.dmsHttp.postJson(approveUrl, {
                comment: "Approved from UI"
            });
            if (!response.ok || !payload?.success) {
                throw new Error(payload?.error?.message || "Approval failed.");
            }
            await onSuccess(payload.data);
        } finally {
            window.dmsUi.setButtonLoading(button, false);
        }
    };

    if (listPage) {
        listPage.querySelectorAll("tr[data-change-request-id]").forEach((row) => {
            const approveButton = row.querySelector(".js-approve-action");
            const rejectButton = row.querySelector(".js-reject-action");

            approveButton?.addEventListener("click", async () => {
                hideMessage(".js-approval-global-error");
                hideMessage(".js-approval-global-success");
                if (approveButton.disabled || !window.confirm("Approve this request?")) {
                    return;
                }
                try {
                    await submitApprove(row.dataset.approveUrl, approveButton, async (data) => {
                        applyRowStatus(row, data.currentStatus);
                        showMessage(".js-approval-global-success", `${data.requestNo} was approved successfully.`);
                    });
                } catch (error) {
                    showMessage(".js-approval-global-error", error.message || "Approval failed.");
                }
            });

            rejectButton?.addEventListener("click", () => {
                if (rejectButton.disabled) {
                    return;
                }
                openRejectModal({
                    rejectUrl: row.dataset.rejectUrl,
                    mode: "list",
                    row
                });
            });
        });
    }

    const populateDetail = (data) => {
        if (!detailRoot) {
            return;
        }

        detailRoot.querySelector(".js-approval-title").textContent = data.title;
        detailRoot.querySelector(".js-approval-subtitle").textContent = `${data.projectCode} / ${data.environmentCode} / ${data.requestNo}`;
        detailRoot.querySelector(".js-meta-request-no").textContent = data.requestNo;
        detailRoot.querySelector(".js-meta-project").textContent = `${data.projectCode} / ${data.projectName}`;
        detailRoot.querySelector(".js-meta-environment").textContent = `${data.environmentCode} / ${data.environmentName}`;
        detailRoot.querySelector(".js-meta-requester").textContent = `${data.requesterDisplayName} (${data.requesterUsername})`;
        detailRoot.querySelector(".js-meta-validation").textContent = data.validationResult || "-";
        detailRoot.querySelector(".js-approval-sql").textContent = data.sqlContent || "--";
        detailRoot.querySelector(".js-meta-status").innerHTML = window.dmsUi.renderStatusBadge(
            data.status === "REVIEWED" ? "PENDING" : data.status
        );

        const approveButton = detailRoot.querySelector(".js-approval-detail-approve");
        const rejectButton = detailRoot.querySelector(".js-approval-detail-reject");
        const infoSelector = ".js-approval-detail-info";

        approveButton.classList.toggle("is-hidden", !data.canApprove && !data.canReject && !data.actionBlockedReason);
        rejectButton.classList.toggle("is-hidden", !data.canApprove && !data.canReject && !data.actionBlockedReason);
        approveButton.disabled = !data.canApprove;
        rejectButton.disabled = !data.canReject;

        hideMessage(infoSelector);
        hideMessage(".js-approval-detail-error");
        if (data.actionBlockedReason) {
            showMessage(infoSelector, data.actionBlockedReason);
        }
    };

    const loadApprovalDetail = async () => {
        if (!detailRoot) {
            return;
        }
        try {
            const { response, payload } = await window.dmsHttp.getJson(detailRoot.dataset.reviewUrl);
            if (!response.ok || !payload?.success) {
                throw new Error(payload?.error?.message || "Failed to load approval detail.");
            }
            populateDetail(payload.data);
        } catch (error) {
            showMessage(".js-approval-detail-error", error.message || "Failed to load approval detail.");
        }
    };

    if (detailRoot) {
        detailRoot.querySelector(".js-approval-detail-approve")?.addEventListener("click", async (event) => {
            hideMessage(".js-approval-detail-error");
            hideMessage(".js-approval-detail-success");
            if (event.currentTarget.disabled || !window.confirm("Approve this request?")) {
                return;
            }
            try {
                await submitApprove(detailRoot.dataset.approveUrl, event.currentTarget, async (data) => {
                    showMessage(".js-approval-detail-success", `${data.requestNo} was approved successfully.`);
                    await loadApprovalDetail();
                });
            } catch (error) {
                showMessage(".js-approval-detail-error", error.message || "Approval failed.");
            }
        });

        detailRoot.querySelector(".js-approval-detail-reject")?.addEventListener("click", (event) => {
            if (event.currentTarget.disabled) {
                return;
            }
            openRejectModal({
                rejectUrl: detailRoot.dataset.rejectUrl,
                mode: "detail"
            });
        });

        loadApprovalDetail();
    }

    rejectModal?.querySelectorAll(".js-modal-cancel").forEach((button) => {
        button.addEventListener("click", closeRejectModal);
    });

    rejectModal?.addEventListener("click", (event) => {
        if (event.target === rejectModal) {
            closeRejectModal();
        }
    });

    rejectForm?.addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!rejectContext) {
            return;
        }

        window.dmsUi.clearFieldErrors(rejectForm);
        hideMessage(".js-reject-global-error");

        const submitButton = rejectForm.querySelector(".js-modal-submit");
        window.dmsUi.setButtonLoading(submitButton, true, submitButton.dataset.loadingText);

        try {
            const { response, payload } = await window.dmsHttp.postJson(rejectContext.rejectUrl, {
                comment: rejectForm.comment.value,
                reason: rejectForm.reason.value
            });
            if (!response.ok || !payload?.success) {
                if (payload?.error?.fieldErrors?.length) {
                    window.dmsUi.applyFieldErrors(rejectForm, payload.error.fieldErrors);
                }
                throw new Error(payload?.error?.message || "Reject failed.");
            }

            const mode = rejectContext.mode;
            const row = rejectContext.row;
            closeRejectModal();
            if (mode === "detail") {
                showMessage(".js-approval-detail-success", `${payload.data.requestNo} was rejected successfully.`);
                await loadApprovalDetail();
            } else {
                applyRowStatus(row, payload.data.currentStatus);
                showMessage(".js-approval-global-success", `${payload.data.requestNo} was rejected successfully.`);
            }
        } catch (error) {
            showMessage(".js-reject-global-error", error.message || "Reject failed.");
        } finally {
            window.dmsUi.setButtonLoading(submitButton, false);
        }
    });
});
