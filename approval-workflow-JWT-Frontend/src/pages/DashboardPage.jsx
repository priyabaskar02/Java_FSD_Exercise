import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { userApi, adminApi, unwrap } from '../api/endpoints.js';
import { useAuth } from '../auth/AuthContext.jsx';
import Spinner from '../components/Spinner.jsx';

export default function DashboardPage() {
  const { user, roles, admin } = useAuth();
  const [userDash, setUserDash] = useState(null);
  const [adminDash, setAdminDash] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let ignore = false;
    setLoading(true);
    const tasks = [userApi.dashboard().then((r) => unwrap(r))];
    if (admin) tasks.push(adminApi.dashboard().then((r) => unwrap(r)));

    Promise.all(tasks)
      .then(([uData, aData]) => {
        if (!ignore) {
          setUserDash(uData);
          if (aData) setAdminDash(aData);
        }
      })
      .catch((err) => {
        if (!ignore) setError(err.message);
      })
      .finally(() => {
        if (!ignore) setLoading(false);
      });

    return () => { ignore = true; };
  }, [admin]);

  if (loading) return <Spinner />;

  const displayName = user?.name || userDash?.name || '—';
  const displayEmail = user?.email || userDash?.email || '—';
  const displayRoles =
    roles.length > 0
      ? roles
      : Array.isArray(userDash?.roles)
        ? userDash.roles.map((r) => String(r).replace(/^ROLE_/, '').toUpperCase())
        : [];

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Hello, {displayName !== '—' ? displayName : displayEmail}</h1>
          <p className="muted">Approval Workflow JWT · Connected to localhost:8080</p>
        </div>
        <div className="actions">
          <Link className="btn" to="/requests">Open Requests</Link>
          {admin && <Link className="btn btn-ghost" to="/admin">Manage Users</Link>}
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="grid-2">
        <div className="card">
          <h3>Your Profile</h3>
          <p><strong>Name:</strong> {displayName}</p>
          <p><strong>Email:</strong> <span className="mono">{displayEmail}</span></p>
          <p><strong>Roles:</strong> {displayRoles.join(', ') || '—'}</p>
        </div>

        <div className="card">
          <h3>User Dashboard</h3>
          <pre className="mono small" style={{ background: '#f5f6f8', padding: '0.8rem', borderRadius: '8px', overflowX: 'auto' }}>
            {JSON.stringify(userDash, null, 2)}
          </pre>
        </div>
      </div>

      {admin && adminDash && (
        <div className="card">
          <h3>Admin Dashboard</h3>
          <pre className="mono small" style={{ background: '#f5f6f8', padding: '0.8rem', borderRadius: '8px', overflowX: 'auto' }}>
            {JSON.stringify(adminDash, null, 2)}
          </pre>
        </div>
      )}
    </div>
  );
}