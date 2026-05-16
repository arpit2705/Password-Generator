document.addEventListener("DOMContentLoaded", () => {
    setupVisibilityToggles();
    initSignIn();
    initSignUp();
});

function setupVisibilityToggles() {
    const toggles = document.querySelectorAll(".toggle-visibility");
    toggles.forEach((toggle) => {
        toggle.addEventListener("click", () => {
            const targetId = toggle.getAttribute("data-target");
            const input = document.getElementById(targetId);
            if (!input) {
                return;
            }
            const isHidden = input.type === "password";
            input.type = isHidden ? "text" : "password";
            toggle.setAttribute("aria-pressed", isHidden ? "true" : "false");
        });
    });
}

function initSignIn() {
    const button = document.getElementById("signinBtn");
    if (!button) {
        return;
    }

    const emailInput = document.getElementById("signinEmail");
    const passwordInput = document.getElementById("signinPassword");
    const emailError = document.getElementById("signinEmailError");
    const passwordError = document.getElementById("signinPasswordError");

    button.addEventListener("click", () => {
        clearError(emailInput, emailError);
        clearError(passwordInput, passwordError);

        let valid = true;
        if (!emailInput.value.trim() || !isValidEmail(emailInput.value.trim())) {
            setError(emailInput, emailError, "Enter a valid email address");
            valid = false;
        }
        if (!passwordInput.value.trim()) {
            setError(passwordInput, passwordError, "Password is required");
            valid = false;
        }
        if (!valid) {
            return;
        }

        runAuthFlow(button, "AUTHENTICATING...", "ACCESS GRANTED", "app.html");
    });
}

function initSignUp() {
    const button = document.getElementById("signupBtn");
    if (!button) {
        return;
    }

    const nameInput = document.getElementById("agentName");
    const emailInput = document.getElementById("signupEmail");
    const passwordInput = document.getElementById("signupPassword");
    const confirmInput = document.getElementById("signupConfirm");
    const termsInput = document.getElementById("termsToggle");

    const nameError = document.getElementById("agentNameError");
    const emailError = document.getElementById("signupEmailError");
    const passwordError = document.getElementById("signupPasswordError");
    const confirmError = document.getElementById("signupConfirmError");
    const termsError = document.getElementById("termsError");

    const segments = document.querySelectorAll(".strength-segment");
    const strengthLabel = document.getElementById("strengthLabel");
    const matchMessage = document.getElementById("passwordMatch");

    function refreshStrength() {
        const score = scorePassword(passwordInput.value);
        updateStrengthMeter(segments, strengthLabel, score);
    }

    function refreshMatchMessage() {
        if (!confirmInput.value && !passwordInput.value) {
            matchMessage.textContent = "";
            matchMessage.className = "match-message";
            return;
        }
        if (passwordInput.value && confirmInput.value && passwordInput.value === confirmInput.value) {
            matchMessage.textContent = "PASSWORDS MATCH";
            matchMessage.className = "match-message match-ok";
        } else {
            matchMessage.textContent = "MISMATCH";
            matchMessage.className = "match-message match-bad";
        }
    }

    passwordInput.addEventListener("input", () => {
        refreshStrength();
        refreshMatchMessage();
        clearError(passwordInput, passwordError);
    });

    confirmInput.addEventListener("input", () => {
        refreshMatchMessage();
        clearError(confirmInput, confirmError);
    });

    nameInput.addEventListener("input", () => clearError(nameInput, nameError));
    emailInput.addEventListener("input", () => clearError(emailInput, emailError));

    button.addEventListener("click", () => {
        clearError(nameInput, nameError);
        clearError(emailInput, emailError);
        clearError(passwordInput, passwordError);
        clearError(confirmInput, confirmError);
        clearError(termsInput, termsError);

        let valid = true;
        const score = scorePassword(passwordInput.value);

        if (!nameInput.value.trim()) {
            setError(nameInput, nameError, "Agent name is required");
            valid = false;
        }
        if (!emailInput.value.trim() || !isValidEmail(emailInput.value.trim())) {
            setError(emailInput, emailError, "Enter a valid email address");
            valid = false;
        }
        if (score < 2) {
            setError(passwordInput, passwordError, "Password strength must be MEDIUM or higher");
            valid = false;
        }
        if (!confirmInput.value.trim() || passwordInput.value !== confirmInput.value) {
            setError(confirmInput, confirmError, "Passwords must match");
            valid = false;
        }
        if (!termsInput.checked) {
            setError(termsInput, termsError, "Accept the security protocols");
            valid = false;
        }

        if (!valid) {
            return;
        }

        runAuthFlow(button, "INITIALIZING VAULT...", "VAULT CREATED", "app.html");
    });

    refreshStrength();
    refreshMatchMessage();
}

function runAuthFlow(button, loadingText, successText, redirectTo) {
    button.disabled = true;
    button.classList.add("loading");
    button.textContent = loadingText;

    setTimeout(() => {
        button.classList.remove("loading");
        button.classList.add("success");
        button.textContent = successText;

        setTimeout(() => {
            window.location.href = redirectTo;
        }, 1000);
    }, 1200);
}

function setError(input, errorElement, message) {
    if (input) {
        input.classList.add("field-error");
    }
    if (errorElement) {
        errorElement.textContent = message;
    }
}

function clearError(input, errorElement) {
    if (input) {
        input.classList.remove("field-error");
    }
    if (errorElement) {
        errorElement.textContent = "";
    }
}

function isValidEmail(value) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value);
}

function scorePassword(password) {
    let score = 0;
    if (password.length >= 8) score += 1;
    if (password.length >= 14) score += 1;
    if (/[A-Z]/.test(password) && /[a-z]/.test(password)) score += 1;
    if (/[0-9]/.test(password) && /[^A-Za-z0-9]/.test(password)) score += 1;
    return score;
}

function updateStrengthMeter(segments, label, score) {
    const colors = ["#00ff4122", "#e53935", "#fb8c00", "#43a047", "#00ff41"];
    const labels = ["WEAK", "WEAK", "MEDIUM", "STRONG", "UNBREAKABLE"];
    segments.forEach((segment, index) => {
        segment.style.background = index < score ? colors[score] : "#00ff4122";
    });
    if (label) {
        label.textContent = labels[score];
        label.style.color = colors[score];
    }
}
