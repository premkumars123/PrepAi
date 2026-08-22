/**
 * Displays the current interview question.
 */
export default function QuestionCard({ questionNumber, questionText }) {
  return (
    <div>
      <p style={{
        fontSize: '0.75rem',
        fontWeight: 600,
        color: 'var(--primary)',
        textTransform: 'uppercase',
        letterSpacing: '0.5px',
        marginBottom: '0.5rem',
      }}>
        Question {questionNumber}
      </p>
      <p style={{ fontSize: '1.05rem', lineHeight: 1.7, color: 'var(--text)' }}>
        {questionText}
      </p>
    </div>
  );
}
