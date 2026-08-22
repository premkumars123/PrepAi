/**
 * Displays the AI evaluation result for a submitted answer.
 * Shows score badge, all feedback fields, and the suggested better answer.
 */
export default function EvaluationCard({ evaluation }) {
  const { score } = evaluation;

  function scoreClass() {
    if (score >= 7) return 'score-high';
    if (score >= 5) return 'score-mid';
    return 'score-low';
  }

  return (
    <div>
      {/* Score */}
      <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', marginBottom: '1.25rem' }}>
        <div className={`score-badge ${scoreClass()}`}>{score}<span style={{ fontSize: '0.9rem' }}>/10</span></div>
        <div>
          <p style={{ fontWeight: 600, fontSize: '1rem' }}>AI Evaluation</p>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.875rem' }}>
            {score >= 7 ? 'Good answer!' : score >= 5 ? 'Decent answer — room to improve.' : 'Needs more depth.'}
          </p>
        </div>
      </div>

      {/* Feedback grid */}
      <div className="eval-grid">
        <div className="eval-item">
          <h4>Correctness</h4>
          <p>{evaluation.correctness}</p>
        </div>
        <div className="eval-item">
          <h4>Clarity</h4>
          <p>{evaluation.clarity}</p>
        </div>
        <div className="eval-item">
          <h4>Technical Depth</h4>
          <p>{evaluation.technicalDepth}</p>
        </div>
        <div className="eval-item success">
          <h4>Strengths</h4>
          <p>{evaluation.strengths}</p>
        </div>
        <div className="eval-item danger">
          <h4>Weaknesses</h4>
          <p>{evaluation.weaknesses}</p>
        </div>
        <div className="eval-item warning full">
          <h4>How to Improve</h4>
          <p>{evaluation.improvementSuggestions}</p>
        </div>
      </div>

      {/* Suggested answer */}
      <div>
        <h4 style={{
          fontSize: '0.75rem',
          fontWeight: 600,
          color: 'var(--success)',
          textTransform: 'uppercase',
          letterSpacing: '0.5px',
          marginBottom: '0.5rem',
        }}>
          ✅ Suggested Answer
        </h4>
        <div className="suggested-answer">{evaluation.suggestedAnswer}</div>
      </div>
    </div>
  );
}
