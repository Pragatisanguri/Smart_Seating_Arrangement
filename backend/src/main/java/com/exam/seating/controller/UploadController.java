package com.exam.seating.controller;

import com.exam.seating.dto.SyntheticRequest;
import com.exam.seating.dto.UploadResponse;
import com.exam.seating.service.StudentService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;

/**
 * REST controller for ingesting student data.
 *
 * POST /api/upload          – upload a CSV file
 * POST /api/upload/synthetic – generate random test data
 */
@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private final StudentService studentService;

    public UploadController(StudentService studentService) {
        this.studentService = studentService;
    }

    /**
     * Upload a CSV file containing student records.
     * Expected columns: id, name, subject, branch, risk
     */
    @PostMapping
    public ResponseEntity<UploadResponse> uploadCsv(
            @RequestParam("file") MultipartFile file) throws Exception {
        UploadResponse response = studentService.handleCsvUpload(file);
        return ResponseEntity.ok(response);
    }

    /**
     * Generate synthetic (random) student data for testing.
     */
    @PostMapping("/synthetic")
    public ResponseEntity<UploadResponse> generateSynthetic(
            @RequestBody SyntheticRequest request) {
        UploadResponse response = studentService.generateSyntheticData(request.getCount());
        return ResponseEntity.ok(response);
    }
}
