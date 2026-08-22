package com.prepai.dto;

/**
 * Response body for POST /api/interview/evaluate
 * Contains all AI-generated feedback for a single answer.
 */
public class EvaluationResponse {

    private int score;              // out of 10
    private String correctness;
    private String clarity;
    private String technicalDepth;
    private String strengths;
    private String weaknesses;
    private String improvementSuggestions;
    private String suggestedAnswer;

    public EvaluationResponse() {}

    // Getters and setters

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
