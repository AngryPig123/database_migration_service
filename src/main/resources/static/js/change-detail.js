document.addEventListener("DOMContentLoaded", () => {
    const approveButton = document.querySelector(".js-change-approve");
    const rejectButton = document.querySelector(".js-change-reject");
    const infoBox = document.querySelector(".js-change-action-info");
    const errorBox = document.querySelector(".js-change-action-error");
    const successBox = document.querySelector(".js-change-action-success");
    const rejectModal = document.querySelector(".js-change-reject-modal");
    const rejectForm = rejectModal?.querySelector(".js-change-reject-form");

    if (!approveButton || !rejectButton || !window.dmsHttp || !window.dmsUi) {
        return;
    }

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

    const applyActionState = (detail) => {
        const showActions = detail.canApprove || detail.canReject || detail.actionBlockedReason;
        approveButton.classList.toggle("is-hidden", !showActions);
        rejectButton.classList.toggle("is-hidden", !showActions);
        approveButton.disabled = !detail.canApprove;
        rejectButton.disabled = !detail.canReject;

        hideBox(infoBox);
        if (detail.actionBlockedReason) {
            showBox(infoBox, detail.actionBlockedReason);
        }
        if (detail.alreadyProcessed) {
            showBox(infoBox, detail.actionBlockedReason || "This request has already been processed.");
        }
    };

    const loadActionState = async () => {
        hideBox(errorBox);
        try {
            const { response, payload } = await window.dmsHttp.getJson(approveButton.dataset.reviewUrl);
            if (!response.ok || !payload?.success) {
                throw new Error(payload?.error?.message || "Failed to load approval state.");
            }
            applyActionState(payload.data);
        } catch (error) {
            showBox(errorBox, error.message || "Failed to load approval state.");
        }
    };

    const closeRejectModal = () => {
        if (!rejectModal) {
            return;
        }
        rejectModal.classList.add("is-hidden");
    };

    const openRejectModal = () => {
        if (!rejectModal || !rejectForm) {
            return;
        }
        rejectModal.classList.remove("is-hidden");
        rejectForm.reset();
        window.dmsUi.clearFieldErrors(rejectForm);
        hideBox(rejectModal.querySelector(".js-change-reject-global-error"));
    };

    approveButton.addEventListener("click", async () => {
        hideBox(errorBox);
        hideBox(successBox);
        if (approveButton.disabled || !window.confirm("Approve this request?")) {
            return;
        }

        window.dmsUi.setButtonLoading(approveButton, true, "Approving...");
        try {
            const { response, payload } = await window.dmsHttp.postJson(approveButton.dataset.approveUrl, {
                comment: "Approved from Change Request Detail"
            });
            if (!response.ok || !payload?.success) {
                throw new Error(payload?.error?.message || "Approval failed.");
            }
            showBox(successBox, `${payload.data.requestNo} was approved successfully.`);
            await loadActionState();
            window.location.reload();
        } catch (error) {
            showBox(errorBox, error.message || "Approval failed.");
        } finally {
            window.dmsUi.setButtonLoading(approveButton, false);
        }
    });

    rejectButton.addEventListener("click", () => {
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
        hideBox(errorBox);
        hideBox(successBox);
        window.dmsUi.clearFieldErrors(rejectForm);

        const globalError = rejectModal.querySelector(".js-change-reject-global-error");
        hideBox(globalError);

        const submitButton = rejectForm.querySelector(".js-modal-submit");
        window.dmsUi.setButtonLoading(submitButton, true, submitButton.dataset.loadingText);
        try {
            const { response, payload } = await window.dmsHttp.postJson(rejectButton.dataset.rejectUrl, {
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
            showBox(successBox, `${payload.data.requestNo} was rejected successfully.`);
            await loadActionState();
            window.location.reload();
        } catch (error) {
            showBox(globalError, error.message || "Reject failed.");
        } finally {
            window.dmsUi.setButtonLoading(submitButton, false);
        }
    });

    loadActionState();
});
