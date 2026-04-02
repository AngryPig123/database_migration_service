document.addEventListener("DOMContentLoaded", () => {
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute("content");
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute("content");

    window.dmsHttp = {
        async request(url, options = {}) {
            const headers = new Headers(options.headers || {});
            if (csrfToken && csrfHeader && !headers.has(csrfHeader)) {
                headers.set(csrfHeader, csrfToken);
            }
            if (options.body && !headers.has("Content-Type")) {
                headers.set("Content-Type", "application/json");
            }
            const response = await fetch(url, { ...options, headers });
            const payload = await response.json().catch(() => null);
            return { response, payload };
        },
        async postJson(url, body) {
            return this.request(url, { method: "POST", body: JSON.stringify(body) });
        },
        async getJson(url) {
            return this.request(url);
        }
    };

    window.dmsUi = {
        escapeHtml(value) {
            return String(value ?? "")
                .replaceAll("&", "&amp;")
                .replaceAll("<", "&lt;")
                .replaceAll(">", "&gt;")
                .replaceAll('"', "&quot;")
                .replaceAll("'", "&#39;");
        },
        statusClass(status) {
            return `state-${String(status || "").toLowerCase().replaceAll(/[^a-z0-9]+/g, "-")}`;
        },
        renderStatusBadge(status, label) {
            const text = label || status || "-";
            return `<span class="badge ${this.statusClass(status)}">${this.escapeHtml(text)}</span>`;
        },
        setButtonLoading(button, isLoading, loadingText) {
            if (!button) {
                return;
            }
            if (isLoading) {
                button.dataset.originalText = button.innerHTML;
                button.disabled = true;
                if (loadingText) {
                    button.innerHTML = loadingText;
                }
                return;
            }
            button.disabled = false;
            if (button.dataset.originalText) {
                button.innerHTML = button.dataset.originalText;
            }
        },
        clearFieldErrors(form) {
            form?.querySelectorAll(".field-error").forEach((element) => {
                element.textContent = "";
            });
            form?.querySelectorAll(".input--error").forEach((element) => {
                element.classList.remove("input--error");
            });
        },
        applyFieldErrors(form, fieldErrors = []) {
            fieldErrors.forEach((fieldError) => {
                const field = form.querySelector(`[name="${fieldError.field}"]`);
                const errorBox = form.querySelector(`[data-field-error="${fieldError.field}"]`);
                if (field) {
                    field.classList.add("input--error");
                }
                if (errorBox) {
                    errorBox.textContent = fieldError.message || "Invalid value.";
                }
            });
        }
    };

    document.querySelectorAll("[data-confirm]").forEach((button) => {
        button.addEventListener("click", (event) => {
            const message = button.getAttribute("data-confirm");
            if (message && !window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

    document.querySelectorAll("form[data-prevent-double-submit]").forEach((form) => {
        form.addEventListener("submit", () => {
            const submitButton = form.querySelector('button[type="submit"]');
            if (!submitButton) {
                return;
            }
            const loadingText = submitButton.dataset.loadingText;
            submitButton.disabled = true;
            if (loadingText) {
                submitButton.dataset.originalText = submitButton.innerHTML;
                submitButton.innerHTML = loadingText;
            }
        });
    });

    document.querySelectorAll(".js-connection-test").forEach((button) => {
        button.addEventListener("click", async () => {
            const resultBox = button.parentElement?.querySelector(".js-connection-result") || button.closest("td")?.querySelector(".js-connection-result");
            const testUrl = button.dataset.testUrl;
            if (!resultBox || !testUrl) {
                return;
            }
            const originalText = button.textContent;
            button.disabled = true;
            button.textContent = button.dataset.loadingText || "Testing...";
            resultBox.textContent = "Testing connection...";
            resultBox.className = "test-result js-connection-result";

            try {
                const { response, payload } = await window.dmsHttp.request(testUrl, { method: "POST" });
                const result = payload?.data;
                if (response.ok && payload?.success && result?.success) {
                    resultBox.textContent = `Success (${result.elapsedMs}ms)`;
                    resultBox.classList.add("test-result--success");
                } else {
                    resultBox.textContent = payload?.error?.message || result?.message || "Connection test failed.";
                    resultBox.classList.add("test-result--failure");
                }
            } catch (error) {
                resultBox.textContent = "An unexpected error occurred while testing the connection.";
                resultBox.classList.add("test-result--failure");
            } finally {
                button.disabled = false;
                button.textContent = originalText;
            }
        });
    });
});
