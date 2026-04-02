document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector(".js-change-request-form");
    if (!form || !window.dmsHttp) {
        return;
    }

    const projectSelect = form.querySelector(".js-project-select");
    const environmentSelect = form.querySelector(".js-environment-select");
    const globalError = document.querySelector(".js-form-global-error");
    const successBox = document.querySelector(".js-form-success");
    const validateButton = form.querySelector(".js-validate-button");
    const saveDraftButton = form.querySelector(".js-save-draft-button");
    const submitButton = form.querySelector(".js-submit-button");

    const fieldMap = {
        projectId: form.querySelector('[name="projectId"]'),
        environmentId: form.querySelector('[name="environmentId"]'),
        title: form.querySelector('[name="title"]'),
        description: form.querySelector('[name="description"]'),
        changeType: form.querySelector('[name="changeType"]'),
        sqlContent: form.querySelector('[name="sqlContent"]'),
        rollbackPlan: form.querySelector('[name="rollbackPlan"]'),
        impactSummary: form.querySelector('[name="impactSummary"]'),
        ticketRef: form.querySelector('[name="ticketRef"]')
    };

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

    const clearErrors = () => {
        globalError.classList.add("is-hidden");
        globalError.textContent = "";
        successBox.classList.add("is-hidden");
        successBox.textContent = "";
        Object.entries(fieldMap).forEach(([field, input]) => {
            input?.classList.remove("input--error");
            const errorBox = form.querySelector(`.js-field-error[data-field="${field}"]`);
            if (errorBox) {
                errorBox.textContent = "";
            }
        });
    };

    const applyErrors = (error) => {
        clearErrors();
        if (error?.message) {
            globalError.textContent = error.message;
            globalError.classList.remove("is-hidden");
        }
        (error?.fieldErrors || []).forEach((fieldError) => {
            const input = fieldMap[fieldError.field];
            const errorBox = form.querySelector(`.js-field-error[data-field="${fieldError.field}"]`);
            if (input) {
                input.classList.add("input--error");
            }
            if (errorBox) {
                errorBox.textContent = fieldError.message;
            }
        });
    };

    const collectPayload = (submit) => ({
        projectId: Number(form.querySelector('[name="projectId"]').value) || null,
        environmentId: Number(form.querySelector('[name="environmentId"]').value) || null,
        title: form.querySelector('[name="title"]').value,
        description: form.querySelector('[name="description"]').value,
        changeType: form.querySelector('[name="changeType"]').value || null,
        sqlContent: form.querySelector('[name="sqlContent"]').value,
        rollbackPlan: form.querySelector('[name="rollbackPlan"]').value,
        impactSummary: form.querySelector('[name="impactSummary"]').value,
        ticketRef: form.querySelector('[name="ticketRef"]').value,
        submit
    });

    const setButtonLoading = (button, loading) => {
        if (!button) {
            return;
        }
        if (loading) {
            button.dataset.originalText = button.textContent;
            button.textContent = button.dataset.loadingText || "Processing...";
            button.disabled = true;
        } else {
            button.textContent = button.dataset.originalText || button.textContent;
            button.disabled = false;
        }
    };

    const handleValidate = async () => {
        clearErrors();
        setButtonLoading(validateButton, true);
        try {
            const { response, payload } = await window.dmsHttp.postJson(form.dataset.validateUrl, collectPayload(true));
            if (response.ok && payload?.success) {
                successBox.textContent = "Validation completed successfully. The request can be submitted.";
                successBox.classList.remove("is-hidden");
                return true;
            }
            applyErrors(payload?.error);
        } catch (error) {
            globalError.textContent = "An unexpected error occurred during validation.";
            globalError.classList.remove("is-hidden");
        } finally {
            setButtonLoading(validateButton, false);
        }
        return false;
    };

    const handleSave = async (submit) => {
        clearErrors();
        const targetButton = submit ? submitButton : saveDraftButton;
        setButtonLoading(targetButton, true);
        try {
            const { response, payload } = await window.dmsHttp.postJson(form.dataset.submitUrl, collectPayload(submit));
            if (response.ok && payload?.success) {
                const id = payload.data?.changeRequestId;
                window.location.href = id ? `/change-requests/${id}` : "/change-requests";
                return;
            }
            applyErrors(payload?.error);
        } catch (error) {
            globalError.textContent = "An unexpected error occurred while saving the request.";
            globalError.classList.remove("is-hidden");
        } finally {
            setButtonLoading(targetButton, false);
        }
    };

    projectSelect.addEventListener("change", syncEnvironmentOptions);
    Object.entries(fieldMap).forEach(([field, input]) => {
        input?.addEventListener("blur", () => {
            if (!input.value.trim()) {
                const errorBox = form.querySelector(`.js-field-error[data-field="${field}"]`);
                if (errorBox && ["title", "description", "sqlContent"].includes(field)) {
                    errorBox.textContent = "This field is required.";
                }
            }
        });
    });

    validateButton.addEventListener("click", handleValidate);
    saveDraftButton.addEventListener("click", () => handleSave(false));
    submitButton.addEventListener("click", async () => {
        const valid = await handleValidate();
        if (valid) {
            await handleSave(true);
        }
    });

    syncEnvironmentOptions();
});
