import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { setupInterview } from '../api/interviewApi';

const EXPERIENCE_LEVELS = ['Junior', 'Mid-level', 'Senior', 'Lead'];

export default function SetupPage() {
  const navigate = useNavigate();

  const [form, setForm] = useState({
    candidateName: '',
    jobRole: '',
    skills: '',
    experienceLevel: 'Mid-level',
    totalQuestions: 5,
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  function handleChange(e) {
    const { name, value } = e.target;
    setForm(prev => ({ ...prev, [name]: value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');

    // Parse skills from comma-separated string
    const skillsArray = form.skills
      .split(',')
      .map(s => s.trim())
      .filter(s => s.length > 0);

    if (skillsArray.length === 0) {
      setError('Please enter at least one skill.');
      return;
    }

    setLoading(true);
    try {
      const { sessionId } = await setupInterview({
        candidateName: form.candidateName,
        jobRole: form.jobRole,
        skills: skillsArray,
        experienceLevel: form.experienceLevel,
        totalQuestions: parseInt(form.totalQuestions, 10),
      });

      // Pass session context via navigation state
      navigate('/interview', {
        state: {
          sessionId,
          candidateName: form.candidateName,
          jobRole: form.jobRole,
          skills: skillsArray,
          experienceLevel: form.experienceLevel,
          totalQuestions: parseInt(form.totalQuestions, 10),
        },
      });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="page">
      <div className="container">
        <div className="brand">
          <h1>PrepAI</h1>
          <p>Your AI-powered mock interview coach</p>
        </div>

        <div className="card">
          <h2 className="section-title">Start a Mock Interview</h2>

          {error && <div className="error-msg">{error}</div>}

          <form onSubmit={handleSubmit}>
            <div className="form-row">
              <div className="form-group">
                <label htmlFor="candidateName">Your Name</label>
                <input
                  id="candidateName"
                  name="candidateName"
                  type="text"
                  placeholder="e.g. Alex Johnson"
                  value={form.candidateName}
                  onChange={handleChange}
                  required
                />
              </div>

              <div className="form-group">
                <label htmlFor="jobRole">Job Role</label>
                <input
                  id="jobRole"
                  name="jobRole"
                  type="text"
                  placeholder="e.g. Backend Developer"
                  value={form.jobRole}
                  onChange={handleChange}
                  required
                />
              </div>
            </div>

            <div className="form-group">
              <label htmlFor="skills">Skills (comma-separated)</label>
              <input
                id="skills"
                name="skills"
                type="text"
                placeholder="e.g. Java, Spring Boot, SQL, REST APIs"
                value={form.skills}
                onChange={handleChange}
                required
              />
            </div>

            <div className="form-row">
              <div className="form-group">
                <label htmlFor="experienceLevel">Experience Level</label>
                <select
                  id="experienceLevel"
                  name="experienceLevel"
                  value={form.experienceLevel}
                  onChange={handleChange}
                >
                  {EXPERIENCE_LEVELS.map(level => (
                    <option key={level} value={level}>{level}</option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="totalQuestions">Number of Questions</label>
                <select
                  id="totalQuestions"
                  name="totalQuestions"
                  value={form.totalQuestions}
                  onChange={handleChange}
                >
                  {[3, 5, 7, 10].map(n => (
                    <option key={n} value={n}>{n} questions</option>
                  ))}
                </select>
              </div>
            </div>

            <button
              id="start-interview-btn"
              type="submit"
              className="btn btn-primary"
              disabled={loading}
            >
              {loading ? 'Starting…' : 'Start Interview →'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
