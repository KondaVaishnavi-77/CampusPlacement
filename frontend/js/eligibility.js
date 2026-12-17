// ============================================================================
// Automatic Eligibility Checker Page Logic
// ============================================================================

let allEligibilityChecks = [];

document.addEventListener("DOMContentLoaded", async () => {
    const auth = requireAuth();
    if (!auth) return;
    renderAppShell("eligibility.html");

    const studentSelect = document.getElementById("eligStudentSelect");
    const driveSelect = document.getElementById("eligDriveSelect");
    const summaryBadge = document.getElementById("eligStudentSummary");

    try {
        const drives = await apiRequest("/drives");
        driveSelect.innerHTML = `<option value="">Select a placement drive...</option>` +
            drives.map(d => `<option value="${d.id}">${escapeHtml(d.companyName)} — ${escapeHtml(d.jobRole)} (${d.packageLpa} LPA)</option>`).join("");

        let activeStudentId = auth.studentId;

        if (auth.role === "ADMIN") {
            const students = await apiRequest("/students");
            studentSelect.style.display = "block";
            studentSelect.innerHTML = students.map(s =>
                `<option value="${s.id}">${escapeHtml(s.name)} (${escapeHtml(s.rollNumber)} • ${escapeHtml(s.branch)} • ${s.cgpa})</option>`
            ).join("");
            if (students.length > 0) {
                activeStudentId = students[0].id;
            }
            summaryBadge.textContent = "Admin Inspector Mode";
            studentSelect.addEventListener("change", () => loadMatrix(studentSelect.value));
        } else {
            const st = await apiRequest(`/students/${auth.studentId}`);
            summaryBadge.textContent = `${st.branch} | CGPA ${st.cgpa} | Backlogs ${st.backlogs} | Batch ${st.graduationYear}`;
        }

        if (activeStudentId) {
            await loadMatrix(activeStudentId);
        }

        document.getElementById("checkSingleDriveBtn").addEventListener("click", async () => {
            const sid = auth.role === "ADMIN" ? studentSelect.value : auth.studentId;
            const did = driveSelect.value;
            if (!sid || !did) {
                showToast("Please select a placement drive first.", "error");
                return;
            }
            try {
                const res = await apiRequest(`/eligibility/check/${sid}/${did}`);
                renderSingleEligibilityResult(res, auth.role === "STUDENT");
            } catch (err) {
                showToast(err.message, "error");
            }
        });

        document.getElementById("eligFilterStatus").addEventListener("change", renderMatrixCards);
    } catch (err) {
        showToast(err.message, "error");
    }
});

async function loadMatrix(studentId) {
    try {
        allEligibilityChecks = await apiRequest(`/eligibility/student/${studentId}`);
        renderMatrixCards();
    } catch (err) {
        document.getElementById("allEligibilityGrid").innerHTML = `<div class="empty-state">${escapeHtml(err.message)}</div>`;
    }
}

function renderSingleEligibilityResult(r, isStudent) {
    const box = document.getElementById("singleEligibilityResult");
    const statusCls = r.eligible ? "badge-success" : "badge-danger";

    box.innerHTML = `
        <div class="card" style="border-left:5px solid ${r.eligible ? 'var(--success)' : 'var(--danger)'};background:var(--bg);">
            <div class="flex-between mb-1">
                <div>
                    <h3>${escapeHtml(r.companyName)} — ${escapeHtml(r.jobRole)}</h3>
                    <div class="text-sm text-muted">Student: ${escapeHtml(r.studentName)} (${escapeHtml(r.rollNumber)})</div>
                </div>
                <span class="badge ${statusCls}" style="font-size:0.9rem;padding:0.35rem 0.9rem;">${escapeHtml(r.status)}</span>
            </div>

            <div class="table-wrap mt-1">
                <table>
                    <thead>
                        <tr>
                            <th>Criterion</th>
                            <th>Company Requirement</th>
                            <th>Your Academic Value</th>
                            <th>Check</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td>Minimum CGPA</td>
                            <td>${r.requiredMinCgpa}</td>
                            <td>${r.studentCgpa}</td>
                            <td><span class="badge ${r.cgpaMet ? 'badge-success' : 'badge-danger'}">${r.cgpaMet ? 'PASS' : 'FAIL'}</span></td>
                        </tr>
                        <tr>
                            <td>Eligible Branches</td>
                            <td>${escapeHtml(r.requiredBranches)}</td>
                            <td>${escapeHtml(r.studentBranch)}</td>
                            <td><span class="badge ${r.branchMet ? 'badge-success' : 'badge-danger'}">${r.branchMet ? 'PASS' : 'FAIL'}</span></td>
                        </tr>
                        <tr>
                            <td>Max Backlogs</td>
                            <td>${r.requiredMaxBacklogs}</td>
                            <td>${r.studentBacklogs}</td>
                            <td><span class="badge ${r.backlogsMet ? 'badge-success' : 'badge-danger'}">${r.backlogsMet ? 'PASS' : 'FAIL'}</span></td>
                        </tr>
                        <tr>
                            <td>Graduation Year</td>
                            <td>${r.requiredGraduationYear || 'Any'}</td>
                            <td>${r.studentGraduationYear}</td>
                            <td><span class="badge ${r.graduationYearMet ? 'badge-success' : 'badge-danger'}">${r.graduationYearMet ? 'PASS' : 'FAIL'}</span></td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <div class="mt-2 flex-between">
                <div class="text-sm" style="color:${r.eligible ? 'var(--success)' : 'var(--danger)'};font-weight:600;">
                    ${escapeHtml(r.summaryReason)}
                </div>
                ${isStudent && r.canApply
                    ? `<button class="btn btn-primary btn-sm" onclick="applyFromEligibility(${r.driveId})">Apply Now</button>`
                    : (r.alreadyApplied ? `<span class="badge badge-info">Already Applied (${escapeHtml(r.applicationStatus)})</span>` : "")}
            </div>
        </div>
    `;
}

function renderMatrixCards() {
    const filter = document.getElementById("eligFilterStatus").value;
    const grid = document.getElementById("allEligibilityGrid");
    const auth = getAuth();

    const filtered = allEligibilityChecks.filter(c => {
        if (filter === "ELIGIBLE") return c.eligible;
        if (filter === "NOT_ELIGIBLE") return !c.eligible;
        return true;
    });

    if (filtered.length === 0) {
        grid.innerHTML = `<div class="empty-state">No placement drives match the selected eligibility filter.</div>`;
        return;
    }

    grid.innerHTML = filtered.map(c => `
        <div class="card card-hover" style="border-top:3px solid ${c.eligible ? 'var(--success)' : 'var(--danger)'};">
            <div class="flex-between">
                <div class="company-header" style="margin-bottom:0;">
                    <img src="${escapeHtml(c.companyLogoUrl)}" alt="${escapeHtml(c.companyName)}" class="company-logo">
                    <div>
                        <h4>${escapeHtml(c.companyName)}</h4>
                        <div class="text-sm text-muted">${escapeHtml(c.jobRole)} • ${c.packageLpa} LPA</div>
                    </div>
                </div>
                <span class="badge ${statusBadgeClass(c.status)}">${escapeHtml(c.status)}</span>
            </div>

            <div class="meta-list">
                <div class="meta-item"><span>Required CGPA</span><strong>${c.requiredMinCgpa} (Yours: ${c.studentCgpa})</strong></div>
                <div class="meta-item"><span>Branches</span><strong>${escapeHtml(c.requiredBranches)}</strong></div>
                <div class="meta-item"><span>Max Backlogs</span><strong>${c.requiredMaxBacklogs} (Yours: ${c.studentBacklogs})</strong></div>
                <div class="meta-item"><span>Deadline</span><strong>${formatDate(c.applicationDeadline)}</strong></div>
            </div>

            <p class="text-sm" style="color:${c.eligible ? 'var(--success)' : 'var(--danger)'};font-weight:500;">
                ${escapeHtml(c.summaryReason)}
            </p>

            <div class="flex-between mt-1">
                <span class="badge badge-neutral">${escapeHtml(c.driveStatus)}</span>
                ${auth && auth.role === "STUDENT"
                    ? (c.alreadyApplied
                        ? `<span class="badge badge-info">Applied (${escapeHtml(c.applicationStatus)})</span>`
                        : (c.canApply
                            ? `<button class="btn btn-primary btn-sm" onclick="applyFromEligibility(${c.driveId})">Apply Now</button>`
                            : `<span class="text-sm text-light">${c.eligible ? 'Applications Closed' : 'Ineligible'}</span>`))
                    : ""}
            </div>
        </div>
    `).join("");
}

async function applyFromEligibility(driveId) {
    const auth = requireAuth("STUDENT");
    if (!auth) return;
    try {
        await apiRequest("/applications", "POST", { studentId: auth.studentId, driveId });
        showToast("Application submitted!", "success");
        await loadMatrix(auth.studentId);
    } catch (err) {
        showToast(err.message, "error");
    }
}
