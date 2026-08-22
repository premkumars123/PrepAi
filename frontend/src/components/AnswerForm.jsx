import { useState } from 'react';

/**
 * Text area + submit button for the candidate's answer.
 * Calls onSubmit(answerText) when submitted.
 */
export default function AnswerForm({ onSubmit }) {
  const [answer, setAnswer] = useState('');
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    if (!answer.trim()) return;
    setSubmitting(true);
    await onSubmit(answer.trim());
    setSubmitting(false);
  }

  return (
    <form onSubmit={handleSubmit}>
      <div className="form-group">
        <label htmlFor="answer-input">Your Answer</label>
        <textarea
          id="answer-input"
          placeholder="Type your answer here…"
          value={answer}
          onChange={e => setAnswer(e.target.value)}
          required
          disabled={submitting}
        />
      </div>
      <button
        id="submit-answer-btn"
        type="submit"
        className="btn btn-primary"
        disabled={submitting || !answer.trim()}
      >
        {submitting ? 'Evaluating…' : 'Submit Answer'}
      </button>
    </form>
  );
}
