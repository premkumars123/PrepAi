package com.prepai.controller;

import com.prepai.dto.*;
import com.prepai.service.InterviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for all interview operations.
 *
 * POST /api/interview/setup        — create session
 * POST /api/interview/question     — generate next question
 * POST /api/interview/evaluate     — evaluate answer
 * GET  /api/interview/{id}/summary — get session summary
 */
@RestController
@RequestMapping("/api/interview")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    // ----------------------------------------------------------------
    // POST /api/interview/setup
    // ----------------------------------------------------------------

    @PostMapping("/setup")
    public ResponseEntity<?> setup(@RequestBody SetupRequest request) {
        // Basic validation
        if (request.getCandidateName() == null || request.getCandidateName().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Candidate name is required."));
        }
        if (request.getJobRole() == null || request.getJobRole().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Job role is required."));
        }
        if (request.getSkills() == null || request.getSkills().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "At least one skill is required."));
        }
        if (request.getTotalQuestions() < 1 || request.getTotalQuestions() > 20) {
            return ResponseEntity.badRequest().body(Map.of("error", "Total questions must be between 1 and 20."));
        }

        try {
            String sessionId = interviewService.createSession(request);
            return ResponseEntity.ok(Map.of("sessionId", sessionId));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to create session: " + e.getMessage()));
        }
    }

    // ----------------------------------------------------------------
    // POST /api/interview/question
    // ----------------------------------------------------------------

    @PostMapping("/question")
    public ResponseEntity<?> generateQuestion(@RequestBody Map<String, Object> body) {
        String sessionId = (String) body.get("sessionId");
        Integer questionNumber = (Integer) body.get("questionNumber");

        if (sessionId == null || sessionId.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "sessionId is required."));
        }
        if (questionNumber == null || questionNumber < 1) {
            return ResponseEntity.badRequest().body(Map.of("error", "questionNumber must be >= 1."));
        }

        try {
            QuestionResponse question = interviewService.generateQuestion(sessionId, questionNumber);
            return ResponseEntity.ok(question);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to generate question: " + e.getMessage()));
        }
    }

    // ----------------------------------------------------------------
    // POST /api/interview/evaluate
    // ----------------------------------------------------------------

    @PostMapping("/evaluate")
    public ResponseEntity<?> evaluate(@RequestBody AnswerRequest request) {
        if (request.getSessionId() == null || request.getSessionId().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "sessionId is required."));
        }
        if (request.getAnswerText() == null || request.getAnswerText().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Answer text cannot be empty."));
        }
        if (request.getQuestionText() == null || request.getQuestionText().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Question text is required."));
        }

        try {
            EvaluationResponse evaluation = interviewService.evaluateAnswer(request);
            return ResponseEntity.ok(evaluation);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to evaluate answer: " + e.getMessage()));
        }
    }

    // ----------------------------------------------------------------
    // GET /api/interview/{sessionId}/summary
    // ----------------------------------------------------------------

    @GetMapping("/{sessionId}/summary")
    public ResponseEntity<?> getSummary(@PathVariable String sessionId) {
        try {
            SummaryResponse summary = interviewService.getSummary(sessionId);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to load summary: " + e.getMessage()));
        }
    }
}
