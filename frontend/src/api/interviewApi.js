const BASE_URL = 'http://localhost:8080/api';

/**
 * All backend communication lives here.
 * No API keys. No Firebase credentials.
 * Just plain fetch() calls to the Spring Boot backend.
 */

export async function setupInterview(data) {
  const res = await fetch(`${BASE_URL}/interview/setup`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  const json = await res.json();
  if (!res.ok) throw new Error(json.error || 'Setup failed');
  return json; // { sessionId }
}

export async function generateQuestion(sessionId, questionNumber) {
  const res = await fetch(`${BASE_URL}/interview/question`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ sessionId, questionNumber }),
  });
  const json = await res.json();
  if (!res.ok) throw new Error(json.error || 'Question generation failed');
  return json; // { sessionId, questionNumber, questionText }
}

export async function evaluateAnswer(data) {
  const res = await fetch(`${BASE_URL}/interview/evaluate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  const json = await res.json();
  if (!res.ok) throw new Error(json.error || 'Evaluation failed');
  return json; // EvaluationResponse
}

export async function getSummary(sessionId) {
  const res = await fetch(`${BASE_URL}/interview/${sessionId}/summary`);
  const json = await res.json();
  if (!res.ok) throw new Error(json.error || 'Summary failed');
  return json; // SummaryResponse
}
