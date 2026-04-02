document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector(".js-environment-form");
    const testButton = document.querySelector(".js-form-connection-test");
    const resultBox = document.querySelector(".js-form-connection-result");

    if (!form || !testButton || !resultBox || !window.dmsHttp) {
        return;
    }

    testButton.addEventListener("click", async () => {
        const payload = {
            dbType: form.querySelector('[name="dbType"]').value,
            host: form.querySelector('[name="host"]').value,
            port: Number(form.querySelector('[name="port"]').value),
            dbName: form.querySelector('[name="dbName"]').value,
            username: form.querySelector('[name="username"]').value,
            password: form.querySelector('[name="password"]').value
        };

        const originalText = testButton.textContent;
        testButton.disabled = true;
        testButton.textContent = testButton.dataset.loadingText || "Testing...";
        resultBox.textContent = "Testing connection...";
        resultBox.className = "test-result js-form-connection-result";

        try {
            const { response, payload: apiPayload } = await window.dmsHttp.postJson(form.dataset.testUrl, payload);
            const result = apiPayload?.data;
            if (response.ok && apiPayload?.success && result?.success) {
                resultBox.textContent = `Connection successful (${result.elapsedMs}ms)`;
                resultBox.classList.add("test-result--success");
            } else {
                resultBox.textContent = apiPayload?.error?.message || result?.message || "Connection test failed.";
                resultBox.classList.add("test-result--failure");
            }
        } catch (error) {
            resultBox.textContent = "An unexpected error occurred while testing the connection.";
            resultBox.classList.add("test-result--failure");
        } finally {
            testButton.disabled = false;
            testButton.textContent = originalText;
        }
    });
});
