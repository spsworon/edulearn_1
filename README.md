# EduLearn – E-Learning Management System

A role-based e-learning web application with **three logins and three dashboards** (Admin, Instructor, Student).
Built for the CSE222 Object-Oriented Programming Lab.

| Layer     | Technology |
|-----------|------------|
| Backend   | Java 21, Spring Boot 3.5.0, Spring Data JPA (Hibernate), Maven |
| Database  | MySQL 8 |
| Frontend  | HTML, CSS, JavaScript (calls the backend through a REST API using `fetch`) |
| Passwords | BCrypt hashing (`spring-security-crypto`) |

---

## 1. How to run (Windows 11 + VS Code)

### What you need
1. **JDK 21** – check with `java -version`
2. **Maven** – check with `mvn -v` (or use the Maven panel in VS Code)
3. **MySQL 8 Server** running on port 3306 (MySQL Workbench is optional, for viewing data)
4. VS Code with the **Extension Pack for Java** and **Spring Boot Extension Pack**

### Steps
1. Unzip the project and open the `edulearn` folder in VS Code.
2. Open `src/main/resources/application.properties` and put **your MySQL username and password**:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=root
   ```
   You do **not** need to create the database or tables. On the first run Spring Boot creates the
   database `edulearn_db`, the 3 tables, and demo data automatically.
3. Start the app, either:
   - In VS Code: open `EduLearnApplication.java` and click **Run**, or
   - In a terminal inside the `edulearn` folder: `mvn spring-boot:run`
4. Wait for `Started EduLearnApplication` and `EduLearn: demo data created.` in the console.
5. Open **http://localhost:8080** in your browser.

### Demo accounts
| Role | Email | Password |
|------|-------|----------|
| Admin | admin@edulearn.com | admin123 |
| Instructor | instructor1@edulearn.com (also instructor2, instructor3) | instructor123 |
| Student | student1@edulearn.com (also student2 … student6) | student123 |

On the login page, choose **Admin / Instructor / Student** first, then enter the email and password.
New students can also sign up with **"Create an account"**.

> **Start again with fresh demo data:** in MySQL run `DROP DATABASE edulearn_db;` and restart the app.

### Common problems
| Problem | Fix |
|---------|-----|
| `Access denied for user 'root'` | Wrong MySQL password in `application.properties`. |
| `Communications link failure` | MySQL server is not running. Start the "MySQL80" service (Windows Services). |
| `Port 8080 was already in use` | Close the other program, or add `server.port=8081` to `application.properties` and open http://localhost:8081. |
| Page says "Cannot reach the server" | The Spring Boot app is not running. Always open pages through http://localhost:8080, not by double-clicking the HTML file. |

---

## 2. Features

**Admin** – Dashboard (totals + recent enrollments) · Student CRUD · Instructor CRUD · Course CRUD (choose / change instructor) · View all enrollments, cancel or delete them · Search on every list

**Instructor** – Dashboard (my courses + enrolled students) · Create / view / update / delete **own** courses only · View enrolled students (filter by course)

**Student** – Sign up · Dashboard (enrolled + available courses) · Browse and search courses · Course details · Enroll · My Courses · Cancel enrollment (can enroll again later)

**Security rules** – Passwords stored as BCrypt hashes and never sent to the browser · The role chosen on the login page must match the account · Every API checks the logged-in role (401 = not logged in, 403 = wrong role) · An instructor cannot edit another instructor's course · A student cannot cancel someone else's enrollment · Admin accounts cannot be deleted · An instructor who still has courses cannot be deleted.

---

## 3. Project structure

```
edulearn/
├── pom.xml                                  Maven dependencies
├── database/edulearn_db.sql                 Table structure (for report / Workbench, optional)
├── screenshots/                             Real screenshots of the running app
└── src/main/
    ├── java/com/edulearn/edulearn/
    │   ├── EduLearnApplication.java         main() – starts the app
    │   ├── entity/                          Data classes (tables)
    │   │   ├── BaseEntity.java              abstract parent: id, createdAt, getSummary()
    │   │   ├── User.java                    extends BaseEntity
    │   │   ├── Course.java                  extends BaseEntity
    │   │   ├── Enrollment.java              extends BaseEntity
    │   │   ├── Role.java                    ADMIN / INSTRUCTOR / STUDENT
    │   │   └── EnrollmentStatus.java        ACTIVE / CANCELLED
    │   ├── repository/                      Database access (Spring Data JPA interfaces)
    │   │   ├── UserRepository.java
    │   │   ├── CourseRepository.java
    │   │   └── EnrollmentRepository.java
    │   ├── service/                         Interfaces = WHAT can be done (abstraction)
    │   │   ├── AuthService.java
    │   │   ├── UserService.java
    │   │   ├── CourseService.java
    │   │   ├── EnrollmentService.java
    │   │   └── impl/                        Classes = HOW it is done (polymorphism)
    │   │       ├── AuthServiceImpl.java
    │   │       ├── UserServiceImpl.java
    │   │       ├── CourseServiceImpl.java
    │   │       └── EnrollmentServiceImpl.java
    │   ├── controller/                      REST API (receives requests from the website)
    │   │   ├── AuthController.java          login / logout / register / me
    │   │   ├── AdminController.java         dashboard, students, instructors, enrollments
    │   │   ├── CourseController.java        course CRUD
    │   │   ├── InstructorController.java    instructor dashboard, my courses, my students
    │   │   ├── StudentController.java       student dashboard, my courses
    │   │   └── EnrollmentController.java    enroll, cancel, delete
    │   ├── dto/                             Form data: LoginRequest, RegisterRequest,
    │   │                                    UserUpdateRequest, CourseRequest, EnrollRequest
    │   ├── exception/                       ApiException + 4 children, GlobalExceptionHandler
    │   ├── config/                          PasswordConfig (BCrypt), WebConfig (CORS), DataSeeder
    │   └── util/SessionUtil.java            login session + role checks
    └── resources/
        ├── application.properties           MySQL connection settings
        └── static/                          FRONTEND (served by Spring Boot)
            ├── index.html                   Login page (Admin / Instructor / Student)
            ├── register.html                Student sign-up
            ├── css/style.css
            ├── js/api.js                    fetch() helper, sidebar, popups, messages
            ├── js/admin.js  js/instructor.js  js/student.js
            ├── admin/        dashboard, students, instructors, courses, enrollments
            ├── instructor/   dashboard, courses, students
            └── student/      dashboard, browse, course (details), my-courses
```

**Request flow:** Browser (HTML + JS `fetch`) → **Controller** → **Service** (interface → Impl) → **Repository** → MySQL

---

## 4. Where the 4 OOP pillars are (for the presentation)

| Pillar | Where to show it | What to say |
|--------|------------------|-------------|
| **Encapsulation** | `entity/User.java` | All fields are `private`; access only through getters/setters. `setEmail()` trims and lower-cases the email, and the password field has `@JsonIgnore` so it is never sent to the browser. |
| **Inheritance** | `entity/BaseEntity.java` → `User`, `Course`, `Enrollment` (`extends BaseEntity`) | The parent holds `id` and `createdAt` (and `onCreate()`), so the 3 children do not repeat them. Also `ResourceNotFoundException`, `BadRequestException`, … `extends ApiException`. |
| **Abstraction** | `service/CourseService.java` (interface) and `BaseEntity` (abstract class with `abstract getSummary()`) | Interfaces declare *what* can be done; the controllers only know the interface. |
| **Polymorphism** | `service/impl/CourseServiceImpl.java` (`implements CourseService`, `@Override`) | **Overriding:** each Impl gives the real body; `User`, `Course`, `Enrollment` each override `getSummary()`; each exception overrides `getStatus()` and `GlobalExceptionHandler` just calls `ex.getStatus()`. **Overloading:** `CourseService.createCourse(Course)` and `createCourse(CourseRequest, Long)`; `User` has two constructors. |

**Other Java concepts used:** constructors (`User`, `Course`, `Enrollment`) · collections (`List`, `ArrayList`, `HashMap`) in services/controllers · exception handling (`GlobalExceptionHandler`) · input validation (`@NotBlank`, `@Email`, `@Size` in `RegisterRequest`, `CourseRequest`) · enums (`Role`, `EnrollmentStatus`) · varargs (`SessionUtil.requireRole(session, Role... roles)`).

### Slide → code mapping
| Slide | Real code |
|-------|-----------|
| Course CRUD (slide 9) | `CourseController.createCourse() / listCourses() / updateCourse() / deleteCourse()` → `CourseService.createCourse() / getAllCourses()` (via `searchCourses`) `/ updateCourse() / deleteCourse()` |
| User management (slide 10) | `AdminController.createStudent(), getAllStudents(), createInstructor(), getAllInstructors(), updateUser(), deleteUser()` → `UserService` |
| Enrollment (slide 10, 13) | `EnrollmentController.enrollStudent()` → `EnrollmentServiceImpl.enrollStudent(studentId, courseId)` |
| Working flow (slide 13) | `AuthController.login()` → `AdminController.dashboard()`, `InstructorController.dashboard()`, `StudentController.dashboard()` |

---

## 5. REST API

| Method | URL | Who | Purpose |
|--------|-----|-----|---------|
| POST | `/api/auth/login` | everyone | `{email, password, role}` |
| POST | `/api/auth/register` | everyone | Student sign-up `{fullName, email, password}` |
| POST | `/api/auth/logout` | logged in | Log out |
| GET | `/api/auth/me` | logged in | Current user |
| GET | `/api/admin/dashboard` | Admin | Totals + recent enrollments |
| GET / POST | `/api/admin/students` | Admin | List / create students |
| GET / POST | `/api/admin/instructors` | Admin | List / create instructors |
| GET / PUT / DELETE | `/api/admin/users/{id}` | Admin | Read / update / delete a user |
| GET | `/api/admin/enrollments` | Admin | All enrollments |
| GET | `/api/courses?keyword=` | logged in | List / search courses |
| GET | `/api/courses/{id}` | logged in | Course details |
| POST | `/api/courses` | Admin, Instructor | Create course (admin sends `instructorId`) |
| PUT / DELETE | `/api/courses/{id}` | Admin, owner Instructor | Update / delete course |
| GET | `/api/instructor/dashboard` | Instructor | My totals + my courses |
| GET | `/api/instructor/courses` | Instructor | My courses |
| GET | `/api/instructor/students?courseId=` | Instructor | Students in my courses |
| GET | `/api/student/dashboard` | Student | My totals + enrolled courses |
| GET | `/api/student/my-courses` | Student | My active enrollments |
| POST | `/api/enrollments` | Student | Enroll `{courseId}` |
| PUT | `/api/enrollments/{id}/cancel` | Student (own), Admin | Cancel enrollment |
| DELETE | `/api/enrollments/{id}` | Admin | Delete enrollment record |

Errors always come back as JSON: `{ "status": 404, "message": "Course not found" }`.

---

## 6. Notes for the report
- The report mentions Thymeleaf; this project uses plain **HTML/CSS/JS + REST API** instead (as requested), so Thymeleaf is not a dependency.
- The `screenshots/` folder contains genuine screenshots of the running application that can be used in Section 3.2.
- Tested: 69 automated API checks (all roles, every CRUD operation, validation and permission rules) and a full browser walk-through of all three roles, with no JavaScript errors.
