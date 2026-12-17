// ============================================================================
// Authentication Handlers (Login, Registration, Public Navbar)
// ============================================================================

function updatePublicNavbar() {
    const container = document.getElementById("publicNavActions");
    if (!container) return;
    const auth = getAuth();
    if (auth && auth.token) {
        const dashUrl = auth.role === "ADMIN" ? "admin-dashboard.html" : "student-dashboard.html";
        container.innerHTML = `
            <a href="${dashUrl}" class="btn btn-primary">Go to Dashboard</a>
            <button type="button" class="btn btn-outline" onclick="logout()">Log Out</button>
        `;
    }
}

function fillDemo(email) {
    const emailInput = document.getElementById("loginEmail");
    const passInput = document.getElementById("loginPassword");
    if (emailInput && passInput) {
        emailInput.value = email;
        passInput.value = "Password@123";
    }
}

document.addEventListener("DOMContentLoaded", () => {
    const registerForm = document.getElementById("registerForm");
    if (registerForm) {
        registerForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            hideAlert("registerAlert");

            const cgpa = parseFloat(document.getElementById("cgpa").value);
            const backlogs = parseInt(document.getElementById("backlogs").value, 10);
            const graduationYear = parseInt(document.getElementById("graduationYear").value, 10);
            const password = document.getElementById("password").value;

            if (isNaN(cgpa) || cgpa < 0 || cgpa > 10) {
                showAlert("registerAlert", "CGPA must be between 0.0 and 10.0.", "error");
                return;
            }
            if (isNaN(backlogs) || backlogs < 0) {
                showAlert("registerAlert", "Backlogs cannot be negative.", "error");
                return;
            }
            if (password.length < 6) {
                showAlert("registerAlert", "Password must be at least 6 characters.", "error");
                return;
            }

            const payload = {
                name: document.getElementById("name").value.trim(),
                rollNumber: document.getElementById("rollNumber").value.trim(),
                email: document.getElementById("email").value.trim(),
                phone: document.getElementById("phone").value.trim(),
                branch: document.getElementById("branch").value,
                graduationYear,
                cgpa,
                backlogs,
                skills: document.getElementById("skills").value.trim(),
                password
            };

            const btn = document.getElementById("registerBtn");
            btn.disabled = true;
            btn.textContent = "Creating account...";

            try {
                const authData = await apiRequest("/auth/register", "POST", payload, false);
                saveAuth(authData);
                showToast("Registration successful! Redirecting...", "success");
                setTimeout(() => {
                    window.location.href = "student-dashboard.html";
                }, 600);
            } catch (err) {
                showAlert("registerAlert", err.message, "error");
                btn.disabled = false;
                btn.textContent = "Create Student Account";
            }
        });
    }

    const loginForm = document.getElementById("loginForm");
    if (loginForm) {
        loginForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            hideAlert("loginAlert");

            const payload = {
                email: document.getElementById("loginEmail").value.trim(),
                password: document.getElementById("loginPassword").value
            };

            const btn = document.getElementById("loginBtn");
            btn.disabled = true;
            btn.textContent = "Signing in...";

            try {
                const authData = await apiRequest("/auth/login", "POST", payload, false);
                saveAuth(authData);
                showToast("Welcome back, " + (authData.name || authData.email), "success");
                setTimeout(() => {
                    window.location.href = authData.role === "ADMIN" ? "admin-dashboard.html" : "student-dashboard.html";
                }, 400);
            } catch (err) {
                showAlert("loginAlert", err.message, "error");
                btn.disabled = false;
                btn.textContent = "Log In";
            }
        });
    }
});
