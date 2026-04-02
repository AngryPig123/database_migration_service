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
