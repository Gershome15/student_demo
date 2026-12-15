package com.example.demo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
@RestController
@RequestMapping("/api")
public class CourseController {

    private static final List<Course> courseDatabase = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(3);

    // in-memory "database" of enrollments
    private static final List<EnrollmentRequest> enrollmentDatabase = new CopyOnWriteArrayList<>();

    static {
        courseDatabase.add(new Course(1L, "CSIS3275", "Software Engineering"));
        courseDatabase.add(new Course(2L, "CSIS2200", "Database Systems"));
        courseDatabase.add(new Course(3L, "CSIS1100", "Introduction to Programming"));
    }

    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getAllCourses() {
        if (courseDatabase.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(courseDatabase);
    }

    @PostMapping("/courses")
    public ResponseEntity<Course> addCourse(@RequestBody Course newCourse) {
        if (newCourse.getCode() == null || newCourse.getCode().isBlank()
                || newCourse.getTitle() == null || newCourse.getTitle().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        newCourse.setId(idGenerator.incrementAndGet());
        newCourse.setCode(newCourse.getCode().trim());
        newCourse.setTitle(newCourse.getTitle().trim());
        courseDatabase.add(newCourse);
        return ResponseEntity.status(HttpStatus.CREATED).body(newCourse);
    }

    // ---------- Enrollment ----------

    @PostMapping("/enrollments")
    public ResponseEntity<?> enrollCourse(@RequestBody EnrollmentRequest request) {
        // 1. studentId and courseId must be provided
        if (request.getStudentId() == null || request.getStudentId().isBlank()
                || request.getCourseId() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Student ID and Course ID are required."));
        }

        // 2. the course must exist
        if (findCourse(request.getCourseId()) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Course not found."));
        }

        synchronized (enrollmentDatabase) {
            // 3. no duplicate enrollment
            for (EnrollmentRequest e : enrollmentDatabase) {
                if (e.getStudentId().equals(request.getStudentId())
                        && e.getCourseId().equals(request.getCourseId())) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body(Map.of("message", "Already enrolled in this course."));
                }
            }
            // 4. store it in memory
            enrollmentDatabase.add(request);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(request);
    }

    @GetMapping("/enrollments")
    public ResponseEntity<?> getEnrolledCourses(@RequestParam("studentId") String studentId) {
        List<Map<String, Object>> result = new ArrayList<>();

        for (EnrollmentRequest e : enrollmentDatabase) {
            if (e.getStudentId().equals(studentId)) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("studentId", e.getStudentId());
                item.put("courseId", e.getCourseId());

                Course course = findCourse(e.getCourseId());
                if (course != null) {
                    item.put("courseCode", course.getCode());
                    item.put("courseTitle", course.getCode() + " - " + course.getTitle());
                }
                result.add(item);
            }
        }
        return ResponseEntity.ok(result);
    }

    private Course findCourse(Long id) {
        for (Course c : courseDatabase) {
            if (id.equals(c.getId())) {
                return c;
            }
        }
        return null;
    }
}