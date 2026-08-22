import { useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { generateQuestion, evaluateAnswer } from '../api/interviewApi';
import QuestionCard from '../components/QuestionCard';
import AnswerForm from '../components/AnswerForm';
import EvaluationCard from '../components/EvaluationCard';

/**
 * InterviewPage drives the full interview loop:
 *  1. Load question from backend (Gemini)
 *  2. Show answer form
 *  3. Submit answer → get evaluation
 *  4. Show evaluation
 *  5. Next question (or go to summary)
 */
export default function InterviewPage() {
  const navigate = useNavigate();
  const { state } = useLocation();

  // Guard: if no session, redirect to setup
  useEffect(() => {
    if (!state?.sessionId) navigate('/');
  }, [state, navigate]);

  const { sessionId, candidateName, jobRole, skills, experienceLevel, totalQuestions } = state || {};

  const [currentQuestion, setCurrentQuestion] = useState(1);
  const [questionText, setQuestionText] = useState('');
  const [evaluation, setEvaluation] = useState(null);

  // 'loading-question' | 'answering' | 'loading-evaluation' | 'evaluated'
  const [phase, setPhase] = useState('loading-question');
  const [error, setError] = useState('');

  // Load the first question on mount
  useEffect(() => {
    if (sessionId) loadQuestion(1);
  }, [sessionId]);

  async function loadQuestion(num) {
    setPhase('loading-question');
    setError('');
    setEvaluation(null);
    setQuestionText('');
    try {
      const data = await generateQuestion(sessionId, num);
      setQuestionText(data.questionText);
      setPhase('answering');
    } catch (err) {
      setError(err.message);
      setPhase('answering');
    }
  }

  async function handleSubmitAnswer(answerText) {
    setPhase('loading-evaluation');
    setError('');
    try {
      const result = await evaluateAnswer({
        sessionId,
        questionNumber: currentQuestion,
        questionText,
        answerText,
      });
      setEvaluation(result);
      setPhase('evaluated');
    } catch (err) {
      setError(err.message);
      setPhase('answering');
    }
  }

  function handleNext() {
    if (currentQuestion >= totalQuestions) {
      navigate('/summary', { state: { sessionId, candidateName, jobRole } });
    } else {
      const next = currentQuestion + 1;
      setCurrentQuestion(next);
      loadQuestion(next);
    }
  }

  const progressPct = Math.round(((currentQuestion - 1) / totalQuestions) * 100);

  return (
    <div className="page">
      <div className="container">
        <div className="brand">
          <h1>PrepAI</h1>
        </div>

        {/* Session meta */}
        <div className="meta-row">
          <span><strong>{candidateName}</strong></span>
          <span>Role: <strong>{jobRole}</strong></span>
          <span>Level: <strong>{experienceLevel}</strong></span>
        </div>

        {/* Skills chips */}
        <div className="chip-row" style={{ marginBottom: '1.5rem' }}>
          {skills?.map(skill => (
            <span key={skill} className="chip">{skill}</span>
          ))}
        </div>

        {/* Progress */}
        <div className="progress-wrap">
          <div className="progress-label">
            <span>Question {currentQuestion} of {totalQuestions}</span>
            <span>{progressPct}% complete</span>
          </div>
          <div className="progress-bar">
            <div className="progress-fill" style={{ width: `${progressPct}%` }} />
          </div>
        </div>

        {error && <div className="error-msg">{error}</div>}

        {/* Phase: loading question */}
        {phase === 'loading-question' && (
          <div className="card">
            <p className="loading-text">⏳ Generating question {currentQuestion}…</p>
          </div>
        )}

        {/* Phase: answering */}
        {phase === 'answering' && questionText && (
          <div className="card">
            <QuestionCard
              questionNumber={currentQuestion}
              questionText={questionText}
            />
            <hr className="divider" />
            <AnswerForm onSubmit={handleSubmitAnswer} />
          </div>
        )}

        {/* Phase: evaluating */}
        {phase === 'loading-evaluation' && (
          <div className="card">
            <QuestionCard
              questionNumber={currentQuestion}
              questionText={questionText}
            />
            <p className="loading-text">🤖 AI is evaluating your answer…</p>
          </div>
        )}

        {/* Phase: show evaluation */}
        {phase === 'evaluated' && evaluation && (
          <div className="card">
            <QuestionCard
              questionNumber={currentQuestion}
              questionText={questionText}
            />
            <hr className="divider" />
            <EvaluationCard evaluation={evaluation} />
            <hr className="divider" />
            <button
              id="next-question-btn"
              className="btn btn-primary"
              onClick={handleNext}
            >
              {currentQuestion >= totalQuestions ? 'View Summary →' : 'Next Question →'}
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
