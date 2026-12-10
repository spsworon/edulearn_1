/* =========================================================
   EduLearn - Admin pages
   Dashboard, Students CRUD, Instructors CRUD, Courses CRUD, Enrollments
   ========================================================= */

document.addEventListener("DOMContentLoaded", async () => {
    const user = await initLayout();
    if (!user) return;

    const page = document.body.dataset.page;
    if (page === "dashboard") loadAdminDashboard();
    if (page === "students") initUserPage("students");
    if (page === "instructors") initUserPage("instructors");
    if (page === "courses") initAdminCourses();
    if (page === "enrollments") initEnrollments();
});

/* ===================== DASHBOARD ===================== */
async function loadAdminDashboard() {
    try {
        const data = await api("/api/admin/dashboard");
        document.getElementById("statStudents").textContent = data.totalStudents;
        document.getElementById("statInstructors").textContent = data.totalInstructors;
        document.getElementById("statCourses").textContent = data.totalCourses;
        document.getElementById("statEnrollments").textContent = data.totalEnrollments;

        const body = document.getElementById("recentBody");
        if (data.recentEnrollments.length === 0) {
            body.innerHTML = `<tr class="empty-row"><td colspan="5">No enrollments yet.</td></tr>`;
            return;
        }
        body.innerHTML = data.recentEnrollments.map(e => `
            <tr>
                <td class="id-cell">#${e.id}</td>
                <td class="strong">${escapeHtml(e.student.fullName)}</td>
                <td>${escapeHtml(e.course.title)}</td>
                <td class="muted">${escapeHtml(e.course.instructor.fullName)}</td>
                <td class="muted">${formatDate(e.createdAt)}</td>
            </tr>`).join("");
    } catch (e) {
        toast(e.message, "error");
    }
}

/* ===================== STUDENTS / INSTRUCTORS (same code for both) ===================== */
let users = [];
let editingUserId = null;
let courseCountByInstructor = {};

function initUserPage(type) {
    const label = (type === "students") ? "Student" : "Instructor";

    document.getElementById("addBtn").addEventListener("click", () => {
        editingUserId = null;
        document.getElementById("userForm").reset();
        document.getElementById("userModalTitle").textContent = "Add " + label;
        document.getElementById("pwHint").textContent = "At least 6 characters.";
        openModal("userModal");
    });

    document.getElementById("searchBox").addEventListener("input", () => renderUsers(type));

    document.getElementById("userForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const body = {
            fullName: document.getElementById("uName").value.trim(),
            email: document.getElementById("uEmail").value.trim(),
            password: document.getElementById("uPassword").value
        };
        if (!body.fullName || !body.email) {
            showFormError("userModal", "Name and email are required.");
            return;
        }
        if (editingUserId === null && body.password.length < 6) {
            showFormError("userModal", "Password must be at least 6 characters.");
            return;
        }

        const saveBtn = document.getElementById("userSaveBtn");
        saveBtn.disabled = true;
        try {
            if (editingUserId === null) {
                await api("/api/admin/" + type, "POST", body);        // CREATE
                toast(label + " added");
            } else {
                await api("/api/admin/users/" + editingUserId, "PUT", body);  // UPDATE
                toast(label + " updated");
            }
            closeModal("userModal");
            loadUsers(type);
        } catch (e) {
            showFormError("userModal", e.message);
        } finally {
            saveBtn.disabled = false;
        }
    });

    loadUsers(type);
}

async function loadUsers(type) {
    try {
        users = await api("/api/admin/" + type);              // READ
        if (type === "instructors") {
            const courses = await api("/api/courses");
            courseCountByInstructor = {};
            for (const c of courses) {
                const id = c.instructor.id;
                courseCountByInstructor[id] = (courseCountByInstructor[id] || 0) + 1;
            }
        }
        renderUsers(type);
    } catch (e) {
        toast(e.message, "error");
    }
}

function renderUsers(type) {
    const body = document.getElementById("userBody");
    const columns = (type === "instructors") ? 6 : 5;
    const search = document.getElementById("searchBox").value.trim().toLowerCase();

    const list = users.filter(u =>
        u.fullName.toLowerCase().includes(search) || u.email.toLowerCase().includes(search));

    if (list.length === 0) {
        body.innerHTML = `<tr class="empty-row"><td colspan="${columns}">No records found.</td></tr>`;
        return;
    }

    body.innerHTML = list.map(u => `
        <tr>
            <td class="id-cell">#${u.id}</td>
            <td class="strong">${escapeHtml(u.fullName)}</td>
            <td>${escapeHtml(u.email)}</td>
            ${type === "instructors" ? `<td>${courseCountByInstructor[u.id] || 0}</td>` : ""}
            <td class="muted">${formatDate(u.createdAt)}</td>
            <td class="actions">
                <button class="btn btn-primary btn-sm" onclick="editUser(${u.id})">Edit</button>
                <button class="btn btn-danger btn-sm" onclick="deleteUser(${u.id}, '${type}')">Delete</button>
            </td>
        </tr>`).join("");
}

function editUser(id) {
    const user = users.find(u => u.id === id);
    editingUserId = id;
    document.getElementById("userModalTitle").textContent = "Edit " + capitalize(user.role);
    document.getElementById("uName").value = user.fullName;
    document.getElementById("uEmail").value = user.email;
    document.getElementById("uPassword").value = "";
    document.getElementById("pwHint").textContent = "Leave empty to keep the current password.";
    openModal("userModal");
}

async function deleteUser(id, type) {
    const user = users.find(u => u.id === id);
    const extra = (type === "students") ? " Their enrollments will also be removed." : "";
    const ok = await confirmBox("Delete " + capitalize(user.role), `Delete "${user.fullName}"?${extra}`);
    if (!ok) return;
    try {
        await api("/api/admin/users/" + id, "DELETE");        // DELETE
        toast("Deleted " + user.fullName);
        loadUsers(type);
    } catch (e) {
        toast(e.message, "error");
    }
}

/* ===================== COURSES ===================== */
let adminCourses = [];
let editingCourseId = null;

async function initAdminCourses() {
    document.getElementById("addBtn").addEventListener("click", async () => {
        editingCourseId = null;
        document.getElementById("courseForm").reset();
        document.getElementById("courseModalTitle").textContent = "Add Course";
        await fillInstructorSelect(null);
        openModal("courseModal");
    });

    document.getElementById("searchBox").addEventListener("input", renderAdminCourses);

    document.getElementById("courseForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const body = {
            title: document.getElementById("cTitle").value.trim(),
            category: document.getElementById("cCategory").value.trim(),
            description: document.getElementById("cDescription").value.trim(),
            instructorId: Number(document.getElementById("cInstructor").value) || null
        };
        if (!body.title) { showFormError("courseModal", "Course title is required."); return; }
        if (!body.instructorId) { showFormError("courseModal", "Please choose an instructor."); return; }

        const saveBtn = document.getElementById("courseSaveBtn");
        saveBtn.disabled = true;
        try {
            if (editingCourseId === null) {
                await api("/api/courses", "POST", body);
                toast("Course created");
            } else {
                await api("/api/courses/" + editingCourseId, "PUT", body);
                toast("Course updated");
            }
            closeModal("courseModal");
            loadAdminCourses();
        } catch (e) {
            showFormError("courseModal", e.message);
        } finally {
            saveBtn.disabled = false;
        }
    });

    loadAdminCourses();
}

async function fillInstructorSelect(selectedId) {
    const select = document.getElementById("cInstructor");
    const instructors = await api("/api/admin/instructors");
    if (instructors.length === 0) {
        select.innerHTML = `<option value="">No instructors - add one first</option>`;
        return;
    }
    select.innerHTML = `<option value="">-- choose instructor --</option>` +
        instructors.map(i => `<option value="${i.id}" ${i.id === selectedId ? "selected" : ""}>${escapeHtml(i.fullName)}</option>`).join("");
}

async function loadAdminCourses() {
    try {
        adminCourses = await api("/api/courses");
        renderAdminCourses();
    } catch (e) {
        toast(e.message, "error");
    }
}

function renderAdminCourses() {
    const body = document.getElementById("courseBody");
    const search = document.getElementById("searchBox").value.trim().toLowerCase();
    const list = adminCourses.filter(c =>
        c.title.toLowerCase().includes(search) ||
        (c.category || "").toLowerCase().includes(search) ||
        c.instructor.fullName.toLowerCase().includes(search));

    if (list.length === 0) {
        body.innerHTML = `<tr class="empty-row"><td colspan="6">No courses found.</td></tr>`;
        return;
    }
    body.innerHTML = list.map(c => `
        <tr>
            <td class="id-cell">#${c.id}</td>
            <td class="strong">${escapeHtml(c.title)}</td>
            <td>${c.category ? `<span class="badge badge-cat">${escapeHtml(c.category)}</span>` : "-"}</td>
            <td>${escapeHtml(c.instructor.fullName)}</td>
            <td>${c.enrolledCount} enrolled</td>
            <td class="actions">
                <button class="btn btn-primary btn-sm" onclick="editAdminCourse(${c.id})">Edit</button>
                <button class="btn btn-danger btn-sm" onclick="deleteAdminCourse(${c.id})">Delete</button>
            </td>
        </tr>`).join("");
}

async function editAdminCourse(id) {
    const course = adminCourses.find(c => c.id === id);
    editingCourseId = id;
    document.getElementById("courseModalTitle").textContent = "Edit Course";
    document.getElementById("cTitle").value = course.title;
    document.getElementById("cCategory").value = course.category || "";
    document.getElementById("cDescription").value = course.description || "";
    await fillInstructorSelect(course.instructor.id);
    openModal("courseModal");
}

async function deleteAdminCourse(id) {
    const course = adminCourses.find(c => c.id === id);
    const ok = await confirmBox("Delete course", `Delete "${course.title}"? All its enrollments will also be removed.`);
    if (!ok) return;
    try {
        await api("/api/courses/" + id, "DELETE");
        toast("Course deleted");
        loadAdminCourses();
    } catch (e) {
        toast(e.message, "error");
    }
}

/* ===================== ENROLLMENTS ===================== */
let allEnrollments = [];

function initEnrollments() {
    document.getElementById("searchBox").addEventListener("input", renderEnrollments);
    document.getElementById("statusFilter").addEventListener("change", renderEnrollments);
    loadEnrollments();
}

async function loadEnrollments() {
    try {
        allEnrollments = await api("/api/admin/enrollments");
        renderEnrollments();
    } catch (e) {
        toast(e.message, "error");
    }
}

function renderEnrollments() {
    const body = document.getElementById("enrollBody");
    const search = document.getElementById("searchBox").value.trim().toLowerCase();
    const status = document.getElementById("statusFilter").value;

    const list = allEnrollments.filter(e =>
        (status === "" || e.status === status) &&
        (e.student.fullName.toLowerCase().includes(search) || e.course.title.toLowerCase().includes(search)));

    if (list.length === 0) {
        body.innerHTML = `<tr class="empty-row"><td colspan="7">No enrollments found.</td></tr>`;
        return;
    }
    body.innerHTML = list.map(e => `
        <tr>
            <td class="id-cell">#${e.id}</td>
            <td class="strong">${escapeHtml(e.student.fullName)}</td>
            <td>${escapeHtml(e.course.title)}</td>
            <td class="muted">${escapeHtml(e.course.instructor.fullName)}</td>
            <td class="muted">${formatDate(e.createdAt)}</td>
            <td><span class="badge ${e.status === "ACTIVE" ? "badge-active" : "badge-cancelled"}">${capitalize(e.status)}</span></td>
            <td class="actions">
                ${e.status === "ACTIVE" ? `<button class="btn btn-light btn-sm" onclick="cancelEnrollmentAdmin(${e.id})">Cancel</button>` : ""}
                <button class="btn btn-danger btn-sm" onclick="deleteEnrollmentAdmin(${e.id})">Delete</button>
            </td>
        </tr>`).join("");
}

async function cancelEnrollmentAdmin(id) {
    const ok = await confirmBox("Cancel enrollment", "Mark this enrollment as cancelled?", "Cancel enrollment");
    if (!ok) return;
    try {
        await api("/api/enrollments/" + id + "/cancel", "PUT");
        toast("Enrollment cancelled");
        loadEnrollments();
    } catch (e) {
        toast(e.message, "error");
    }
}

async function deleteEnrollmentAdmin(id) {
    const ok = await confirmBox("Delete enrollment", "Remove this enrollment record completely?");
    if (!ok) return;
    try {
        await api("/api/enrollments/" + id, "DELETE");
        toast("Enrollment deleted");
        loadEnrollments();
    } catch (e) {
        toast(e.message, "error");
    }
}
