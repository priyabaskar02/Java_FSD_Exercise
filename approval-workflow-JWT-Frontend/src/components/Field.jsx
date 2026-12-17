export default function Field({ label, error, children }) {
  return (
    <label className={`field${error ? ' field-error' : ''}`}>
      <span className="field-label">{label}</span>
      {children}
      {error && <span className="field-message">{error}</span>}
    </label>
  );
}
