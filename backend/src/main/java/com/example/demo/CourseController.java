package com.example.demo;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
@RestController
@RequestMapping("/api")
public class CourseController {

    // simulated in-memory "database"
    private static final List<Course> courseDatabase = new ArrayList<>();

    static {
        courseDatabase.add(new Course(1L, "CSIS3275", "Software Engineering"));
        courseDatabase.add(new Course(2L, "CSIS2200", "Database Systems"));
        courseDatabase.add(new Course(3L, "CSIS1100", "Introduction to Programming"));
    }

    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getAllCourses() {
        // 204 No Content when there is nothing to return
        if (courseDatabase.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        // 200 OK with the JSON list of Course objects
        return ResponseEntity.ok(courseDatabase);
    }
}