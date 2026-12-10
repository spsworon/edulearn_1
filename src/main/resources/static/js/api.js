/* =========================================================
   EduLearn - shared JavaScript used by every page
   - api()        : calls the Spring Boot REST API
   - initLayout() : checks login, draws the sidebar + top bar
   - helpers      : toast messages, modal, confirm box, etc.
   ========================================================= */

// If the page is served by Spring Boot (port 8080) we use the same address.
// If it is opened with VS Code Live Server (port 5500) we call port 8080.
const API_BASE = (window.location.port === "5500") ? "http://localhost:8080" : "";

// Pages inside /admin, /instructor, /student set data-root="../" on <body>
const ROOT = document.body.dataset.root || "";

const DASHBOARDS = {
    ADMIN: "admin/dashboard.html",
    INSTRUCTOR: "instructor/dashboard.html",
    STUDENT: "student/dashboard.html"
};

/* ---------------- API call helper ---------------- */
async function api(path, method = "GET", body = null) {
    const options = {
        method: method,
        credentials: "include",            // send the login cookie
        headers: { "Content-Type": "application/json" }
    };
    if (body !== null) {
        options.body = JSON.stringify(body);
    }

    let response;
    try {
        response = await fetch(API_BASE + path, options);
    } catch (e) {
        throw new Error("Cannot reach the server. Is the Spring Boot application running?");
    }

    let data = null;
    const text = await response.text();
    if (text) {
        try { data = JSON.parse(text); } catch (e) { data = null; }
    }

    if (!response.ok) {
        // Not logged in any more -> back to the login page
        if (response.status === 401 && document.body.dataset.role) {
            window.location.href = ROOT + "index.html";
        }
        const message = (data && data.message) ? data.message : "Request failed (" + response.status + ")";
        throw new Error(message);
    }
    return data;
}

/* ---------------- Layout: sidebar + top bar ---------------- */
const MENUS = {
    ADMIN: {
        label: "ADMIN PANEL",
        items: [
            { key: "dashboard", text: "Dashboard", href: "admin/dashboard.html" },
            { key: "students", text: "Students", href: "admin/students.html" },
            { key: "instructors", text: "Instructors", href: "admin/instructors.html" },
            { key: "courses", text: "Courses", href: "admin/courses.html" },
            { key: "enrollments", text: "Enrollments", href: "admin/enrollments.html" }
        ]
    },
    INSTRUCTOR: {
        label: "INSTRUCTOR PANEL",
        items: [
            { key: "dashboard", text: "Dashboard", href: "instructor/dashboard.html" },
            { key: "courses", text: "My Courses", href: "instructor/courses.html" },
            { key: "create", text: "Create Course", href: "instructor/courses.html?create=1" },
            { key: "students", text: "Enrolled Students", href: "instructor/students.html" }
        ]
    },
    STUDENT: {
        label: "STUDENT PORTAL",
        items: [
            { key: "dashboard", text: "Dashboard", href: "student/dashboard.html" },
            { key: "browse", text: "Browse Courses", href: "student/browse.html" },
            { key: "my-courses", text: "My Courses", href: "student/my-courses.html" }
        ]
    }
};

let currentUser = null;

/**
 * Called at the top of every protected page.
 * 1. asks the server who is logged in
 * 2. sends the user away if the role is wrong
 * 3. draws the sidebar and the user name in the top bar
 */
async function initLayout() {
    const requiredRole = document.body.dataset.role;
    const activePage = document.body.dataset.page;

    try {
        currentUser = await api("/api/auth/me");
    } catch (e) {
        window.location.href = ROOT + "index.html";
        return null;
    }

    if (currentUser.role !== requiredRole) {
        window.location.href = ROOT + DASHBOARDS[currentUser.role];
        return null;
    }

    const menu = MENUS[requiredRole];
    let links = "";
    for (const item of menu.items) {
        const active = (item.key === activePage) ? "active" : "";
        links += `<li><a class="${active}" href="${ROOT + item.href}">${item.text}</a></li>`;
    }

    document.getElementById("sidebar").innerHTML = `
        <div class="logo"><span class="logo-mark">E</span> EduLearn</div>
        <div class="panel-label">${menu.label}</div>
        <ul class="nav">${links}</ul>
        <button class="logout" id="logoutBtn">Logout</button>`;

    document.getElementById("userChip").innerHTML = `
        <span class="avatar">${escapeHtml(currentUser.fullName.charAt(0).toUpperCase())}</span>
        <span>${escapeHtml(currentUser.fullName)}
            <span class="role-tag">${capitalize(currentUser.role)}</span></span>`;

    document.getElementById("logoutBtn").addEventListener("click", logout);
    return currentUser;
}

async function logout() {
    try { await api("/api/auth/logout", "POST"); } catch (e) { /* ignore */ }
    window.location.href = ROOT + "index.html";
}

/* ---------------- Small helpers ---------------- */

// Prevents HTML injection when we put user text into the page
function escapeHtml(value) {
    if (value === null || value === undefined) return "";
    return String(value)
        .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;").replace(/'/g, "&#39;");
}

function capitalize(text) {
    return text.charAt(0) + text.slice(1).toLowerCase();
}

// "Introduction to Java" -> "IJ", "Object-Oriented Programming" -> "OOP"
function courseInitials(title) {
    const words = title.replace(/-/g, " ").split(/\s+/)
        .filter(w => w.length > 0 && !["to", "of", "and", "the", "in", "for", "a", "an"].includes(w.toLowerCase()));
    let initials = words.map(w => w.charAt(0).toUpperCase()).join("");
    return initials.substring(0, 3) || "C";
}

// Gives each course a fixed banner colour (bg-0 ... bg-5)
function colorClass(id) {
    return "bg-" + (id % 6);
}

function formatDate(value) {
    if (!value) return "-";
    const d = new Date(value);
    return d.toLocaleDateString("en-GB", { day: "2-digit", month: "short", year: "numeric" });
}

/* ---------------- Toast messages ---------------- */
function toast(message, type = "success") {
    let wrap = document.querySelector(".toast-wrap");
    if (!wrap) {
        wrap = document.createElement("div");
        wrap.className = "toast-wrap";
        document.body.appendChild(wrap);
    }
    const el = document.createElement("div");
    el.className = "toast" + (type === "error" ? " error" : "");
    el.textContent = message;
    wrap.appendChild(el);
    setTimeout(() => el.remove(), 3500);
}

/* ---------------- Modal (popup form) ---------------- */
function openModal(id) {
    const modal = document.getElementById(id);
    modal.classList.add("show");
    const error = modal.querySelector(".form-error");
    if (error) error.classList.remove("show");
}

function closeModal(id) {
    document.getElementById(id).classList.remove("show");
}

function showFormError(modalOrFormId, message) {
    const el = document.getElementById(modalOrFormId).querySelector(".form-error");
    el.textContent = message;
    el.classList.add("show");
}

// Close a modal when clicking the dark background or any [data-close] button
document.addEventListener("click", (event) => {
    if (event.target.classList.contains("modal-backdrop")) {
        event.target.classList.remove("show");
    }
    const closeBtn = event.target.closest("[data-close]");
    if (closeBtn) {
        closeModal(closeBtn.dataset.close);
    }
});

/* ---------------- Confirm box (instead of window.confirm) ---------------- */
function confirmBox(title, message, okText = "Delete") {
    return new Promise((resolve) => {
        let modal = document.getElementById("confirmModal");
        if (!modal) {
            modal = document.createElement("div");
            modal.id = "confirmModal";
            modal.className = "modal-backdrop";
            modal.innerHTML = `
                <div class="modal" style="max-width:420px">
                    <div class="modal-head"><h3 id="confirmTitle"></h3></div>
                    <div class="modal-body"><p class="confirm-text" id="confirmText"></p></div>
                    <div class="modal-foot">
                        <button class="btn btn-light" id="confirmCancel">Cancel</button>
                        <button class="btn btn-danger" id="confirmOk"></button>
                    </div>
                </div>`;
            document.body.appendChild(modal);
        }
        document.getElementById("confirmTitle").textContent = title;
        document.getElementById("confirmText").textContent = message;
        document.getElementById("confirmOk").textContent = okText;
        modal.classList.add("show");

        const finish = (answer) => {
            modal.classList.remove("show");
            resolve(answer);
        };
        document.getElementById("confirmOk").onclick = () => finish(true);
        document.getElementById("confirmCancel").onclick = () => finish(false);
    });
}
