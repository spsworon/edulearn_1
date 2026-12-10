/* =========================================================
   EduLearn - Instructor pages
   Dashboard, My Courses (create / edit / delete), Enrolled Students
   ========================================================= */

document.addEventListener("DOMContentLoaded", async () => {
    const user = await initLayout();
    if (!user) return;

    const page = document.body.dataset.page;
    if (page === "dashboard" || page === "courses") initCoursePage(page);
    if (page === "students") initStudentsPage();
});

/* ===================== DASHBOARD + MY COURSES ===================== */
let myCourses = [];
let editingId = null;

function initCoursePage(page) {
    document.getElementById("addBtn").addEventListener("click", openCreateForm);

    const searchBox = document.getElementById("searchBox");
    if (searchBox) searchBox.addEventListener("input", renderMyCourses);

    document.getElementById("courseForm").addEventListener("submit", saveCourse);

    loadMyCourses(page).then(() => {
        // Sidebar "Create Course" link opens the form directly
        if (new URLSearchParams(window.location.search).get("create") === "1") {
            openCreateForm();
            highlightCreateLink();
        }
    });
}

function highlightCreateLink() {
    document.querySelectorAll(".nav a").forEach(a => a.classList.remove("active"));
    const link = [...document.querySelectorAll(".nav a")].find(a => a.textContent === "Create Course");
    if (link) link.classList.add("active");
}

function openCreateForm() {
    editingId = null;
    document.getElementById("courseForm").reset();
    document.getElementById("courseModalTitle").textContent = "Create Course";
    openModal("courseModal");
}

async function loadMyCourses(page) {
    try {
        if (page === "dashboard") {
            const data = await api("/api/instructor/dashboard");
            document.getElementById("statCourses").textContent = data.totalCourses;
            document.getElementById("statStudents").textContent = data.totalEnrolledStudents;
            myCourses = data.courses;
        } else {
            myCourses = await api("/api/instructor/courses");
        }
        renderMyCourses();
    } catch (e) {
        toast(e.message, "error");
    }
}

function renderMyCourses() {
    const body = document.getElementById("courseBody");
    const searchBox = document.getElementById("searchBox");
    const search = searchBox ? searchBox.value.trim().toLowerCase() : "";
    const list = myCourses.filter(c =>
        c.title.toLowerCase().includes(search) || (c.category || "").toLowerCase().includes(search));

    if (list.length === 0) {
        body.innerHTML = `<tr class="empty-row"><td colspan="5">
            ${myCourses.length === 0 ? "You have not created any courses yet. Click \"+ Create Course\" to add one." : "No courses match your search."}
        </td></tr>`;
        return;
    }
    body.innerHTML = list.map(c => `
        <tr>
            <td class="id-cell">#${c.id}</td>
            <td class="strong">${escapeHtml(c.title)}</td>
            <td>${c.category ? `<span class="badge badge-cat">${escapeHtml(c.category)}</span>` : "-"}</td>
            <td><a href="students.html?courseId=${c.id}">${c.enrolledCount} enrolled</a></td>
            <td class="actions">
                <button class="btn btn-primary btn-sm" onclick="editCourse(${c.id})">Edit</button>
                <button class="btn btn-danger btn-sm" onclick="deleteCourse(${c.id})">Delete</button>
            </td>
        </tr>`).join("");
}

function editCourse(id) {
    const course = myCourses.find(c => c.id === id);
    editingId = id;
    document.getElementById("courseModalTitle").textContent = "Edit Course";
    document.getElementById("cTitle").value = course.title;
    document.getElementById("cCategory").value = course.category || "";
    document.getElementById("cDescription").value = course.description || "";
    openModal("courseModal");
}

async function saveCourse(event) {
    event.preventDefault();
    const body = {
        title: document.getElementById("cTitle").value.trim(),
        category: document.getElementById("cCategory").value.trim(),
        description: document.getElementById("cDescription").value.trim()
    };
    if (!body.title) {
        showFormError("courseModal", "Course title is required.");
        return;
    }

    const saveBtn = document.getElementById("courseSaveBtn");
    saveBtn.disabled = true;
    try {
        if (editingId === null) {
            await api("/api/courses", "POST", body);                 // CREATE
            toast("Course created");
        } else {
            await api("/api/courses/" + editingId, "PUT", body);     // UPDATE
            toast("Course updated");
        }
        closeModal("courseModal");
        loadMyCourses(document.body.dataset.page);
    } catch (e) {
        showFormError("courseModal", e.message);
    } finally {
        saveBtn.disabled = false;
    }
}

async function deleteCourse(id) {
    const course = myCourses.find(c => c.id === id);
    const ok = await confirmBox("Delete course",
        `Delete "${course.title}"? ${course.enrolledCount} enrolled student(s) will lose this course.`);
    if (!ok) return;
    try {
        await api("/api/courses/" + id, "DELETE");                    // DELETE
        toast("Course deleted");
        loadMyCourses(document.body.dataset.page);
    } catch (e) {
        toast(e.message, "error");
    }
}

/* ===================== ENROLLED STUDENTS ===================== */
async function initStudentsPage() {
    const filter = document.getElementById("courseFilter");
    const selected = new URLSearchParams(window.location.search).get("courseId") || "";

    try {
        const courses = await api("/api/instructor/courses");
        filter.innerHTML = `<option value="">All my courses</option>` +
            courses.map(c => `<option value="${c.id}">${escapeHtml(c.title)}</option>`).join("");
        filter.value = selected;
    } catch (e) {
        toast(e.message, "error");
    }

    filter.addEventListener("change", loadEnrolledStudents);
    loadEnrolledStudents();
}

async function loadEnrolledStudents() {
    const courseId = document.getElementById("courseFilter").value;
    const body = document.getElementById("studentBody");
    try {
        const url = "/api/instructor/students" + (courseId ? "?courseId=" + courseId : "");
        const list = await api(url);
        document.getElementById("countText").textContent = list.length + " student enrollment(s)";

        if (list.length === 0) {
            body.innerHTML = `<tr class="empty-row"><td colspan="5">No students enrolled yet.</td></tr>`;
            return;
        }
        body.innerHTML = list.map(e => `
            <tr>
                <td class="id-cell">#${e.id}</td>
                <td class="strong">${escapeHtml(e.student.fullName)}</td>
                <td>${escapeHtml(e.student.email)}</td>
                <td>${escapeHtml(e.course.title)}</td>
                <td class="muted">${formatDate(e.createdAt)}</td>
            </tr>`).join("");
    } catch (e) {
        toast(e.message, "error");
    }
}
