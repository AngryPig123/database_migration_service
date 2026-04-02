document.addEventListener("DOMContentLoaded", () => {
    const projectSelect = document.querySelector(".js-permission-project");
    const environmentSelect = document.querySelector(".js-permission-environment");

    if (!projectSelect || !environmentSelect) {
        return;
    }

    const syncOptions = () => {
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

    projectSelect.addEventListener("change", syncOptions);
    syncOptions();
});
