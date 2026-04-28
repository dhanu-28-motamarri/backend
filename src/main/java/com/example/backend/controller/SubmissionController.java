package com.example.backend.controller;

import com.example.backend.model.Submission;
import com.example.backend.repository.SubmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {
    @Autowired
    private SubmissionRepository submissionRepository;

    @GetMapping("/assignment/{assignmentId}")
    public List<Submission> getSubmissionsByAssignment(@PathVariable Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId);
    }

    @GetMapping("/student/{studentId}")
    public List<Submission> getSubmissionsByStudent(@PathVariable Long studentId) {
        return submissionRepository.findByStudentId(studentId);
    }

    @PostMapping
    public Submission submitAssignment(@RequestBody Submission submission) {
        submission.setSubmissionDate(LocalDateTime.now());
        return submissionRepository.save(submission);
    }

    @PutMapping("/{id}/grade")
    public ResponseEntity<Submission> gradeSubmission(@PathVariable Long id, @RequestBody Submission submissionUpdate) {
        return submissionRepository.findById(id).map(submission -> {
            submission.setGrade(submissionUpdate.getGrade());
            submission.setFeedback(submissionUpdate.getFeedback());
            return ResponseEntity.ok(submissionRepository.save(submission));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubmission(@PathVariable Long id) {
        submissionRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
