package com.prepai.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.prepai.dto.*;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Handles all interview session operations:
 *  - Creating a new session in Firestore
 *  - Generating and storing questions via Groq API
 *  - Storing evaluations
 *  - Building the summary
 */
@Service
public class InterviewService {

    private static final String COLLECTION = "interviewSessions";

    private final GroqService groqService;

    public InterviewService(GroqService groqService) {
        this.groqService = groqService;
    }

    // ----------------------------------------------------------------
    // Setup — create session
    // ----------------------------------------------------------------

    /**
     * Creates a new interview session in Firestore and returns its ID.
     */
    public String createSession(SetupRequest request) throws Exception {
        Firestore db = FirestoreClient.getFirestore();

        Map<String, Object> sessionData = new HashMap<>();
        sessionData.put("candidateName", request.getCandidateName());
        sessionData.put("jobRole", request.getJobRole());
        sessionData.put("skills", request.getSkills());
        sessionData.put("experienceLevel", request.getExperienceLevel());
        sessionData.put("totalQuestions", request.getTotalQuestions());
        sessionData.put("createdAt", System.currentTimeMillis());
        sessionData.put("questions", new ArrayList<>());

        ApiFuture<DocumentReference> future = db.collection(COLLECTION).add(sessionData);
        DocumentReference docRef = future.get();
        return docRef.getId();
    }

    // ----------------------------------------------------------------
    // Question Generation
    // ----------------------------------------------------------------

    /**
     * Generates the next question via Groq and stores its text in Firestore.
     * Returns the generated question.
     */
    public QuestionResponse generateQuestion(String sessionId, int questionNumber) throws Exception {
        Firestore db = FirestoreClient.getFirestore();

        // Load session to get context
        DocumentSnapshot doc = db.collection(COLLECTION).document(sessionId).get().get();
        if (!doc.exists()) {
            throw new RuntimeException("Session not found: " + sessionId);
        }

        String jobRole = doc.getString("jobRole");
        String experienceLevel = doc.getString("experienceLevel");
        List<String> skills = (List<String>) doc.get("skills");
        Long totalQuestionsLong = doc.getLong("totalQuestions");
        int totalQuestions = totalQuestionsLong != null ? totalQuestionsLong.intValue() : 5;

        // Call Groq to generate the question
        String questionText = groqService.generateQuestion(
                jobRole, skills, experienceLevel, questionNumber, totalQuestions);

        // Store the question shell in Firestore (answer/evaluation added later)
        Map<String, Object> questionData = new HashMap<>();
        questionData.put("questionNumber", questionNumber);
        questionData.put("questionText", questionText);

        db.collection(COLLECTION).document(sessionId)
          .update("questions", FieldValue.arrayUnion(questionData))
          .get();

        return new QuestionResponse(sessionId, questionNumber, questionText);
    }

    // ----------------------------------------------------------------
    // Evaluation
    // ----------------------------------------------------------------

    /**
     * Evaluates the candidate's answer via Groq, stores the full result in Firestore,
     * and returns the evaluation.
     */
    public EvaluationResponse evaluateAnswer(AnswerRequest request) throws Exception {
        Firestore db = FirestoreClient.getFirestore();

        // Load session context
        DocumentSnapshot doc = db.collection(COLLECTION).document(request.getSessionId()).get().get();
        if (!doc.exists()) {
            throw new RuntimeException("Session not found: " + request.getSessionId());
        }

        String jobRole = doc.getString("jobRole");
        String experienceLevel = doc.getString("experienceLevel");
        List<String> skills = (List<String>) doc.get("skills");

        // Call Groq for evaluation
        EvaluationResponse evaluation = groqService.evaluateAnswer(
                jobRole, skills, experienceLevel,
                request.getQuestionText(), request.getAnswerText());

        // Build the complete question result to store
        Map<String, Object> questionResult = new HashMap<>();
        questionResult.put("questionNumber", request.getQuestionNumber());
        questionResult.put("questionText", request.getQuestionText());
        questionResult.put("answerText", request.getAnswerText());
        questionResult.put("score", evaluation.getScore());
        questionResult.put("correctness", evaluation.getCorrectness());
        questionResult.put("clarity", evaluation.getClarity());
        questionResult.put("technicalDepth", evaluation.getTechnicalDepth());
        questionResult.put("strengths", evaluation.getStrengths());
        questionResult.put("weaknesses", evaluation.getWeaknesses());
        questionResult.put("improvementSuggestions", evaluation.getImprovementSuggestions());
        questionResult.put("suggestedAnswer", evaluation.getSuggestedAnswer());

        // Replace the question list: remove the shell entry, add the full result
        List<Map<String, Object>> existingQuestions = (List<Map<String, Object>>) doc.get("questions");
        List<Map<String, Object>> updatedQuestions = new ArrayList<>();

        if (existingQuestions != null) {
            for (Map<String, Object> q : existingQuestions) {
                Long qNum = (Long) q.get("questionNumber");
                if (qNum != null && qNum.intValue() == request.getQuestionNumber()) {
                    updatedQuestions.add(questionResult);
                } else {
                    updatedQuestions.add(q);
                }
            }
        } else {
            updatedQuestions.add(questionResult);
        }

        db.collection(COLLECTION).document(request.getSessionId())
          .update("questions", updatedQuestions)
          .get();

        return evaluation;
    }

    // ----------------------------------------------------------------
    // Summary
    // ----------------------------------------------------------------

    /**
     * Reads all stored question results from Firestore and builds a summary.
     */
    public SummaryResponse getSummary(String sessionId) throws Exception {
        Firestore db = FirestoreClient.getFirestore();

        DocumentSnapshot doc = db.collection(COLLECTION).document(sessionId).get().get();
        if (!doc.exists()) {
            throw new RuntimeException("Session not found: " + sessionId);
        }

        List<Map<String, Object>> questions = (List<Map<String, Object>>) doc.get("questions");

        SummaryResponse summary = new SummaryResponse();
        summary.setSessionId(sessionId);
        summary.setCandidateName(doc.getString("candidateName"));
        summary.setJobRole(doc.getString("jobRole"));

        if (questions == null || questions.isEmpty()) {
            summary.setTotalQuestions(0);
            summary.setAverageScore(0.0);
            summary.setStrongAreas(Collections.emptyList());
            summary.setWeakAreas(Collections.emptyList());
            summary.setOverallFeedback("No questions answered yet.");
            return summary;
        }

        summary.setTotalQuestions(questions.size());

        double totalScore = 0;
        List<String> strongAreas = new ArrayList<>();
        List<String> weakAreas = new ArrayList<>();

        for (Map<String, Object> q : questions) {
            Long scoreLong = (Long) q.get("score");
            int score = scoreLong != null ? scoreLong.intValue() : 0;
            totalScore += score;

            String strengths = (String) q.get("strengths");
            String weaknesses = (String) q.get("weaknesses");

            if (score >= 7 && strengths != null && !strengths.isBlank()) {
                strongAreas.add(strengths);
            }
            if (score < 7 && weaknesses != null && !weaknesses.isBlank()) {
                weakAreas.add(weaknesses);
            }
        }

        double avgScore = totalScore / questions.size();
        summary.setAverageScore(Math.round(avgScore * 10.0) / 10.0);
        summary.setStrongAreas(strongAreas);
        summary.setWeakAreas(weakAreas);

        String overallFeedback;
        if (avgScore >= 8) {
            overallFeedback = "Excellent performance! You demonstrated strong technical knowledge and communication skills.";
        } else if (avgScore >= 6) {
            overallFeedback = "Good performance. You have a solid foundation but there are specific areas to strengthen before the real interview.";
        } else if (avgScore >= 4) {
            overallFeedback = "Fair performance. Focus on deepening your technical knowledge, especially in the weak areas noted above.";
        } else {
            overallFeedback = "Needs improvement. We recommend revisiting core concepts in the skills you selected and practising more.";
        }
        summary.setOverallFeedback(overallFeedback);

        return summary;
    }
}
