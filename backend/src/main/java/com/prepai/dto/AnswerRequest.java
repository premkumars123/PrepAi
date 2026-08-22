package com.prepai.dto;

/**
 * Request body for POST /api/interview/evaluate
 */
public class AnswerRequest {

    private String sessionId;
    private int questionNumber;
    private String questionText;
    private String answerText;

    // Getters and setters

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public int getQuestionNumber() { return questionNumber; }
    public void setQuestionNumber(int questionNumber) { this.questionNumber = questionNumber; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public String getAnswerText() { return answerText; }
    public void setAnswerText(String answerText) { this.answerText = answerText; }
}
