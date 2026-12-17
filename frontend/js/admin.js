// ============================================================================
// Admin / Placement Officer Modules
// ============================================================================

let adminCompaniesCache = [];
let adminDrivesCache = [];

document.addEventListener("DOMContentLoaded", () => {
    const page = window.location.pathname.split("/").pop();
    const auth = requireAuth("ADMIN");
    if (!auth) return;
    renderAppShell(page);

    if (page === "admin-dashboard.html") initAdminDashboard();
    else if (page === "manage-companies.html") initManageCompanies();
    else if (page === "manage-drives.html") initManageDrives();
    else if (page === "manage-students.html") initManageStudents();
});

// ----------------------------------------------------------------------------
// 1. Admin Dashboard & Reports
// ----------------------------------------------------------------------------
async function initAdminDashboard() {
    try {
        const [report, applications] = await Promise.all([
            apiRequest("/admin/reports"),
            apiRequest("/applications")
        ]);

        document.getElementById("admStudents").textContent = report.totalStudents;
        document.getElementById("admCompanies").textContent = report.totalCompanies;
        document.getElementById("admDrives").textContent = report.totalDrives;
        document.getElementById("admUpcomingSub").textContent = `${report.upcomingDrives} Upcoming • ${report.completedDrives} Completed`;
        document.getElementById("admSelected").textContent = report.selectedStudents;
        document.getElementById("admAppsSub").textContent = `${report.totalApplications} Total Applications`;

        renderBarChart("statusChart", report.applicationsByStatus, report.totalApplications);

        const branchData = {};
        for (const [branch, count] of Object.entries(report.studentsByBranch || {})) {
            const sel = (report.selectionsByBranch && report.selectionsByBranch[branch]) || 0;
            branchData[`${branch} (${sel} selected)`] = count;
        }
        renderBarChart("branchChart", branchData, report.totalStudents);

        const tbody = document.getElementById("adminRecentAppsBody");
        const recent = applications.slice(0, 8);
        if (recent.length === 0) {
            tbody.innerHTML = `<tr><td colspan="5" class="text-muted">No applications submitted yet.</td></tr>`;
        } else {
            tbody.innerHTML = recent.map(a => `
                <tr>
                    <td><strong>${escapeHtml(a.studentName)}</strong><div class="text-sm text-muted">${escapeHtml(a.rollNumber)}</div></td>
                    <td>${escapeHtml(a.studentBranch)} • ${a.studentCgpa}</td>
                    <td><strong>${escapeHtml(a.companyName)}</strong><div class="text-sm text-muted">${escapeHtml(a.jobRole)}</div></td>
                    <td><span class="badge ${statusBadgeClass(a.status)}">${escapeHtml(a.status)}</span></td>
                    <td>
                        <div style="display:flex;gap:0.4rem;">
                            <select id="quickStatus_${a.id}" class="form-control" style="padding:0.35rem;font-size:0.82rem;">
                                ${renderStatusOptions(a.status)}
                            </select>
                            <button class="btn btn-primary btn-sm" onclick="quickUpdateAppStatus(${a.id})">Save</button>
                        </div>
                    </td>
                </tr>
            `).join("");
        }
    } catch (err) {
        showToast(err.message, "error");
    }
}

function renderBarChart(containerId, mapObj, total) {
    const el = document.getElementById(containerId);
    const entries = Object.entries(mapObj || {});
    if (entries.length === 0) {
        el.innerHTML = `<p class="text-muted">No data available.</p>`;
        return;
    }
    const maxVal = Math.max(total || 1, ...entries.map(([, v]) => v), 1);
    el.innerHTML = entries.map(([label, value]) => {
        const pct = Math.round((value / maxVal) * 100);
        return `
            <div class="bar-row">
                <div class="bar-label">
                    <span>${escapeHtml(label)}</span>
                    <span>${value}</span>
                </div>
                <div class="bar-track">
                    <div class="bar-fill" style="width:${pct}%"></div>
                </div>
            </div>
        `;
    }).join("");
}

async function quickUpdateAppStatus(appId) {
    const status = document.getElementById(`quickStatus_${appId}`).value;
    try {
        await apiRequest(`/applications/${appId}/status`, "PUT", { status });
        showToast(`Status updated to ${status}`, "success");
        initAdminDashboard();
    } catch (err) {
        showToast(err.message, "error");
    }
}

// ----------------------------------------------------------------------------
// 2. Manage Companies
// ----------------------------------------------------------------------------
async function initManageCompanies() {
    await loadAdminCompanies();

    document.getElementById("adminCompanySearch").addEventListener("input", renderAdminCompaniesTable);

    document.getElementById("companyForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        hideAlert("companyFormAlert");

        const id = document.getElementById("compId").value;
        const payload = {
            name: document.getElementById("compName").value.trim(),
            industry: document.getElementById("compIndustry").value.trim(),
            location: document.getElementById("compLocation").value.trim(),
            website: document.getElementById("compWebsite").value.trim(),
            hrContactName: document.getElementById("compHrName").value.trim(),
            hrContactEmail: document.getElementById("compHrEmail").value.trim(),
            logoUrl: document.getElementById("compLogo").value.trim(),
            description: document.getElementById("compDescription").value.trim()
        };

        try {
            if (id) {
                await apiRequest(`/companies/${id}`, "PUT", payload);
                showToast("Company updated successfully", "success");
            } else {
                await apiRequest("/companies", "POST", payload);
                showToast("Company added successfully", "success");
            }
            closeModal("companyModal");
            await loadAdminCompanies();
        } catch (err) {
            showAlert("companyFormAlert", err.message, "error");
        }
    });
}

async function loadAdminCompanies() {
    try {
        adminCompaniesCache = await apiRequest("/companies");
        renderAdminCompaniesTable();
    } catch (err) {
        showToast(err.message, "error");
    }
}

function renderAdminCompaniesTable() {
    const q = document.getElementById("adminCompanySearch").value.trim().toLowerCase();
    const tbody = document.getElementById("adminCompaniesBody");
    const filtered = adminCompaniesCache.filter(c =>
        !q || c.name.toLowerCase().includes(q) || c.industry.toLowerCase().includes(q) || c.location.toLowerCase().includes(q)
    );

    if (filtered.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" class="text-muted">No companies found.</td></tr>`;
        return;
    }

    tbody.innerHTML = filtered.map(c => `
        <tr>
            <td>
                <div style="display:flex;align-items:center;gap:0.65rem;">
                    <img src="${escapeHtml(c.logoUrl)}" alt="${escapeHtml(c.name)}" class="company-logo" style="width:36px;height:36px;">
                    <strong>${escapeHtml(c.name)}</strong>
                </div>
            </td>
            <td>${escapeHtml(c.industry)}</td>
            <td>${escapeHtml(c.location)}</td>
            <td>${escapeHtml(c.hrContactName || "--")}<div class="text-sm text-muted">${escapeHtml(c.hrContactEmail || "")}</div></td>
            <td><span class="badge badge-info">${c.activeDrivesCount}</span></td>
            <td>
                <button class="btn btn-secondary btn-sm" onclick="editCompany(${c.id})">Edit</button>
                <button class="btn btn-danger btn-sm" onclick="deleteCompany(${c.id}, '${escapeHtml(c.name)}')">Delete</button>
            </td>
        </tr>
    `).join("");
}

function openCompanyModal() {
    document.getElementById("companyForm").reset();
    document.getElementById("compId").value = "";
    document.getElementById("companyModalTitle").textContent = "Add Company";
    hideAlert("companyFormAlert");
    openModal("companyModal");
}

function editCompany(id) {
    const c = adminCompaniesCache.find(item => item.id === id);
    if (!c) return;
    document.getElementById("compId").value = c.id;
    document.getElementById("compName").value = c.name || "";
    document.getElementById("compIndustry").value = c.industry || "";
    document.getElementById("compLocation").value = c.location || "";
    document.getElementById("compWebsite").value = c.website || "";
    document.getElementById("compHrName").value = c.hrContactName || "";
    document.getElementById("compHrEmail").value = c.hrContactEmail || "";
    document.getElementById("compLogo").value = c.logoUrl || "";
    document.getElementById("compDescription").value = c.description || "";
    document.getElementById("companyModalTitle").textContent = "Edit Company";
    hideAlert("companyFormAlert");
    openModal("companyModal");
}

async function deleteCompany(id, name) {
    if (!confirm(`Delete company "${name}" and all its placement drives?`)) return;
    try {
        await apiRequest(`/companies/${id}`, "DELETE");
        showToast("Company deleted", "success");
        loadAdminCompanies();
    } catch (err) {
        showToast(err.message, "error");
    }
}

// ----------------------------------------------------------------------------
// 3. Manage Placement Drives & Eligibility Criteria
// ----------------------------------------------------------------------------
async function initManageDrives() {
    await Promise.all([loadCompaniesForDriveDropdown(), loadAdminDrives()]);

    document.getElementById("adminDriveStatusFilter").addEventListener("change", renderAdminDrivesTable);

    document.getElementById("driveForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        hideAlert("driveFormAlert");

        const id = document.getElementById("drvId").value;
        const gradYearVal = document.getElementById("drvGradYear").value;
        const payload = {
            companyId: parseInt(document.getElementById("drvCompanyId").value, 10),
            jobRole: document.getElementById("drvJobRole").value.trim(),
            packageLpa: parseFloat(document.getElementById("drvPackage").value),
            salaryDetails: document.getElementById("drvSalaryDetails").value.trim(),
            applicationDeadline: document.getElementById("drvDeadline").value,
            driveDate: document.getElementById("drvDate").value,
            venue: document.getElementById("drvVenue").value.trim(),
            driveMode: document.getElementById("drvMode").value,
            status: document.getElementById("drvStatus").value,
            requiredSkills: document.getElementById("drvSkills").value.trim(),
            minCgpa: parseFloat(document.getElementById("drvMinCgpa").value),
            maxBacklogs: parseInt(document.getElementById("drvMaxBacklogs").value, 10),
            eligibleBranches: document.getElementById("drvBranches").value.trim(),
            graduationYear: gradYearVal ? parseInt(gradYearVal, 10) : null,
            jobDescription: document.getElementById("drvJobDesc").value.trim(),
            additionalRequirements: document.getElementById("drvAddReq").value.trim()
        };

        try {
            if (id) {
                await apiRequest(`/drives/${id}`, "PUT", payload);
                showToast("Placement drive updated", "success");
            } else {
                await apiRequest("/drives", "POST", payload);
                showToast("Placement drive created & students notified!", "success");
            }
            closeModal("driveFormModal");
            await loadAdminDrives();
        } catch (err) {
            showAlert("driveFormAlert", err.message, "error");
        }
    });
}

async function loadCompaniesForDriveDropdown() {
    const companies = await apiRequest("/companies");
    const select = document.getElementById("drvCompanyId");
    select.innerHTML = companies.map(c => `<option value="${c.id}">${escapeHtml(c.name)}</option>`).join("");
}

async function loadAdminDrives() {
    try {
        adminDrivesCache = await apiRequest("/drives");
        renderAdminDrivesTable();
    } catch (err) {
        showToast(err.message, "error");
    }
}

function renderAdminDrivesTable() {
    const statusFilter = document.getElementById("adminDriveStatusFilter").value;
    const tbody = document.getElementById("adminDrivesBody");
    const filtered = adminDrivesCache.filter(d => statusFilter === "ALL" || d.status === statusFilter);

    if (filtered.length === 0) {
        tbody.innerHTML = `<tr><td colspan="7" class="text-muted">No placement drives found.</td></tr>`;
        return;
    }

    tbody.innerHTML = filtered.map(d => `
        <tr>
            <td><strong>${escapeHtml(d.companyName)}</strong><div class="text-sm text-muted">${escapeHtml(d.jobRole)}</div></td>
            <td>${d.packageLpa} LPA</td>
            <td class="text-sm">
                Min CGPA: <strong>${d.minCgpa}</strong><br>
                Branches: <strong>${escapeHtml(d.eligibleBranches)}</strong><br>
                Backlogs &le; ${d.maxBacklogs}
            </td>
            <td class="text-sm">
                Apply: ${formatDate(d.applicationDeadline)}<br>
                Drive: ${formatDate(d.driveDate)}
            </td>
            <td><span class="badge ${statusBadgeClass(d.status)}">${escapeHtml(d.status)}</span></td>
            <td><strong>${d.applicantsCount}</strong></td>
            <td>
                <div style="display:flex;gap:0.35rem;flex-wrap:wrap;">
                    <button class="btn btn-outline btn-sm" onclick="inspectDriveEligibility(${d.id}, '${escapeHtml(d.companyName)}')">Eligibility</button>
                    <button class="btn btn-secondary btn-sm" onclick="editDrive(${d.id})">Edit</button>
                    <button class="btn btn-danger btn-sm" onclick="deleteDrive(${d.id})">Delete</button>
                </div>
            </td>
        </tr>
    `).join("");
}

function openDriveModal() {
    document.getElementById("driveForm").reset();
    document.getElementById("drvId").value = "";
    document.getElementById("drvMinCgpa").value = "7.0";
    document.getElementById("drvMaxBacklogs").value = "0";
    document.getElementById("drvBranches").value = "CSE,IT,ECE";
    document.getElementById("drvGradYear").value = "2027";
    document.getElementById("driveFormModalTitle").textContent = "Create Placement Drive";
    hideAlert("driveFormAlert");
    openModal("driveFormModal");
}

function editDrive(id) {
    const d = adminDrivesCache.find(item => item.id === id);
    if (!d) return;
    document.getElementById("drvId").value = d.id;
    document.getElementById("drvCompanyId").value = d.companyId;
    document.getElementById("drvJobRole").value = d.jobRole || "";
    document.getElementById("drvPackage").value = d.packageLpa;
    document.getElementById("drvSalaryDetails").value = d.salaryDetails || "";
    document.getElementById("drvDeadline").value = d.applicationDeadline || "";
    document.getElementById("drvDate").value = d.driveDate || "";
    document.getElementById("drvVenue").value = d.venue || "";
    document.getElementById("drvMode").value = d.driveMode || "On-Campus";
    document.getElementById("drvStatus").value = d.status || "UPCOMING";
    document.getElementById("drvSkills").value = d.requiredSkills || "";
    document.getElementById("drvMinCgpa").value = d.minCgpa ?? 0;
    document.getElementById("drvMaxBacklogs").value = d.maxBacklogs ?? 0;
    document.getElementById("drvBranches").value = d.eligibleBranches || "ALL";
    document.getElementById("drvGradYear").value = d.graduationYear || "";
    document.getElementById("drvJobDesc").value = d.jobDescription || "";
    document.getElementById("drvAddReq").value = d.additionalRequirements || "";
    document.getElementById("driveFormModalTitle").textContent = "Edit Placement Drive";
    hideAlert("driveFormAlert");
    openModal("driveFormModal");
}

async function deleteDrive(id) {
    if (!confirm("Delete this placement drive?")) return;
    try {
        await apiRequest(`/drives/${id}`, "DELETE");
        showToast("Placement drive deleted", "success");
        loadAdminDrives();
    } catch (err) {
        showToast(err.message, "error");
    }
}

async function inspectDriveEligibility(driveId, companyName) {
    document.getElementById("driveEligModalTitle").textContent = `${companyName} — Eligible & Non-Eligible Students`;
    const body = document.getElementById("driveEligModalBody");
    body.innerHTML = "Evaluating all registered students...";
    openModal("driveEligibilityModal");

    try {
        const list = await apiRequest(`/eligibility/drive/${driveId}/students`);
        const eligibleCount = list.filter(x => x.eligible).length;
        body.innerHTML = `
            <p class="mb-1"><strong>${eligibleCount} Eligible</strong> • <strong>${list.length - eligibleCount} Not Eligible</strong> (Total ${list.length} students)</p>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Student</th>
                            <th>Branch / CGPA / Backlogs</th>
                            <th>Eligibility</th>
                            <th>Reason / Application</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${list.map(r => `
                            <tr>
                                <td><strong>${escapeHtml(r.studentName)}</strong><div class="text-sm text-muted">${escapeHtml(r.rollNumber)}</div></td>
                                <td>${escapeHtml(r.studentBranch)} • ${r.studentCgpa} • BL: ${r.studentBacklogs}</td>
                                <td><span class="badge ${statusBadgeClass(r.status)}">${escapeHtml(r.status)}</span></td>
                                <td class="text-sm">
                                    ${escapeHtml(r.summaryReason)}
                                    ${r.alreadyApplied ? `<div class="badge badge-info mt-1">Applied: ${escapeHtml(r.applicationStatus)}</div>` : ""}
                                </td>
                            </tr>
                        `).join("")}
                    </tbody>
                </table>
            </div>
        `;
    } catch (err) {
        body.innerHTML = `<div class="alert alert-error show">${escapeHtml(err.message)}</div>`;
    }
}

// ----------------------------------------------------------------------------
// 4. Manage Students & All Applications
// ----------------------------------------------------------------------------
async function initManageStudents() {
    await Promise.all([loadAdminStudents(), loadAdminAllApplications()]);

    document.getElementById("filterStudentsBtn").addEventListener("click", loadAdminStudents);
    document.getElementById("adminStudentSearch").addEventListener("keyup", (e) => {
        if (e.key === "Enter") loadAdminStudents();
    });
    document.getElementById("adminAppStatusFilter").addEventListener("change", loadAdminAllApplications);
}

async function loadAdminStudents() {
    const search = document.getElementById("adminStudentSearch").value.trim();
    const branch = document.getElementById("adminStudentBranch").value;
    const params = new URLSearchParams();
    if (branch && branch !== "ALL") params.append("branch", branch);
    if (search) params.append("search", search);

    const tbody = document.getElementById("adminStudentsBody");
    try {
        const students = await apiRequest(`/students?${params.toString()}`);
        if (students.length === 0) {
            tbody.innerHTML = `<tr><td colspan="7" class="text-muted">No students found.</td></tr>`;
            return;
        }
        tbody.innerHTML = students.map(s => `
            <tr>
                <td>
                    <strong>${escapeHtml(s.name)}</strong>
                    <div class="text-sm text-muted">${escapeHtml(s.rollNumber)} • ${escapeHtml(s.email)}</div>
                </td>
                <td>${escapeHtml(s.branch)}</td>
                <td><strong>${s.cgpa}</strong></td>
                <td>${s.backlogs}</td>
                <td>${s.graduationYear}</td>
                <td>
                    ${s.hasResume
                        ? `<button class="btn btn-outline btn-sm" onclick="downloadStudentResume(${s.id}, '${escapeHtml(s.resumeOriginalName)}')">Download</button>`
                        : `<span class="text-sm text-light">Not uploaded</span>`}
                </td>
                <td>
                    <button class="btn btn-danger btn-sm" onclick="deleteStudentRecord(${s.id}, '${escapeHtml(s.name)}')">Delete</button>
                </td>
            </tr>
        `).join("");
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="7">${escapeHtml(err.message)}</td></tr>`;
    }
}

async function deleteStudentRecord(id, name) {
    if (!confirm(`Remove student "${name}" from the system?`)) return;
    try {
        await apiRequest(`/students/${id}`, "DELETE");
        showToast("Student removed", "success");
        await Promise.all([loadAdminStudents(), loadAdminAllApplications()]);
    } catch (err) {
        showToast(err.message, "error");
    }
}

async function loadAdminAllApplications() {
    const status = document.getElementById("adminAppStatusFilter").value;
    const url = status && status !== "ALL" ? `/applications?status=${encodeURIComponent(status)}` : "/applications";
    const tbody = document.getElementById("adminAllAppsBody");

    try {
        const apps = await apiRequest(url);
        if (apps.length === 0) {
            tbody.innerHTML = `<tr><td colspan="6" class="text-muted">No applications found.</td></tr>`;
            return;
        }
        tbody.innerHTML = apps.map(a => `
            <tr>
                <td><strong>${escapeHtml(a.studentName)}</strong><div class="text-sm text-muted">${escapeHtml(a.rollNumber)}</div></td>
                <td><strong>${escapeHtml(a.companyName)}</strong><div class="text-sm text-muted">${escapeHtml(a.jobRole)}</div></td>
                <td>${a.studentCgpa} / ${escapeHtml(a.studentBranch)}</td>
                <td>
                    <select id="appStatus_${a.id}" class="form-control" style="padding:0.35rem;font-size:0.84rem;">
                        ${renderStatusOptions(a.status)}
                    </select>
                </td>
                <td>
                    <input type="text" id="appRemarks_${a.id}" class="form-control" value="${escapeHtml(a.remarks || "")}" placeholder="Remarks..." style="padding:0.35rem;font-size:0.84rem;">
                </td>
                <td>
                    <button class="btn btn-primary btn-sm" onclick="saveApplicationStatus(${a.id})">Update</button>
                </td>
            </tr>
        `).join("");
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="6">${escapeHtml(err.message)}</td></tr>`;
    }
}

async function saveApplicationStatus(appId) {
    const status = document.getElementById(`appStatus_${appId}`).value;
    const remarks = document.getElementById(`appRemarks_${appId}`).value.trim();
    try {
        await apiRequest(`/applications/${appId}/status`, "PUT", { status, remarks });
        showToast(`Application updated to ${status}`, "success");
        loadAdminAllApplications();
    } catch (err) {
        showToast(err.message, "error");
    }
}

function renderStatusOptions(selected) {
    const statuses = ["APPLIED", "SHORTLISTED", "ASSESSMENT", "INTERVIEW", "SELECTED", "REJECTED"];
    return statuses.map(s => `<option value="${s}" ${s === selected ? "selected" : ""}>${s}</option>`).join("");
}
