// src/main/java/com/lms/controller/SubmissionController.java
package com.lms.controller;

import com.lms.dto.SubmissionDto;
import com.lms.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping("/{assignmentId}")
    public ResponseEntity<?> submitAssignment(
            @PathVariable Long assignmentId,
            @RequestPart("content") String content,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        try {
            SubmissionDto submission = submissionService.submitAssignment(assignmentId, content, file);
            return ResponseEntity.ok(submission);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/{id}/grade")
    public ResponseEntity<?> gradeSubmission(
            @PathVariable Long id,
            @RequestParam Integer grade,
            @RequestParam String feedback) {
        try {
            SubmissionDto submission = submissionService.gradeSubmission(id, grade, feedback);
            return ResponseEntity.ok(submission);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/assignment/{assignmentId}")
    public ResponseEntity<List<SubmissionDto>> getSubmissionsByAssignment(@PathVariable Long assignmentId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByAssignment(assignmentId));
    }

    @GetMapping("/my")
    public ResponseEntity<List<SubmissionDto>> getMySubmissions() {
        return ResponseEntity.ok(submissionService.getMySubmissions());
    }
}