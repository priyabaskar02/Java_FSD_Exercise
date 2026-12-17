import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { auth } from '../api/endpoints.js';
import { useAuth } from '../auth/AuthContext.jsx';
import Field from '../components/Field.jsx';
import { useToast } from '../components/Toast.jsx';

export default function RegisterPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const toast = useToast();
  const [form, setForm] = useState({ name: '', email: '', password: '' });
  const [error, setError] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to="/" replace />;

  async function onSubmit(e) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    setFieldErrors({});
    try {
      await auth.csrf();
      await auth.register({
        name: form.name.trim(),
        email: form.email.trim(),
        password: form.password,
      });
      toast.show('Account created! Please log in.');
      navigate('/login', { state: { email: form.email.trim() } });
    } catch (err) {
      setError(err.message);
      setFieldErrors(err.fieldErrors());
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="auth-page">
      <form className="card auth-card" onSubmit={onSubmit} noValidate>
        <div className="brand brand-lg">Approval<span>Flow</span></div>
        <p className="muted">Register a new USER account</p>
        {error && <div className="alert alert-error">{error}</div>}
        <Field label="Name" error={fieldErrors.name}>
          <input
            value={form.name}
            onChange={(e) => setForm({ ...form, name: e.target.value })}
            required
          />
        </Field>
        <Field label="Email" error={fieldErrors.email}>
          <input
            type="email"
            value={form.email}
            onChange={(e) => setForm({ ...form, email: e.target.value })}
            required
          />
        </Field>
        <Field label="Password" error={fieldErrors.password}>
          <input
            type="password"
            value={form.password}
            onChange={(e) => setForm({ ...form, password: e.target.value })}
            required
          />
        </Field>
        <button className="btn btn-block" disabled={busy}>
          {busy ? 'Creating…' : 'Register'}
        </button>
        <p className="muted small" style={{ marginTop: '0.9rem' }}>
          Already have an account? <Link to="/login">Log in</Link>
        </p>
      </form>
    </div>
  );
}
