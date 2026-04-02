document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector(".js-permission-form");
    const projectSelect = document.querySelector(".js-permission-project");
    const environmentSelect = document.querySelector(".js-permission-environment");
    const permissionLevelSelect = document.querySelector(".js-permission-level");
    const submitButton = document.querySelector(".js-permission-submit");
    const duplicateMessage = document.querySelector(".js-permission-duplicate-message");

    if (!form || !projectSelect || !environmentSelect || !permissionLevelSelect || !submitButton || !window.dmsHttp || !window.dmsUi) {
        return;
    }

    const setDuplicateMessage = (message) => {
        duplicateMessage.textContent = message || "";
        duplicateMessage.classList.toggle("is-hidden", !message);
    };

    const clearUi = () => {
        setDuplicateMessage("");
        window.dmsUi.clearFieldErrors(form);
    };

    const hasSelectedUser = () => Boolean(form.userId?.value);

    const syncEnvironmentOptions = () => {
        const selectedProjectId = projectSelect.value;
        Array.from(environmentSelect.options).forEach((option) => {
            const optionProjectId = option.dataset.projectId;
            if (!optionProjectId) {
                option.hidden = false;
                return;
            }
            const visible = !selectedProjectId || optionProjectId === selectedProjectId;
            option.hidden = !visible;
            if (!visible && option.selected) {
                environmentSelect.value = "";
            }
        });
    };

    const buildDuplicateCheckUrl = () => {
        if (!form.dataset.duplicateCheckUrl || !projectSelect.value || !permissionLevelSelect.value) {
            return null;
        }
        const query = new URLSearchParams({
            projectId: projectSelect.value,
            permissionLevel: permissionLevelSelect.value
        });
        if (environmentSelect.value) {
            query.set("environmentId", environmentSelect.value);
        }
        return `${form.dataset.duplicateCheckUrl}?${query.toString()}`;
    };

    const applyDuplicateErrors = (message) => {
        const fieldErrors = [
            { field: "projectId", message },
            { field: "environmentId", message },
            { field: "permissionLevel", message }
        ];
        setDuplicateMessage(message);
        window.dmsUi.applyFieldErrors(form, fieldErrors);
    };

    const validateDuplicate = async () => {
        clearUi();
        submitButton.disabled = !hasSelectedUser();

        const duplicateCheckUrl = buildDuplicateCheckUrl();
        if (!duplicateCheckUrl) {
            return true;
        }

        try {
            const { response, payload } = await window.dmsHttp.getJson(duplicateCheckUrl);
            if (!response.ok || !payload?.success) {
                return true;
            }
            if (payload.data?.duplicate) {
                applyDuplicateErrors(payload.data.message || "This permission already exists.");
                submitButton.disabled = true;
                return false;
            }
            return true;
        } catch (error) {
            return true;
        }
    };

    [projectSelect, environmentSelect, permissionLevelSelect].forEach((element) => {
        element.addEventListener("change", async () => {
            syncEnvironmentOptions();
            await validateDuplicate();
        });
    });

    form.addEventListener("submit", async (event) => {
        if (form.dataset.validatedSubmit === "true") {
            return;
        }

        event.preventDefault();
        const isValid = await validateDuplicate();
        if (!isValid) {
            return;
        }

        form.dataset.validatedSubmit = "true";
        submitButton.disabled = false;
        form.submit();
    });

    syncEnvironmentOptions();
    submitButton.disabled = !hasSelectedUser();
});
