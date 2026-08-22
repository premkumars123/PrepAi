package com.prepai.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents one interview session — used internally and mapped to Firestore.
 */
public class InterviewSession {

    private String id;
    private String candidateName;
    private String jobRole;
    private List<String> skills;
    private String experienceLevel;
    private int totalQuestions;
    private long createdAt;
    private List<QuestionResult> questions;

    public InterviewSession() {
        this.questions = new ArrayList<>();
        this.createdAt = System.currentTimeMillis();
    }

    // ----------------------------------------------------------------
    // Inner class — represents one question + answer + evaluation
    // ----------------------------------------------------------------

    public static class QuestionResult {
        private int questionNumber;
        private String questionText;
        private String answerText;
        private int score;
        private String correctness;
        private String clarity;
        private String technicalDepth;
        private String strengths;
        private String weaknesses;
        private String improvementSuggestions;
        private String suggestedAnswer;

        public QuestionResult() {}

        // Getters and setters

        public int getQuestionNumber() { return questionNumber; }
        public void setQuestionNumber(int questionNumber) { this.questionNumber = questionNumber; }

        public String getQuestionText() { return questionText; }
        public void setQuestionText(String questionText) { this.questionText = questionText; }

        public String getAnswerText() { return answerText; }
        public void setAnswerText(String answerText) { this.answerText = answerText; }

        public int getScore() { return score; }
        public void setScore(int score) { this.score = score; }

        public String getCorrectness() { return correctness; }
        public void setCorrectness(String correctness) { this.correctness = correctness; }

        public String getClarity() { return clarity; }
        public void setClarity(String clarity) { this.clarity = clarity; }

        public String getTechnicalDepth() { return technicalDepth; }
        public void setTechnicalDepth(String technicalDepth) { this.technicalDepth = technicalDepth; }

        public String getStrengths() { return strengths; }
        public void setStrengths(String strengths) { this.strengths = strengths; }

        public String getWeaknesses() { return weaknesses; }
        public void setWeaknesses(String weaknesses) { this.weaknesses = weaknesses; }

        public String getImprovementSuggestions() { return improvementSuggestions; }
        public void setImprovementSuggestions(String improvementSuggestions) { this.improvementSuggestions = improvementSuggestions; }

        public String getSuggestedAnswer() { return suggestedAnswer; }
        public void setSuggestedAnswer(String suggestedAnswer) { this.suggestedAnswer = suggestedAnswer; }
    }

    // ----------------------------------------------------------------
    // Getters and setters for InterviewSession
    // ----------------------------------------------------------------

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }

    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public List<QuestionResult> getQuestions() { return questions; }
    public void setQuestions(List<QuestionResult> questions) { this.questions = questions; }
}
