package com.stream.allocation.controller;

import com.stream.allocation.dto.EligibilityRequest;
import com.stream.allocation.dto.EligibilityResponse;
import com.stream.allocation.dto.StudentFormRequest;
import com.stream.allocation.dto.StudentResponse;
import com.stream.allocation.model.Student;
import com.stream.allocation.repository.StudentRepository;
import com.stream.allocation.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    private final StudentRepository studentRepository;

    /**
     * Step 1: frontend calls this as soon as DOB + all 5 marks are filled in,
     * to know age, percentage, and which stream-choice question(s) to show.
     */
    @PostMapping("/eligibility")
    public ResponseEntity<EligibilityResponse> previewEligibility(@Valid @RequestBody EligibilityRequest request) {
        return ResponseEntity.ok(studentService.previewEligibility(request));
    }

    /**
     * Step 2: final form submission (Submit button), including chosenStream
     * (from the cascading questions) and the Recheck checkbox state.
     */
    @PostMapping("/submit")
    public ResponseEntity<StudentResponse> submit(@Valid @RequestBody StudentFormRequest request) {
        return ResponseEntity.ok(studentService.submit(request));
    }

    /**
     * Read-only list of every student ever submitted (the master "users" table),
     * regardless of which stream/management-quota they ended up in.
     */
    @GetMapping
    public ResponseEntity<List<Student>> listAll() {
        return ResponseEntity.ok(studentRepository.findAll());
    }
}
