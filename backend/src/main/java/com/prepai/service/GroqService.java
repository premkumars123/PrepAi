package com.prepai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.prepai.dto.EvaluationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Calls the Groq REST API for:
 *  1. Generating interview questions
 *  2. Evaluating candidate answers
 *
 * The API key is read from the GROQ_API_KEY environment variable.
 * It is NEVER sent to or exposed in the React frontend.
 */
@Service
public class GroqService {

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.model:groq/compound-mini}")
    private String model;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ----------------------------------------------------------------
    // Question Generation
    // ----------------------------------------------------------------

    /**
     * Asks Groq to generate one interview question for the given context.
     */
    public String generateQuestion(String jobRole, List<String> skills,
                                   String experienceLevel, int questionNumber,
                                   int totalQuestions) throws Exception {

        String skillList = String.join(", ", skills);

        String prompt = String.format("""
                You are a technical interviewer conducting a mock interview.
                
                Role: %s
                Skills: %s
                Experience Level: %s
                This is question %d of %d.
                
                Generate exactly ONE interview question that:
                - Tests knowledge of the listed skills only
                - Is appropriate for the experience level
                - Is different from previous questions in this session
                - Is a clear, specific technical question
                
                Respond with ONLY the question text. No numbering, no preamble, no explanation.
                """,
                jobRole, skillList, experienceLevel, questionNumber, totalQuestions);

        String responseText = callGroq(prompt);
        return responseText.trim();
    }

    // ----------------------------------------------------------------
    // Answer Evaluation
    // ----------------------------------------------------------------

    /**
     * Asks Groq to evaluate a candidate's answer and return structured feedback.
     */
    public EvaluationResponse evaluateAnswer(String jobRole, List<String> skills,
                                              String experienceLevel, String questionText,
                                              String answerText) throws Exception {

        String skillList = String.join(", ", skills);

        String prompt = String.format("""
                You are an expert technical interviewer evaluating a candidate's answer.
                
                Role: %s
                Skills: %s
                Experience Level: %s
                
                Question: %s
                
                Candidate's Answer: %s
                
                Evaluate the answer and respond with ONLY a valid JSON object (no markdown, no code fences, no extra commentary) in this exact format:
                {
                  "score": <integer 1-10>,
                  "correctness": "<brief assessment of factual accuracy>",
                  "clarity": "<brief assessment of how clearly the answer was communicated>",
                  "technicalDepth": "<brief assessment of technical depth shown>",
                  "strengths": "<what the candidate did well>",
                  "weaknesses": "<what was missing or incorrect>",
                  "improvementSuggestions": "<specific advice to improve the answer>",
                  "suggestedAnswer": "<a model answer that would score 10/10>"
                }
                """,
                jobRole, skillList, experienceLevel, questionText, answerText);

        String responseText = callGroq(prompt);

        return parseEvaluation(responseText);
    }

    // ----------------------------------------------------------------
    // Private helpers
    // ----------------------------------------------------------------

    /**
     * Sends a prompt to the Groq REST API (OpenAI-compatible) and returns the text response.
     */
    private String callGroq(String prompt) throws Exception {
        String url = "https://api.groq.com/openai/v1/chat/completions";

        String requestBody = String.format("""
                {
                  "model": %s,
                  "messages": [
                    { "role": "user", "content": %s }
                  ],
                  "temperature": 0.7
                }
                """,
                objectMapper.writeValueAsString(model),
                objectMapper.writeValueAsString(prompt));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey.trim())
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Groq API error: " + response.statusCode() + " – " + response.body());
        }

        // Extract text from OpenAI/Groq response format:
        // { "choices": [{ "message": { "content": "..." } }] }
        JsonNode root = objectMapper.readTree(response.body());
        return root.path("choices").get(0)
                   .path("message").path("content").asText();
    }

    /**
     * Parses the JSON evaluation returned by Groq into an EvaluationResponse.
     */
    private EvaluationResponse parseEvaluation(String rawText) throws Exception {
        String cleaned = rawText.trim();
        // Remove markdown code fences if present
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceAll("^```[a-zA-Z]*\\n?", "").replaceAll("```$", "").trim();
        }

        // Extract JSON object if wrapped in text
        int firstBrace = cleaned.indexOf("{");
        int lastBrace = cleaned.lastIndexOf("}");
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            cleaned = cleaned.substring(firstBrace, lastBrace + 1);
        }

        JsonNode node = objectMapper.readTree(cleaned);

        EvaluationResponse eval = new EvaluationResponse();
        eval.setScore(node.path("score").asInt());
        eval.setCorrectness(node.path("correctness").asText());
        eval.setClarity(node.path("clarity").asText());
        eval.setTechnicalDepth(node.path("technicalDepth").asText());
        eval.setStrengths(node.path("strengths").asText());
        eval.setWeaknesses(node.path("weaknesses").asText());
        eval.setImprovementSuggestions(node.path("improvementSuggestions").asText());
        eval.setSuggestedAnswer(node.path("suggestedAnswer").asText());
        return eval;
    }
}
