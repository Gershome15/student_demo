package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
@RestController
@RequestMapping("/api")
public class StudentController {

    // in-memory "database" of students
    private static final Map<String, Student> studentDatabase = new ConcurrentHashMap<>();

    // generate a test student account
    static {
        Student defaultStudent = new Student();
        defaultStudent.setStudentId("1001");
        defaultStudent.setPassword("123456");
        defaultStudent.setName("Test Student");
        defaultStudent.setEmail("test@school.edu");
        studentDatabase.put("1001", defaultStudent);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody StudentLoginRequest loginRequest) {
        String userId = loginRequest.getUserId();
        String password = loginRequest.getPassword();
        String role = loginRequest.getRole(); // "STUDENT" or "FACULTY"

        Map<String, Object> response = new HashMap<>();

        // 0. input must not be empty
        if (userId == null || userId.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            response.put("status", "error");
            response.put("message", "User ID and Password cannot be empty.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // 1. Faculty login (hardcoded test account for Quiz2)
        if ("FACULTY".equals(role)) {
            if ("faculty1".equals(userId) && "123".equals(password)) {
                response.put("status", "success");
                response.put("userId", userId);
                response.put("role", "FACULTY");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "Invalid Faculty credentials.");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        }

        // 2. Student login (existing logic, now returns the role as well)
        Student student = studentDatabase.get(userId);
        if (student != null && student.getPassword().equals(password)) {
            response.put("status", "success");
            response.put("userId", student.getStudentId());
            response.put("name", student.getName());
            response.put("role", "STUDENT");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            response.put("message", "Invalid Student ID or Password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(@RequestBody Student newStudent) {
        // validate data, make sure not null
        if (newStudent.getStudentId() == null || newStudent.getStudentId().trim().isEmpty() ||
            newStudent.getPassword() == null || newStudent.getPassword().trim().isEmpty()) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Student ID and Password cannot be empty.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }

        // check whether the studentId has been created
        if (studentDatabase.containsKey(newStudent.getStudentId())) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Registration failed: Student ID already exists.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
        }

        // unique ID, "insert" into the simulated database
        studentDatabase.put(newStudent.getStudentId(), newStudent);

        Map<String, String> successResponse = new HashMap<>();
        successResponse.put("message", "Registration successful!");
        return ResponseEntity.status(HttpStatus.CREATED).body(successResponse);
    }
}