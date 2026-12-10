package com.edulearn.edulearn.controller;

import com.edulearn.edulearn.dto.CourseRequest;
import com.edulearn.edulearn.entity.Course;
import com.edulearn.edulearn.entity.Role;
import com.edulearn.edulearn.exception.ForbiddenException;
import com.edulearn.edulearn.service.CourseService;
import com.edulearn.edulearn.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * COURSE CRUD
 *   Create : POST   /api/courses        (Admin, Instructor)
 *   Read   : GET    /api/courses        (any logged-in user, optional ?keyword=)
 *            GET    /api/courses/{id}
 *   Update : PUT    /api/courses/{id}   (Admin, or the Instructor who owns it)
 *   Delete : DELETE /api/courses/{id}   (Admin, or the Instructor who owns it)
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    // We depend on the INTERFACE, not on CourseServiceImpl (abstraction)
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // READ - list or search courses
    @GetMapping
    public List<Course> listCourses(@RequestParam(required = false) String keyword, HttpSession session) {
        SessionUtil.requireLogin(session);
        return courseService.searchCourses(keyword);
    }

    // READ - one course
    @GetMapping("/{id}")
    public Course getCourse(@PathVariable Long id, HttpSession session) {
        SessionUtil.requireLogin(session);
        return courseService.getCourseById(id);
    }

    // CREATE
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Course createCourse(@Valid @RequestBody CourseRequest request, HttpSession session) {
        Long userId = SessionUtil.requireRole(session, Role.ADMIN, Role.INSTRUCTOR);

        if (SessionUtil.getRole(session) == Role.INSTRUCTOR) {
            // An instructor always creates the course for himself/herself
            return courseService.createCourse(request, userId);
        }
        // The admin chooses the instructor in the form
        return courseService.createCourse(request, request.getInstructorId());
    }

    // UPDATE
    @PutMapping("/{id}")
    public Course updateCourse(@PathVariable Long id, @Valid @RequestBody CourseRequest request, HttpSession session) {
        Long userId = SessionUtil.requireRole(session, Role.ADMIN, Role.INSTRUCTOR);

        if (SessionUtil.getRole(session) == Role.INSTRUCTOR) {
            checkOwner(id, userId);
            request.setInstructorId(null); // an instructor cannot move the course to someone else
        }
        return courseService.updateCourse(id, request);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public Map<String, String> deleteCourse(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.requireRole(session, Role.ADMIN, Role.INSTRUCTOR);

        if (SessionUtil.getRole(session) == Role.INSTRUCTOR) {
            checkOwner(id, userId);
        }
        courseService.deleteCourse(id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Course deleted");
        return response;
    }

    // An instructor may only change his/her OWN courses
    private void checkOwner(Long courseId, Long instructorId) {
        Course course = courseService.getCourseById(courseId);
        if (!course.getInstructor().getId().equals(instructorId)) {
            throw new ForbiddenException("You can only change your own courses");
        }
    }
}
