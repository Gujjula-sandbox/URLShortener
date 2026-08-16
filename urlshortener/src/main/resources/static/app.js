const form = document.querySelector("#shorten-form");
const urlInput = document.querySelector("#url");
const expiresAtInput = document.querySelector("#expiresAt");
const submitButton = document.querySelector("#submit-button");
const resultPanel = document.querySelector("#result-panel");
const shortUrlLink = document.querySelector("#short-url");
const copyButton = document.querySelector("#copy-button");
const message = document.querySelector("#message");

let currentShortUrl = "";

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    clearMessage();
    resultPanel.hidden = true;

    const payload = {
        url: urlInput.value.trim()
    };

    if (expiresAtInput.value) {
        payload.expiresAt = new Date(expiresAtInput.value).toISOString();
    }

    setLoading(true);

    try {
        const response = await fetch("/api/v1/urls", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json"
            },
            body: JSON.stringify(payload)
        });

        const body = await response.json();

        if (!response.ok) {
            showError(body.message || "Could not create a short URL.");
            return;
        }

        currentShortUrl = body.shortUrl;
        shortUrlLink.href = body.shortUrl;
        shortUrlLink.textContent = body.shortUrl;
        resultPanel.hidden = false;
        showSuccess("Short URL created.");
    } catch (error) {
        showError("The API is not reachable. Make sure the Spring Boot app is running.");
    } finally {
        setLoading(false);
    }
});

copyButton.addEventListener("click", async () => {
    if (!currentShortUrl) {
        return;
    }

    try {
        await navigator.clipboard.writeText(currentShortUrl);
        showSuccess("Copied to clipboard.");
    } catch (error) {
        showError("Copy failed. Select the short URL and copy it manually.");
    }
});

function setLoading(isLoading) {
    submitButton.disabled = isLoading;
    submitButton.classList.toggle("is-loading", isLoading);
}

function showError(text) {
    message.textContent = text;
    message.className = "message is-error";
}

function showSuccess(text) {
    message.textContent = text;
    message.className = "message is-success";
}

function clearMessage() {
    message.textContent = "";
    message.className = "message";
}
