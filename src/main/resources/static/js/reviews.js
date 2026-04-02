document.addEventListener("DOMContentLoaded", () => {
    if (!window.dmsHttp || !window.dmsUi) {
        return;
    }

    const reviewListPage = document.querySelector(".js-review-list-page");
    const detailRoot = document.querySelector(".js-review-detail-root");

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

    const wireListActions = () => {
        const modal = document.querySelector(".js-review-list-modal");
        const form = modal?.querySelector(".js-review-list-form");
        const listError = document.querySelector(".js-review-list-error");
        const listSuccess = document.querySelector(".js-review-list-success");
        let modalContext = null;

        const openModal = (config) => {
            if (!modal || !form) {
                return;
            }
            modalContext = config;
            form.reset();
            window.dmsUi.clearFieldErrors(form);
            hideBox(modal.querySelector(".js-review-list-modal-error"));
            modal.querySelector(".js-review-list-modal-title").textContent = config.title;
            modal.querySelector(".js-review-list-help").textContent = config.helpText;
            modal.querySelector(".js-review-list-submit").textContent = config.submitText;
            modal.querySelector(".js-review-list-submit").dataset.loadingText = config.loadingText;
            modal.classList.remove("is-hidden");
            form.comment.focus();
        };

        const closeModal = () => {
            if (!modal) {
                return;
            }
            modal.classList.add("is-hidden");
            modalContext = null;
        };

        const updateRowAfterAction = (row, response) => {
            const statusCell = row.querySelector(".badge");
            if (statusCell) {
                statusCell.outerHTML = window.dmsUi.renderStatusBadge(
                    response.currentStatus,
                    response.currentStatus
                );
            }
            window.location.reload();
        };

        document.querySelectorAll("tr[data-change-request-id]").forEach((row) => {
            const startButton = row.querySelector(".js-review-start-row");
            const requestChangesButton = row.querySelector(".js-review-request-changes-row");
            const completeButton = row.querySelector(".js-review-complete-row");

            startButton?.addEventListener("click", async () => {
                hideBox(listError);
                hideBox(listSuccess);
                if (!window.confirm("Start review for this request?")) {
                    return;
                }
                window.dmsUi.setButtonLoading(startButton, true, "Starting...");
                try {
                    const { response, payload } = await window.dmsHttp.postJson(row.dataset.startReviewUrl, {
                        comment: "Review started from queue"
                    });
                    if (!response.ok || !payload?.success) {
                        throw new Error(payload?.error?.message || "Failed to start review.");
                    }
                    showBox(listSuccess, `${payload.data.requestNo} moved to IN_PROGRESS.`);
                    updateRowAfterAction(row, payload.data);
                } catch (error) {
                    showBox(listError, error.message || "Failed to start review.");
                } finally {
                    window.dmsUi.setButtonLoading(startButton, false);
                }
            });

            requestChangesButton?.addEventListener("click", () => {
                openModal({
                    url: row.dataset.requestChangesUrl,
                    title: "Reject Review",
                    submitText: "Reject Review",
                    loadingText: "Saving...",
                    helpText: "Explain why this review is being rejected.",
                    successPrefix: "was rejected in review.",
                    row
                });
            });

            completeButton?.addEventListener("click", () => {
                openModal({
                    url: row.dataset.completeReviewUrl,
                    title: "Approve Review",
                    submitText: "Approve Review",
                    loadingText: "Completing...",
                    helpText: "Optional summary for the approval stage.",
                    successPrefix: "is now review-approved and ready for approval.",
                    row
                });
            });
        });

        modal?.querySelectorAll(".js-review-list-cancel").forEach((button) => {
            button.addEventListener("click", closeModal);
        });

        modal?.addEventListener("click", (event) => {
            if (event.target === modal) {
                closeModal();
            }
        });

        form?.addEventListener("submit", async (event) => {
            event.preventDefault();
            if (!modalContext) {
                return;
            }
            const globalError = modal.querySelector(".js-review-list-modal-error");
            hideBox(globalError);
            window.dmsUi.clearFieldErrors(form);

            const submitButton = modal.querySelector(".js-review-list-submit");
            window.dmsUi.setButtonLoading(submitButton, true, submitButton.dataset.loadingText);
            try {
                const { response, payload } = await window.dmsHttp.postJson(modalContext.url, {
                    comment: form.comment.value
                });
                if (!response.ok || !payload?.success) {
                    if (payload?.error?.fieldErrors?.length) {
                        window.dmsUi.applyFieldErrors(form, payload.error.fieldErrors);
                    }
                    throw new Error(payload?.error?.message || "Review action failed.");
                }
                closeModal();
                showBox(listSuccess, `${payload.data.requestNo} ${modalContext.successPrefix}`);
                updateRowAfterAction(modalContext.row, payload.data);
            } catch (error) {
                showBox(globalError, error.message || "Review action failed.");
            } finally {
                window.dmsUi.setButtonLoading(submitButton, false);
            }
        });
    };

    const wireDetailActions = () => {
        if (!detailRoot) {
            return;
        }

        const errorBox = document.querySelector(".js-review-error");
        const workflowInfoBox = document.querySelector(".js-review-workflow-info");
        const approvalInfoBox = document.querySelector(".js-review-action-info");
        const actionErrorBox = document.querySelector(".js-review-action-error");
        const actionSuccessBox = document.querySelector(".js-review-action-success");
        const startButton = detailRoot.querySelector(".js-review-start");
        const requestChangesButton = detailRoot.querySelector(".js-review-request-changes");
        const completeButton = detailRoot.querySelector(".js-review-complete");
        const approveButton = detailRoot.querySelector(".js-review-approve");
        const rejectButton = detailRoot.querySelector(".js-review-reject");
        const workflowModal = document.querySelector(".js-review-workflow-modal");
        const workflowForm = workflowModal?.querySelector(".js-review-workflow-form");
        const rejectModal = document.querySelector(".js-reject-modal");
        const rejectForm = rejectModal?.querySelector(".js-reject-form");
        let workflowContext = null;

        const setText = (selector, value) => {
            const element = detailRoot.querySelector(selector);
            if (element) {
                element.textContent = value || "-";
            }
        };

        const renderTimeline = (selector, items, renderItem, emptyMessage) => {
            const container = detailRoot.querySelector(selector);
            if (!container) {
                return;
            }
            if (!items?.length) {
                container.innerHTML = `<div class="timeline-item"><div class="timeline-item__body">${window.dmsUi.escapeHtml(emptyMessage)}</div></div>`;
                return;
            }
            container.innerHTML = items.map(renderItem).join("");
        };

        const updateActionButtons = (detail) => {
            const showReviewButtons = detail.canStartReview || detail.canRequestChanges || detail.canCompleteReview || detail.reviewActionBlockedReason;
            startButton.classList.toggle("is-hidden", !showReviewButtons);
            requestChangesButton.classList.toggle("is-hidden", !showReviewButtons);
            completeButton.classList.toggle("is-hidden", !showReviewButtons);
            startButton.disabled = !detail.canStartReview;
            requestChangesButton.disabled = !detail.canRequestChanges;
            completeButton.disabled = !detail.canCompleteReview;

            hideBox(workflowInfoBox);
            if (detail.reviewActionBlockedReason) {
                showBox(workflowInfoBox, detail.reviewActionBlockedReason);
            }

            const showApprovalButtons = detail.canApprove || detail.canReject || detail.actionBlockedReason;
            approveButton.classList.toggle("is-hidden", !showApprovalButtons);
            rejectButton.classList.toggle("is-hidden", !showApprovalButtons);
            approveButton.disabled = !detail.canApprove;
            rejectButton.disabled = !detail.canReject;

            hideBox(approvalInfoBox);
            if (detail.actionBlockedReason) {
                showBox(approvalInfoBox, detail.actionBlockedReason);
            }
        };

        const populateDetail = (detail) => {
            setText(".js-review-title", detail.title);
            setText(".js-review-subtitle", `${detail.projectCode} / ${detail.environmentCode} / ${detail.requestNo}`);
            setText(".js-meta-request-no", detail.requestNo);
            setText(".js-meta-project", `${detail.projectCode} / ${detail.projectName}`);
            setText(".js-meta-environment", `${detail.environmentCode} / ${detail.environmentName}`);
            setText(".js-meta-requester", `${detail.requesterDisplayName} (${detail.requesterUsername})`);
            setText(".js-meta-validation", detail.validationResult);
            setText(".js-review-description", detail.description);
            setText(".js-review-impact", detail.impactSummary);
            setText(".js-review-rollback", detail.rollbackPlan);
            setText(".js-review-ticket", detail.ticketRef);

            [
                [".js-meta-request-status", detail.requestStatus],
                [".js-meta-review-status", detail.reviewStatus],
                [".js-meta-approval-status", detail.approvalStatus],
                [".js-meta-migration-status", detail.migrationStatus],
                [".js-meta-execution-status", detail.executionStatus]
            ].forEach(([selector, value]) => {
                const node = detailRoot.querySelector(selector);
                if (node) {
                    node.innerHTML = window.dmsUi.renderStatusBadge(value);
                }
            });

            const sqlBox = detailRoot.querySelector(".js-review-sql");
            if (sqlBox) {
                sqlBox.textContent = detail.sqlContent || "--";
            }

            renderTimeline(".js-review-history", detail.reviews, (item) => `
                <article class="timeline-item">
                    <div class="timeline-item__head">
                        <div class="timeline-item__title">${window.dmsUi.escapeHtml(item.reviewType)} / ${window.dmsUi.escapeHtml(item.reviewerDisplayName)}</div>
                        <div class="timeline-item__time">${window.dmsUi.escapeHtml(item.createdAt || "-")}</div>
                    </div>
                    <div class="timeline-item__body">${window.dmsUi.escapeHtml(item.comment || "No comment")}</div>
                </article>
            `, "No review history is available.");

            renderTimeline(".js-approval-history", detail.approvals, (item) => `
                <article class="timeline-item">
                    <div class="timeline-item__head">
                        <div class="timeline-item__title">${window.dmsUi.escapeHtml(item.action)} / ${window.dmsUi.escapeHtml(item.actorDisplayName)}</div>
                        <div class="timeline-item__time">${window.dmsUi.escapeHtml(item.actedAt || "-")}</div>
                    </div>
                    <div class="timeline-item__body">${window.dmsUi.escapeHtml(item.reason || item.comment || "No reason")}</div>
                </article>
            `, "No approval history is available.");

            updateActionButtons(detail);
        };

        const loadDetail = async () => {
            hideBox(errorBox);
            try {
                const { response, payload } = await window.dmsHttp.getJson(detailRoot.dataset.detailUrl);
                if (!response.ok || !payload?.success) {
                    throw new Error(payload?.error?.message || "Failed to load review detail.");
                }
                populateDetail(payload.data);
            } catch (error) {
                showBox(errorBox, error.message || "Failed to load review detail.");
            }
        };

        const openWorkflowModal = (config) => {
            if (!workflowModal || !workflowForm) {
                return;
            }
            workflowContext = config;
            workflowForm.reset();
            window.dmsUi.clearFieldErrors(workflowForm);
            hideBox(workflowModal.querySelector(".js-review-workflow-global-error"));
            workflowModal.querySelector(".js-review-workflow-title").textContent = config.title;
            workflowModal.querySelector(".js-review-workflow-help").textContent = config.helpText;
            workflowModal.querySelector(".js-workflow-submit").textContent = config.submitText;
            workflowModal.querySelector(".js-workflow-submit").dataset.loadingText = config.loadingText;
            workflowModal.classList.remove("is-hidden");
            workflowForm.comment.focus();
        };

        const closeWorkflowModal = () => {
            if (!workflowModal) {
                return;
            }
            workflowModal.classList.add("is-hidden");
            workflowContext = null;
        };

        const executeWorkflowAction = async (button, url, body, successMessage, loadingText) => {
            hideBox(actionErrorBox);
            hideBox(actionSuccessBox);
            window.dmsUi.setButtonLoading(button, true, loadingText);
            try {
                const { response, payload } = await window.dmsHttp.postJson(url, body);
                if (!response.ok || !payload?.success) {
                    throw new Error(payload?.error?.message || "Review action failed.");
                }
                showBox(actionSuccessBox, successMessage(payload.data));
                await loadDetail();
            } catch (error) {
                showBox(actionErrorBox, error.message || "Review action failed.");
            } finally {
                window.dmsUi.setButtonLoading(button, false);
            }
        };

        startButton?.addEventListener("click", async () => {
            if (startButton.disabled || !window.confirm("Start review for this request?")) {
                return;
            }
            await executeWorkflowAction(
                startButton,
                detailRoot.dataset.startReviewUrl,
                { comment: "Review started from Review Detail" },
                (data) => `${data.requestNo} moved to IN_PROGRESS.`,
                "Starting..."
            );
        });

        requestChangesButton?.addEventListener("click", () => {
            if (requestChangesButton.disabled) {
                return;
            }
            openWorkflowModal({
                url: detailRoot.dataset.requestChangesUrl,
                title: "Reject Review",
                submitText: "Reject Review",
                loadingText: "Saving...",
                helpText: "Describe why this review is being rejected."
            });
        });

        completeButton?.addEventListener("click", () => {
            if (completeButton.disabled) {
                return;
            }
            openWorkflowModal({
                url: detailRoot.dataset.completeReviewUrl,
                title: "Approve Review",
                submitText: "Approve Review",
                loadingText: "Completing...",
                helpText: "Optional summary for the approver."
            });
        });

        workflowModal?.querySelectorAll(".js-workflow-cancel").forEach((button) => {
            button.addEventListener("click", closeWorkflowModal);
        });

        workflowModal?.addEventListener("click", (event) => {
            if (event.target === workflowModal) {
                closeWorkflowModal();
            }
        });

        workflowForm?.addEventListener("submit", async (event) => {
            event.preventDefault();
            if (!workflowContext) {
                return;
            }
            const globalError = workflowModal.querySelector(".js-review-workflow-global-error");
            hideBox(globalError);
            window.dmsUi.clearFieldErrors(workflowForm);
            const submitButton = workflowModal.querySelector(".js-workflow-submit");
            window.dmsUi.setButtonLoading(submitButton, true, submitButton.dataset.loadingText);
            try {
                const { response, payload } = await window.dmsHttp.postJson(workflowContext.url, {
                    comment: workflowForm.comment.value
                });
                if (!response.ok || !payload?.success) {
                    if (payload?.error?.fieldErrors?.length) {
                        window.dmsUi.applyFieldErrors(workflowForm, payload.error.fieldErrors);
                    }
                    throw new Error(payload?.error?.message || "Review action failed.");
                }
                closeWorkflowModal();
                showBox(actionSuccessBox, `${payload.data.requestNo} moved to ${payload.data.currentStatus}.`);
                await loadDetail();
            } catch (error) {
                showBox(globalError, error.message || "Review action failed.");
            } finally {
                window.dmsUi.setButtonLoading(submitButton, false);
            }
        });

        const openRejectModal = () => {
            if (!rejectModal || !rejectForm) {
                return;
            }
            rejectModal.classList.remove("is-hidden");
            rejectForm.reset();
            window.dmsUi.clearFieldErrors(rejectForm);
            hideBox(rejectModal.querySelector(".js-reject-global-error"));
        };

        const closeRejectModal = () => {
            if (!rejectModal) {
                return;
            }
            rejectModal.classList.add("is-hidden");
        };

        approveButton?.addEventListener("click", async () => {
            if (approveButton.disabled || !window.confirm("Approve this request?")) {
                return;
            }
            hideBox(actionErrorBox);
            hideBox(actionSuccessBox);
            window.dmsUi.setButtonLoading(approveButton, true, "Approving...");
            try {
                const { response, payload } = await window.dmsHttp.postJson(detailRoot.dataset.approveUrl, {
                    comment: "Approved from Review Detail"
                });
                if (!response.ok || !payload?.success) {
                    throw new Error(payload?.error?.message || "Approval failed.");
                }
                showBox(actionSuccessBox, `${payload.data.requestNo} was approved successfully.`);
                await loadDetail();
            } catch (error) {
                showBox(actionErrorBox, error.message || "Approval failed.");
            } finally {
                window.dmsUi.setButtonLoading(approveButton, false);
            }
        });

        rejectButton?.addEventListener("click", () => {
            if (rejectButton.disabled) {
                return;
            }
            openRejectModal();
        });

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
            hideBox(actionErrorBox);
            hideBox(actionSuccessBox);
            window.dmsUi.clearFieldErrors(rejectForm);
            const globalError = rejectModal.querySelector(".js-reject-global-error");
            hideBox(globalError);
            const submitButton = rejectForm.querySelector(".js-modal-submit");
            window.dmsUi.setButtonLoading(submitButton, true, submitButton.dataset.loadingText);
            try {
                const { response, payload } = await window.dmsHttp.postJson(detailRoot.dataset.rejectUrl, {
                    comment: rejectForm.comment.value,
                    reason: rejectForm.reason.value
                });
                if (!response.ok || !payload?.success) {
                    if (payload?.error?.fieldErrors?.length) {
                        window.dmsUi.applyFieldErrors(rejectForm, payload.error.fieldErrors);
                    }
                    throw new Error(payload?.error?.message || "Reject failed.");
                }
                closeRejectModal();
                showBox(actionSuccessBox, `${payload.data.requestNo} was rejected successfully.`);
                await loadDetail();
            } catch (error) {
                showBox(globalError, error.message || "Reject failed.");
            } finally {
                window.dmsUi.setButtonLoading(submitButton, false);
            }
        });

        loadDetail();
    };

    if (document.querySelector(".js-review-list-error")) {
        wireListActions();
    }
    wireDetailActions();
});
