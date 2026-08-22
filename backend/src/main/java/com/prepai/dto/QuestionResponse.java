package com.prepai.dto;

/**
 * Response body for POST /api/interview/question
 */
public class QuestionResponse {

    private String sessionId;
    private int questionNumber;
    private String questionText;

    public QuestionResponse() {}

    public QuestionResponse(String sessionId, int questionNumber, String questionText) {
        this.sessionId = sessionId;
        this.questionNumber = questionNumber;
        this.questionText = questionText;
    }

    // Getters and setters

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public int getQuestionNumber() { return questionNumber; }
    public void setQuestionNumber(int questionNumber) { this.questionNumber = questionNumber; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
}
