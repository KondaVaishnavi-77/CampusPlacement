// ============================================================================
// Student Portal Modules (Dashboard, Profile, Companies, Drives, Applications, Notifications)
// ============================================================================

let currentDrivesCache = [];
let currentEligMap = {};

document.addEventListener("DOMContentLoaded", () => {
    const page = window.location.pathname.split("/").pop() || "index.html";
    renderAppShell(page);

    if (page === "student-dashboard.html") initStudentDashboard();
    else if (page === "student-profile.html") initStudentProfile();
    else if (page === "companies.html") initCompaniesPage();
    else if (page === "placement-drives.html") initDrivesPage();
    else if (page === "applications.html") initApplicationsPage();
    else if (page === "notifications.html") initNotificationsPage();
});

// ----------------------------------------------------------------------------
// 1. Student Dashboard
// ----------------------------------------------------------------------------
async function initStudentDashboard() {
    const auth = requireAuth("STUDENT");
    if (!auth) return;

    try {
        const data = await apiRequest(`/students/${auth.studentId}/dashboard`);
        const st = data.student;

        document.getElementById("dashStudentName").textContent = `${st.name} (${st.rollNumber})`;
        document.getElementById("dashStudentMeta").textContent =
            `${st.branch} • CGPA: ${st.cgpa} • Backlogs: ${st.backlogs} • Batch ${st.graduationYear}` +
            (st.hasResume ? ` • Resume: ${st.resumeOriginalName}` : " • Resume not uploaded yet");

        document.getElementById("statTotalDrives").textContent = data.totalDrives;
        document.getElementById("statEligibleDrives").textContent = data.eligibleDrives;
        document.getElementById("statNonEligibleDrives").textContent = data.nonEligibleDrives;
        document.getElementById("statApplied").textContent = data.appliedCount;
        document.getElementById("statSelectedSub").textContent = `${data.selectedCount} Selected • ${data.shortlistedOrFurtherCount} Shortlisted+`;

        const upBox = document.getElementById("dashUpcomingDrives");
        if (!data.upcomingDrives || data.upcomingDrives.length === 0) {
            upBox.innerHTML = `<p class="text-muted">No upcoming placement drives available.</p>`;
        } else {
            upBox.innerHTML = data.upcomingDrives.map(d => `
                <div style="border-bottom:1px solid var(--border);padding:0.75rem 0;">
                    <div class="flex-between">
                        <div>
                            <strong>${escapeHtml(d.companyName)}</strong> — ${escapeHtml(d.jobRole)}
                            <div class="text-sm text-muted">
                                ${d.packageLpa} LPA • Drive: ${formatDate(d.driveDate)} • Deadline: ${formatDate(d.applicationDeadline)}
                            </div>
                        </div>
                        <div style="display:flex;gap:0.45rem;align-items:center;">
                            <span class="badge ${statusBadgeClass(d.status)}">${escapeHtml(d.status)}</span>
                            ${d.alreadyApplied
                                ? `<span class="badge badge-info">${escapeHtml(d.applicationStatus)}</span>`
                                : (d.canApply
                                    ? `<button class="btn btn-primary btn-sm" onclick="applyToDrive(${d.driveId}, initStudentDashboard)">Apply</button>`
                                    : "")}
                        </div>
                    </div>
                    ${!d.eligible ? `<div class="text-sm" style="color:var(--danger);margin-top:0.25rem;">Reason: ${escapeHtml(d.summaryReason)}</div>` : ""}
                </div>
            `).join("");
        }

        const notifBox = document.getElementById("dashNotifications");
        if (!data.recentNotifications || data.recentNotifications.length === 0) {
            notifBox.innerHTML = `<p class="text-muted">No notifications yet.</p>`;
        } else {
            notifBox.innerHTML = data.recentNotifications.map(n => `
                <div style="border-bottom:1px solid var(--border);padding:0.65rem 0;">
                    <div class="flex-between">
                        <strong style="font-size:0.92rem;">${escapeHtml(n.title)}</strong>
                        <span class="badge badge-neutral">${escapeHtml(n.type)}</span>
                    </div>
                    <p class="text-sm text-muted">${escapeHtml(n.message)}</p>
                </div>
            `).join("");
        }

        const appBody = document.getElementById("dashApplicationsBody");
        if (!data.recentApplications || data.recentApplications.length === 0) {
            appBody.innerHTML = `<tr><td colspan="5" class="text-muted">You have not applied to any drives yet.</td></tr>`;
        } else {
            appBody.innerHTML = data.recentApplications.map(a => `
                <tr>
                    <td><strong>${escapeHtml(a.companyName)}</strong></td>
                    <td>${escapeHtml(a.jobRole)}</td>
                    <td>${a.packageLpa} LPA</td>
                    <td>${formatDate(a.driveDate)}</td>
                    <td><span class="badge ${statusBadgeClass(a.status)}">${escapeHtml(a.status)}</span></td>
                </tr>
            `).join("");
        }
    } catch (err) {
        showAlert("dashboardAlert", err.message, "error");
    }
}

// ----------------------------------------------------------------------------
// 2. Student Profile & Resume Upload
// ----------------------------------------------------------------------------
async function initStudentProfile() {
    const auth = requireAuth("STUDENT");
    if (!auth) return;

    await loadStudentProfile(auth.studentId);

    document.getElementById("profileForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        hideAlert("profileAlert");

        const payload = {
            name: document.getElementById("profName").value.trim(),
            rollNumber: document.getElementById("profRoll").value.trim(),
            email: document.getElementById("profEmail").value.trim(),
            phone: document.getElementById("profPhone").value.trim(),
            branch: document.getElementById("profBranch").value,
            graduationYear: parseInt(document.getElementById("profGradYear").value, 10),
            cgpa: parseFloat(document.getElementById("profCgpa").value),
            backlogs: parseInt(document.getElementById("profBacklogs").value, 10),
            skills: document.getElementById("profSkills").value.trim()
        };

        try {
            const updated = await apiRequest(`/students/${auth.studentId}`, "PUT", payload);
            const current = getAuth();
            current.name = updated.name;
            current.email = updated.email;
            saveAuth(current);
            showAlert("profileAlert", "Academic profile updated successfully!", "success");
            showToast("Profile updated", "success");
        } catch (err) {
            showAlert("profileAlert", err.message, "error");
        }
    });

    document.getElementById("resumeForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        hideAlert("profileAlert");
        const fileInput = document.getElementById("resumeFile");
        if (!fileInput.files || fileInput.files.length === 0) {
            showAlert("profileAlert", "Please select a resume file.", "error");
            return;
        }
        const formData = new FormData();
        formData.append("file", fileInput.files[0]);

        try {
            const updated = await apiRequest(`/students/${auth.studentId}/resume`, "POST", formData, true, true);
            renderResumeStatus(updated);
            fileInput.value = "";
            showAlert("profileAlert", "Resume uploaded successfully!", "success");
            showToast("Resume uploaded", "success");
        } catch (err) {
            showAlert("profileAlert", err.message, "error");
        }
    });
}

async function loadStudentProfile(studentId) {
    try {
        const st = await apiRequest(`/students/${studentId}`);
        document.getElementById("profName").value = st.name || "";
        document.getElementById("profRoll").value = st.rollNumber || "";
        document.getElementById("profEmail").value = st.email || "";
        document.getElementById("profPhone").value = st.phone || "";
        document.getElementById("profBranch").value = st.branch || "CSE";
        document.getElementById("profGradYear").value = st.graduationYear || 2027;
        document.getElementById("profCgpa").value = st.cgpa ?? 0;
        document.getElementById("profBacklogs").value = st.backlogs ?? 0;
        document.getElementById("profSkills").value = st.skills || "";
        renderResumeStatus(st);
    } catch (err) {
        showAlert("profileAlert", err.message, "error");
    }
}

function renderResumeStatus(st) {
    const box = document.getElementById("resumeStatusBox");
    if (st.hasResume) {
        box.innerHTML = `
            <div class="flex-between">
                <div>
                    <strong>Current Resume:</strong> ${escapeHtml(st.resumeOriginalName)}
                </div>
                <button type="button" class="btn btn-outline btn-sm"
                    onclick="downloadStudentResume(${st.id}, '${escapeHtml(st.resumeOriginalName)}')">
                    Download Resume
                </button>
            </div>
        `;
    } else {
        box.innerHTML = `<strong>No resume uploaded yet.</strong> Upload a PDF, DOC, or DOCX file below.`;
    }
}

// ----------------------------------------------------------------------------
// 3. Companies Listing
// ----------------------------------------------------------------------------
async function initCompaniesPage() {
    const load = async () => {
        const q = document.getElementById("companySearch").value.trim();
        const url = q ? `/companies?search=${encodeURIComponent(q)}` : "/companies";
        const grid = document.getElementById("companiesGrid");
        try {
            const companies = await apiRequest(url, "GET", null, false);
            if (companies.length === 0) {
                grid.innerHTML = `<div class="empty-state">No companies match your search.</div>`;
                return;
            }
            grid.innerHTML = companies.map(c => `
                <div class="card card-hover">
                    <div class="company-header">
                        <img src="${escapeHtml(c.logoUrl)}" alt="${escapeHtml(c.name)}" class="company-logo">
                        <div>
                            <h3>${escapeHtml(c.name)}</h3>
                            <div class="text-sm text-muted">${escapeHtml(c.industry)} • ${escapeHtml(c.location)}</div>
                        </div>
                    </div>
                    <p class="text-sm text-muted">${escapeHtml(c.description || "Partner campus recruiter.")}</p>
                    <div class="meta-list">
                        <div class="meta-item"><span>Active Drives</span><strong>${c.activeDrivesCount}</strong></div>
                        <div class="meta-item"><span>HR Contact</span><strong>${escapeHtml(c.hrContactName || "Placement Cell")}</strong></div>
                    </div>
                    <div class="flex-between mt-1">
                        ${c.website ? `<a href="${escapeHtml(c.website)}" target="_blank" rel="noopener" class="text-sm">Visit Website</a>` : `<span></span>`}
                        <a href="placement-drives.html" class="btn btn-outline btn-sm">View Drives</a>
                    </div>
                </div>
            `).join("");
        } catch (err) {
            grid.innerHTML = `<div class="empty-state">${escapeHtml(err.message)}</div>`;
        }
    };

    document.getElementById("companySearchBtn").addEventListener("click", load);
    document.getElementById("companySearch").addEventListener("keyup", (e) => {
        if (e.key === "Enter") load();
    });
    load();
}

// ----------------------------------------------------------------------------
// 4. Placement Drives Page
// ----------------------------------------------------------------------------
async function initDrivesPage() {
    const auth = getAuth();

    const loadDrives = async () => {
        const listEl = document.getElementById("drivesList");
        try {
            const drives = await apiRequest("/drives", "GET", null, false);
            currentDrivesCache = drives;
            currentEligMap = {};

            if (auth && auth.role === "STUDENT" && auth.studentId) {
                const checks = await apiRequest(`/eligibility/student/${auth.studentId}`);
                checks.forEach(c => { currentEligMap[c.driveId] = c; });
            }
            renderDrivesList();
        } catch (err) {
            listEl.innerHTML = `<div class="empty-state">${escapeHtml(err.message)}</div>`;
        }
    };

    document.getElementById("driveSearch").addEventListener("input", renderDrivesList);
    document.getElementById("driveStatusFilter").addEventListener("change", renderDrivesList);
    await loadDrives();
}

function renderDrivesList() {
    const listEl = document.getElementById("drivesList");
    const q = document.getElementById("driveSearch").value.trim().toLowerCase();
    const statusFilter = document.getElementById("driveStatusFilter").value;
    const auth = getAuth();

    const filtered = currentDrivesCache.filter(d => {
        if (statusFilter !== "ALL" && d.status !== statusFilter) return false;
        if (!q) return true;
        return d.companyName.toLowerCase().includes(q)
            || d.jobRole.toLowerCase().includes(q)
            || (d.requiredSkills && d.requiredSkills.toLowerCase().includes(q));
    });

    if (filtered.length === 0) {
        listEl.innerHTML = `<div class="empty-state">No placement drives found for your filters.</div>`;
        return;
    }

    listEl.innerHTML = filtered.map(d => {
        const check = currentEligMap[d.id];
        const skills = (d.requiredSkills || "").split(",").map(s => s.trim()).filter(Boolean);
        let actionBtn = "";
        let eligBanner = "";

        if (auth && auth.role === "STUDENT" && check) {
            eligBanner = `
                <div style="margin:0.7rem 0;padding:0.6rem 0.8rem;border-radius:6px;font-size:0.84rem;
                     background:${check.eligible ? 'var(--success-bg)' : 'var(--danger-bg)'};
                     color:${check.eligible ? 'var(--success)' : 'var(--danger)'};">
                    <strong>${escapeHtml(check.status)}</strong> — ${escapeHtml(check.summaryReason)}
                </div>
            `;
            if (check.alreadyApplied) {
                actionBtn = `<span class="badge badge-info">Applied (${escapeHtml(check.applicationStatus)})</span>`;
            } else if (check.canApply) {
                actionBtn = `<button class="btn btn-primary btn-sm" onclick="applyToDrive(${d.id}, initDrivesPage)">Apply Now</button>`;
            }
        } else if (!auth) {
            actionBtn = `<a href="login.html" class="btn btn-outline btn-sm">Login to Apply</a>`;
        }

        return `
            <div class="card card-hover">
                <div class="flex-between">
                    <div class="company-header" style="margin-bottom:0;">
                        <img src="${escapeHtml(d.companyLogoUrl)}" alt="${escapeHtml(d.companyName)}" class="company-logo">
                        <div>
                            <h3>${escapeHtml(d.companyName)}</h3>
                            <div class="text-sm text-muted">${escapeHtml(d.jobRole)} • ${escapeHtml(d.driveMode)}</div>
                        </div>
                    </div>
                    <span class="badge ${statusBadgeClass(d.status)}">${escapeHtml(d.status)}</span>
                </div>

                <div class="meta-list">
                    <div class="meta-item"><span>Package</span><strong>${d.packageLpa} LPA</strong></div>
                    <div class="meta-item"><span>Min CGPA / Max Backlogs</span><strong>${d.minCgpa} / ${d.maxBacklogs}</strong></div>
                    <div class="meta-item"><span>Eligible Branches</span><strong>${escapeHtml(d.eligibleBranches)}</strong></div>
                    <div class="meta-item"><span>Apply By / Drive Date</span><strong>${formatDate(d.applicationDeadline)} / ${formatDate(d.driveDate)}</strong></div>
                </div>

                <div class="chip-list">
                    ${skills.map(s => `<span class="chip">${escapeHtml(s)}</span>`).join("")}
                </div>

                ${eligBanner}

                <div class="flex-between mt-1">
                    <button type="button" class="btn btn-secondary btn-sm" onclick="viewDriveDetails(${d.id})">Job Description</button>
                    ${actionBtn}
                </div>
            </div>
        `;
    }).join("");
}

function viewDriveDetails(driveId) {
    const d = currentDrivesCache.find(item => item.id === driveId);
    if (!d) return;
    document.getElementById("driveModalTitle").textContent = `${d.companyName} — ${d.jobRole}`;
    document.getElementById("driveModalBody").innerHTML = `
        <p><strong>Package:</strong> ${d.packageLpa} LPA (${escapeHtml(d.salaryDetails || "Standard CTC")})</p>
        <p class="mt-1"><strong>Venue &amp; Mode:</strong> ${escapeHtml(d.venue || "TBA")} (${escapeHtml(d.driveMode)})</p>
        <p class="mt-1"><strong>Application Deadline:</strong> ${formatDate(d.applicationDeadline)} | <strong>Drive Date:</strong> ${formatDate(d.driveDate)}</p>
        <p class="mt-1"><strong>Eligibility:</strong> Min CGPA ${d.minCgpa}, Branches: ${escapeHtml(d.eligibleBranches)}, Max Backlogs: ${d.maxBacklogs}${d.graduationYear ? `, Batch ${d.graduationYear}` : ""}</p>
        <div class="mt-2">
            <strong>Job Description</strong>
            <p class="text-muted mt-1">${escapeHtml(d.jobDescription)}</p>
        </div>
        ${d.additionalRequirements ? `<div class="mt-1"><strong>Additional Notes:</strong> <span class="text-muted">${escapeHtml(d.additionalRequirements)}</span></div>` : ""}
    `;
    openModal("driveModal");
}

async function applyToDrive(driveId, reloadCallback) {
    const auth = requireAuth("STUDENT");
    if (!auth) return;
    try {
        await apiRequest("/applications", "POST", { studentId: auth.studentId, driveId });
        showToast("Application submitted successfully!", "success");
        if (typeof reloadCallback === "function") reloadCallback();
    } catch (err) {
        showToast(err.message, "error");
    }
}

// ----------------------------------------------------------------------------
// 5. Applications Tracking Page
// ----------------------------------------------------------------------------
async function initApplicationsPage() {
    const auth = requireAuth();
    if (!auth) return;

    const endpoint = auth.role === "ADMIN" ? "/applications" : `/applications/student/${auth.studentId}`;
    let apps = [];

    const renderApps = () => {
        const filter = document.getElementById("appStatusFilter").value;
        const container = document.getElementById("applicationsContainer");
        const filtered = apps.filter(a => filter === "ALL" || a.status === filter);

        if (filtered.length === 0) {
            container.innerHTML = `<div class="empty-state">No applications found for the selected filter.</div>`;
            return;
        }

        const stages = ["APPLIED", "SHORTLISTED", "ASSESSMENT", "INTERVIEW", "SELECTED"];
        container.innerHTML = filtered.map(a => {
            const currentIdx = stages.indexOf(a.status);
            const isRejected = a.status === "REJECTED";
            return `
                <div class="card mb-1">
                    <div class="flex-between">
                        <div class="company-header" style="margin-bottom:0;">
                            <img src="${escapeHtml(a.companyLogoUrl)}" alt="${escapeHtml(a.companyName)}" class="company-logo">
                            <div>
                                <h3>${escapeHtml(a.companyName)} — ${escapeHtml(a.jobRole)}</h3>
                                <div class="text-sm text-muted">
                                    ${auth.role === "ADMIN" ? `${escapeHtml(a.studentName)} (${escapeHtml(a.rollNumber)}) • ` : ""}
                                    Package: ${a.packageLpa} LPA • Drive Date: ${formatDate(a.driveDate)} • Applied: ${formatDate(a.appliedAt)}
                                </div>
                            </div>
                        </div>
                        <span class="badge ${statusBadgeClass(a.status)}">${escapeHtml(a.status)}</span>
                    </div>

                    <div class="pipeline">
                        ${stages.map((st, idx) => {
                            let cls = "";
                            if (isRejected && idx === 0) cls = "done";
                            else if (a.status === "SELECTED" && st === "SELECTED") cls = "selected";
                            else if (idx < currentIdx) cls = "done";
                            else if (idx === currentIdx) cls = "current";
                            return `<span class="pipeline-step ${cls}">${st}</span>`;
                        }).join("")}
                        ${isRejected ? `<span class="pipeline-step rejected">REJECTED</span>` : ""}
                    </div>

                    ${a.remarks ? `<p class="text-sm text-muted mt-1"><strong>Officer Remarks:</strong> ${escapeHtml(a.remarks)}</p>` : ""}
                </div>
            `;
        }).join("");
    };

    try {
        apps = await apiRequest(endpoint);
        renderApps();
        document.getElementById("appStatusFilter").addEventListener("change", renderApps);
    } catch (err) {
        document.getElementById("applicationsContainer").innerHTML = `<div class="empty-state">${escapeHtml(err.message)}</div>`;
    }
}

// ----------------------------------------------------------------------------
// 6. Notifications Page
// ----------------------------------------------------------------------------
async function initNotificationsPage() {
    const auth = requireAuth();
    if (!auth) return;

    if (auth.role === "ADMIN") {
        const box = document.getElementById("adminPublishBox");
        box.style.display = "block";
        document.getElementById("publishNotifForm").addEventListener("submit", async (e) => {
            e.preventDefault();
            hideAlert("notifAlert");
            try {
                await apiRequest("/notifications", "POST", {
                    title: document.getElementById("notifTitle").value.trim(),
                    type: document.getElementById("notifType").value,
                    message: document.getElementById("notifMessage").value.trim(),
                    targetRole: "STUDENT"
                });
                document.getElementById("publishNotifForm").reset();
                showAlert("notifAlert", "Announcement published to all students!", "success");
                showToast("Notification sent", "success");
                loadNotifications();
            } catch (err) {
                showAlert("notifAlert", err.message, "error");
            }
        });
    }

    await loadNotifications();
}

async function loadNotifications() {
    const listEl = document.getElementById("notificationsList");
    try {
        const items = await apiRequest("/notifications");
        if (items.length === 0) {
            listEl.innerHTML = `<div class="empty-state">No notifications available.</div>`;
            return;
        }
        listEl.innerHTML = items.map(n => `
            <div class="card" style="${n.read ? 'opacity:0.82;' : 'border-left:4px solid var(--primary);'}">
                <div class="flex-between">
                    <div>
                        <span class="badge ${n.type === 'STATUS' ? 'badge-success' : 'badge-info'}">${escapeHtml(n.type)}</span>
                        <strong style="margin-left:0.5rem;">${escapeHtml(n.title)}</strong>
                    </div>
                    <div class="text-sm text-muted">${formatDate(n.createdAt)}</div>
                </div>
                <p class="mt-1 text-muted">${escapeHtml(n.message)}</p>
                <div class="flex-between mt-1">
                    <span class="text-sm text-light">${n.driveTitle ? `Drive: ${escapeHtml(n.driveTitle)}` : ""}</span>
                    ${!n.read ? `<button class="btn btn-secondary btn-sm" onclick="markNotificationRead(${n.id})">Mark as Read</button>` : `<span class="text-sm text-light">Read</span>`}
                </div>
            </div>
        `).join("");
    } catch (err) {
        listEl.innerHTML = `<div class="empty-state">${escapeHtml(err.message)}</div>`;
    }
}

async function markNotificationRead(id) {
    try {
        await apiRequest(`/notifications/${id}/read`, "PUT");
        loadNotifications();
    } catch (err) {
        showToast(err.message, "error");
    }
}
