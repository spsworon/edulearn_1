/* =========================================================
   EduLearn - Student pages
   Dashboard, Browse/Search courses, Course details, My Courses
   ========================================================= */

document.addEventListener("DOMContentLoaded", async () => {
    const user = await initLayout();
    if (!user) return;

    const page = document.body.dataset.page;
    const isDetailsPage = window.location.pathname.endsWith("course.html");

    if (isDetailsPage) loadCourseDetails();
    else if (page === "dashboard") loadStudentDashboard();
    else if (page === "browse") initBrowse();
    else if (page === "my-courses") loadMyEnrollments();
});

// Map courseId -> enrollmentId for the courses this student is in
let myEnrollmentByCourse = {};

async function loadMyEnrollmentMap() {
    const enrollments = await api("/api/student/my-courses");
    myEnrollmentByCourse = {};
    for (const e of enrollments) {
        myEnrollmentByCourse[e.course.id] = e.id;
    }
    return enrollments;
}

/* Builds one course card. "mode" decides which buttons are shown. */
function courseCard(course, mode, enrollmentId) {
    let buttons = `<a class="btn btn-outline btn-sm" href="course.html?id=${course.id}">View Details</a>`;

    if (mode === "browse") {
        buttons += myEnrollmentByCourse[course.id]
            ? `<span class="enrolled-tag">Enrolled &#10003;</span>`
            : `<button class="btn btn-accent btn-sm" onclick="enroll(${course.id})">Enroll</button>`;
    }
    if (mode === "mine") {
        buttons += `<button class="btn btn-light btn-sm" onclick="cancelEnrollment(${enrollmentId})">Cancel</button>`;
    }

    return `
        <div class="course-card">
            <div class="banner ${colorClass(course.id)}">${courseInitials(course.title)}</div>
            <div class="body">
                <h3>${escapeHtml(course.title)}</h3>
                <div class="meta">Instructor: ${escapeHtml(course.instructor.fullName)}</div>
                ${mode !== "dashboard" ? `<div class="desc">${escapeHtml(course.description || "")}</div>` : ""}
                <div class="card-actions">${buttons}</div>
            </div>
        </div>`;
}

/* ===================== DASHBOARD ===================== */
async function loadStudentDashboard() {
    try {
        const data = await api("/api/student/dashboard");
        document.getElementById("statEnrolled").textContent = data.enrolledCourses;
        document.getElementById("statAvailable").textContent = data.availableCourses;

        const grid = document.getElementById("courseGrid");
        if (data.enrollments.length === 0) {
            grid.outerHTML = `<div class="empty-state">You are not enrolled in any course yet.<br>
                <a class="btn btn-primary" href="browse.html">Browse Courses</a></div>`;
            return;
        }
        grid.innerHTML = data.enrollments.map(e => courseCard(e.course, "dashboard")).join("");
    } catch (e) {
        toast(e.message, "error");
    }
}

/* ===================== BROWSE + SEARCH ===================== */
function initBrowse() {
    document.getElementById("searchForm").addEventListener("submit", (event) => {
        event.preventDefault();
        loadBrowse();
    });
    loadBrowse();
}

async function loadBrowse() {
    const keyword = document.getElementById("searchBox").value.trim();
    const grid = document.getElementById("courseGrid");
    try {
        await loadMyEnrollmentMap();
        const courses = await api("/api/courses?keyword=" + encodeURIComponent(keyword));
        if (courses.length === 0) {
            grid.innerHTML = `<p class="loading">No courses found${keyword ? ` for "${escapeHtml(keyword)}"` : ""}.</p>`;
            return;
        }
        grid.innerHTML = courses.map(c => courseCard(c, "browse")).join("");
    } catch (e) {
        toast(e.message, "error");
    }
}

async function enroll(courseId) {
    try {
        await api("/api/enrollments", "POST", { courseId: courseId });
        toast("Enrolled successfully!");
        if (window.location.pathname.endsWith("course.html")) loadCourseDetails();
        else loadBrowse();
    } catch (e) {
        toast(e.message, "error");
    }
}

/* ===================== MY COURSES ===================== */
async function loadMyEnrollments() {
    const grid = document.getElementById("courseGrid");
    try {
        const enrollments = await loadMyEnrollmentMap();
        if (enrollments.length === 0) {
            grid.outerHTML = `<div class="empty-state" id="courseGrid">You have no enrolled courses.<br>
                <a class="btn btn-primary" href="browse.html">Browse Courses</a></div>`;
            return;
        }
        grid.innerHTML = enrollments.map(e => courseCard(e.course, "mine", e.id)).join("");
    } catch (e) {
        toast(e.message, "error");
    }
}

async function cancelEnrollment(enrollmentId) {
    const ok = await confirmBox("Cancel enrollment", "Do you want to leave this course? You can enroll again later.", "Cancel enrollment");
    if (!ok) return;
    try {
        await api("/api/enrollments/" + enrollmentId + "/cancel", "PUT");
        toast("Enrollment cancelled");
        if (window.location.pathname.endsWith("course.html")) loadCourseDetails();
        else loadMyEnrollments();
    } catch (e) {
        toast(e.message, "error");
    }
}

/* ===================== COURSE DETAILS ===================== */
async function loadCourseDetails() {
    const id = new URLSearchParams(window.location.search).get("id");
    const card = document.getElementById("detailsCard");
    if (!id) {
        card.innerHTML = `<p class="loading" style="padding:24px">No course selected.</p>`;
        return;
    }

    try {
        const enrollments = await loadMyEnrollmentMap();
        const course = await api("/api/courses/" + id);
        const enrollmentId = myEnrollmentByCourse[course.id];

        const actionButton = enrollmentId
            ? `<button class="btn btn-light" onclick="cancelEnrollment(${enrollmentId})">Cancel Enrollment</button>`
            : `<button class="btn btn-accent" onclick="enroll(${course.id})">Enroll Now</button>`;

        card.innerHTML = `
            <div class="details-hero">
                <h2>${escapeHtml(course.title)}</h2>
                <div class="by">${escapeHtml(course.instructor.fullName)}</div>
            </div>
            <div class="details-body">
                <h3>About this course</h3>
                <p>${escapeHtml(course.description || "No description yet.")}</p>
                <div class="info-row">
                    <div><div class="k">Instructor</div><div class="v">${escapeHtml(course.instructor.fullName)}</div></div>
                    <div><div class="k">Category</div><div class="v">${escapeHtml(course.category || "-")}</div></div>
                    <div><div class="k">Students enrolled</div><div class="v">${course.enrolledCount}</div></div>
                    <div><div class="k">Status</div><div class="v">${enrollmentId ? "You are enrolled" : "Not enrolled"}</div></div>
                </div>
                <div class="details-actions">
                    ${actionButton}
                    <a class="btn btn-outline" href="browse.html">Back to Courses</a>
                </div>
            </div>`;

        const side = document.getElementById("sideList");
        side.innerHTML = enrollments.length === 0
            ? `<p class="loading">No enrolled courses yet.</p>`
            : enrollments.map(e => `
                <a class="mini-item" href="course.html?id=${e.course.id}" style="color:inherit">
                    <span class="circle ${colorClass(e.course.id)}">&#10003;</span>
                    <span><span class="t">${escapeHtml(e.course.title)}</span><br>
                    <span class="s">${escapeHtml(e.course.instructor.fullName)}</span></span>
                </a>`).join("");
    } catch (e) {
        card.innerHTML = `<p class="loading" style="padding:24px">${escapeHtml(e.message)}</p>`;
    }
}
