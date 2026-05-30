package com.exam.seating.controller;

import com.exam.seating.dto.GenerateRequest;
import com.exam.seating.dto.SeatingResponse;
import com.exam.seating.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/generate-seating")
public class GenerateController {

    private final StudentService studentService;

    public GenerateController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<SeatingResponse> generateSeating(
            @RequestBody GenerateRequest request) {
        SeatingResponse response = studentService.generateSeating(request);
        return ResponseEntity.ok(response);
    }
}
