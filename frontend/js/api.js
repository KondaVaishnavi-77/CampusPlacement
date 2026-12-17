// ============================================================================
// Core API, Auth Storage, UI Helpers & Shared Sidebar Navigation
// ============================================================================

const API_BASE = (window.location.protocol === "file:" || (window.location.port && window.location.port !== "8080"))
    ? "http://localhost:8080/api"
    : "/api";

const AUTH_STORAGE_KEY = "cpedt_auth";

function getAuth() {
    try {
        const raw = localStorage.getItem(AUTH_STORAGE_KEY);
        return raw ? JSON.parse(raw) : null;
    } catch (e) {
        return null;
    }
}

function saveAuth(authData) {
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(authData));
}

function clearAuth() {
    localStorage.removeItem(AUTH_STORAGE_KEY);
}

async function logout() {
    try {
        await apiRequest("/auth/logout", "POST", null, false);
    } catch (e) {
        // Ignore network errors on logout
    }
    clearAuth();
    window.location.href = "login.html";
}

function requireAuth(expectedRole = null) {
    const auth = getAuth();
    if (!auth || !auth.token) {
        window.location.href = "login.html";
        return null;
    }
    if (expectedRole && auth.role !== expectedRole) {
        window.location.href = auth.role === "ADMIN" ? "admin-dashboard.html" : "student-dashboard.html";
        return null;
    }
    return auth;
}

async function apiRequest(endpoint, method = "GET", body = null, requiresAuth = true, isMultipart = false) {
    const headers = {};
    const auth = getAuth();

    if (auth && auth.token) {
        headers["Authorization"] = `Bearer ${auth.token}`;
    } else if (requiresAuth) {
        window.location.href = "login.html";
        throw new Error("Authentication required");
    }

    const options = { method, headers };

    if (body !== null && body !== undefined) {
        if (isMultipart) {
            options.body = body;
        } else {
            headers["Content-Type"] = "application/json";
            options.body = JSON.stringify(body);
        }
    }

    const response = await fetch(`${API_BASE}${endpoint}`, options);

    if (response.status === 401 && requiresAuth) {
        clearAuth();
        window.location.href = "login.html";
        throw new Error("Session expired. Please log in again.");
    }

    const contentType = response.headers.get("content-type") || "";
    const data = contentType.includes("application/json")
        ? await response.json()
        : await response.text();

    if (!response.ok) {
        const message = (data && data.message) ? data.message : `Request failed (${response.status})`;
        throw new Error(message);
    }

    return data;
}

async function downloadStudentResume(studentId, defaultName = "resume.pdf") {
    const auth = getAuth();
    if (!auth || !auth.token) {
        showToast("Please log in to download resumes.", "error");
        return;
    }
    try {
        const res = await fetch(`${API_BASE}/students/${studentId}/resume`, {
            headers: { "Authorization": `Bearer ${auth.token}` }
        });
        if (!res.ok) {
            const err = await res.json().catch(() => ({}));
            throw new Error(err.message || "Failed to download resume");
        }
        const blob = await res.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        a.download = defaultName;
        document.body.appendChild(a);
        a.click();
        a.remove();
        window.URL.revokeObjectURL(url);
    } catch (err) {
        showToast(err.message, "error");
    }
}

function renderAppShell(activeFile) {
    const auth = getAuth();
    const sidebar = document.getElementById("sidebar");
    const topbarUser = document.getElementById("topbarUser");
    const menuToggle = document.getElementById("menuToggle");
    const overlay = document.getElementById("sidebarOverlay");

    if (sidebar) {
        let links = [];
        let roleLabel = "Guest Visitor";

        if (auth && auth.role === "ADMIN") {
            roleLabel = "Placement Officer";
            links = [
                { href: "admin-dashboard.html", label: "Admin Dashboard" },
                { href: "manage-companies.html", label: "Manage Companies" },
                { href: "manage-drives.html", label: "Manage Drives" },
                { href: "manage-students.html", label: "Students & Applications" },
                { href: "eligibility.html", label: "Eligibility Inspector" },
                { href: "notifications.html", label: "Announcements" },
                { href: "index.html", label: "Public Home" }
            ];
        } else if (auth && auth.role === "STUDENT") {
            roleLabel = "Student Portal";
            links = [
                { href: "student-dashboard.html", label: "Dashboard" },
                { href: "student-profile.html", label: "My Profile & Resume" },
                { href: "companies.html", label: "Companies" },
                { href: "placement-drives.html", label: "Placement Drives" },
                { href: "eligibility.html", label: "Eligibility Checker" },
                { href: "applications.html", label: "My Applications" },
                { href: "notifications.html", label: "Notifications" }
            ];
        } else {
            links = [
                { href: "index.html", label: "Home" },
                { href: "companies.html", label: "Companies" },
                { href: "placement-drives.html", label: "Placement Drives" },
                { href: "login.html", label: "Login" },
                { href: "register.html", label: "Student Register" }
            ];
        }

        sidebar.innerHTML = `
            <div class="sidebar-header">
                <a href="index.html" class="sidebar-brand">
                    <span class="brand-badge">CP</span>
                    <span>CPE-DT</span>
                </a>
            </div>
            <div class="sidebar-role">${roleLabel}</div>
            <nav class="sidebar-nav">
                ${links.map(l => `
                    <a href="${l.href}" class="sidebar-link ${activeFile === l.href ? 'active' : ''}">
                        <span>${l.label}</span>
                    </a>
                `).join("")}
            </nav>
            <div class="sidebar-footer">
                ${auth
                    ? `<button type="button" class="btn btn-secondary btn-sm" style="width:100%;" onclick="logout()">Log Out</button>`
                    : `<a href="login.html" class="btn btn-primary btn-sm" style="width:100%;">Sign In</a>`
                }
            </div>
        `;
    }

    if (topbarUser) {
        if (auth) {
            const initials = (auth.name || auth.email || "U").slice(0, 2).toUpperCase();
            topbarUser.innerHTML = `
                <div class="user-avatar">${escapeHtml(initials)}</div>
                <div>
                    <div style="font-weight:600;line-height:1.2;">${escapeHtml(auth.name || auth.email)}</div>
                    <div style="font-size:0.75rem;color:var(--text-light);">${escapeHtml(auth.role)}</div>
                </div>
            `;
        } else {
            topbarUser.innerHTML = `<a href="login.html" class="btn btn-primary btn-sm">Log In</a>`;
        }
    }

    if (menuToggle && sidebar && overlay) {
        menuToggle.addEventListener("click", () => {
            sidebar.classList.toggle("open");
            overlay.classList.toggle("open");
        });
        overlay.addEventListener("click", () => {
            sidebar.classList.remove("open");
            overlay.classList.remove("open");
        });
    }
}

function showAlert(elementId, message, type = "error") {
    const el = document.getElementById(elementId);
    if (!el) return;
    el.className = `alert alert-${type} show`;
    el.textContent = message;
}

function hideAlert(elementId) {
    const el = document.getElementById(elementId);
    if (el) el.className = "alert";
}

function showToast(message, type = "success") {
    const container = document.getElementById("toast-container");
    if (!container) return;
    const toast = document.createElement("div");
    toast.className = `toast toast-${type}`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 3600);
}

function escapeHtml(value) {
    if (value === null || value === undefined) return "";
    return String(value)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

function formatDate(dateStr) {
    if (!dateStr) return "--";
    const d = new Date(dateStr);
    if (isNaN(d.getTime())) return escapeHtml(dateStr);
    return d.toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" });
}

function statusBadgeClass(status) {
    const s = (status || "").toUpperCase();
    if (["ELIGIBLE", "SELECTED"].includes(s)) return "badge-success";
    if (["NOT ELIGIBLE", "REJECTED", "CANCELLED"].includes(s)) return "badge-danger";
    if (["ASSESSMENT", "INTERVIEW", "ONGOING"].includes(s)) return "badge-warning";
    if (["SHORTLISTED", "UPCOMING", "APPLIED"].includes(s)) return "badge-info";
    return "badge-neutral";
}

function openModal(id) {
    const m = document.getElementById(id);
    if (m) m.classList.add("open");
}

function closeModal(id) {
    const m = document.getElementById(id);
    if (m) m.classList.remove("open");
}
