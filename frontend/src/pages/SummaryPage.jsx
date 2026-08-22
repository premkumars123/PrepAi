import { useEffect, useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { getSummary } from '../api/interviewApi';

export default function SummaryPage() {
  const navigate = useNavigate();
  const { state } = useLocation();

  useEffect(() => {
    if (!state?.sessionId) navigate('/');
  }, [state, navigate]);

  const { sessionId, candidateName, jobRole } = state || {};

  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!sessionId) return;
    getSummary(sessionId)
      .then(setSummary)
      .catch(err => setError(err.message))
      .finally(() => setLoading(false));
  }, [sessionId]);

  function scoreClass(avg) {
    if (avg >= 7) return 'score-high';
    if (avg >= 5) return 'score-mid';
    return 'score-low';
  }

  return (
    <div className="page">
      <div className="container">
        <div className="brand">
          <h1>PrepAI</h1>
          <p>Interview Complete</p>
        </div>

        {loading && (
          <div className="card">
            <p className="loading-text">⏳ Building your summary…</p>
          </div>
        )}

        {error && <div className="error-msg">{error}</div>}

        {summary && (
          <>
            {/* Score hero */}
            <div className="card" style={{ textAlign: 'center', marginBottom: '1.25rem' }}>
              <div className={`score-badge ${scoreClass(summary.averageScore)}`}
                   style={{ margin: '0 auto 0.75rem' }}>
                {summary.averageScore}
              </div>
              <h2 style={{ fontSize: '1.25rem', marginBottom: '0.25rem' }}>
                {candidateName || summary.candidateName}
              </h2>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.875rem' }}>
                {jobRole || summary.jobRole} · {summary.totalQuestions} questions answered
              </p>
              <hr className="divider" />
              <p style={{ lineHeight: 1.7, color: 'var(--text)' }}>
                {summary.overallFeedback}
              </p>
            </div>

            {/* Strong & Weak areas */}
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem', marginBottom: '1.25rem' }}>
              <div className="card">
                <h3 className="section-title" style={{ color: 'var(--success)', fontSize: '1rem' }}>
                  ✅ Strong Areas
                </h3>
                {summary.strongAreas?.length > 0 ? (
                  <ul className="area-list">
                    {summary.strongAreas.map((area, i) => (
                      <li key={i}>{area}</li>
                    ))}
                  </ul>
                ) : (
                  <p style={{ color: 'var(--text-muted)', fontSize: '0.875rem' }}>
                    Keep practising to build strong areas.
                  </p>
                )}
              </div>

              <div className="card">
                <h3 className="section-title" style={{ color: 'var(--danger)', fontSize: '1rem' }}>
                  ⚠️ Areas to Improve
                </h3>
                {summary.weakAreas?.length > 0 ? (
                  <ul className="area-list">
                    {summary.weakAreas.map((area, i) => (
                      <li key={i}>{area}</li>
                    ))}
                  </ul>
                ) : (
                  <p style={{ color: 'var(--text-muted)', fontSize: '0.875rem' }}>
                    No major weak areas identified.
                  </p>
                )}
              </div>
            </div>

            <button
              id="start-again-btn"
              className="btn btn-secondary"
              style={{ width: '100%' }}
              onClick={() => navigate('/')}
            >
              ← Start a New Interview
            </button>
          </>
        )}
      </div>
    </div>
  );
}
