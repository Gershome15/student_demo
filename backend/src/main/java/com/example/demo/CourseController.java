package com.example.demo;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
@RestController
@RequestMapping("/api")
public class CourseController {

    // simulated in-memory "database" (thread-safe: GET and POST requests can overlap)
    private static final List<Course> courseDatabase = new CopyOnWriteArrayList<>();
    private static final AtomicLong idGenerator = new AtomicLong(3);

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
        // reject empty code or title
        if (newCourse.getCode() == null || newCourse.getCode().isBlank()
                || newCourse.getTitle() == null || newCourse.getTitle().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        // give the new course the next ID and add it to the in-memory list
        newCourse.setId(idGenerator.incrementAndGet());
        newCourse.setCode(newCourse.getCode().trim());
        newCourse.setTitle(newCourse.getTitle().trim());
        courseDatabase.add(newCourse);

        return ResponseEntity.status(HttpStatus.CREATED).body(newCourse);
    }
}