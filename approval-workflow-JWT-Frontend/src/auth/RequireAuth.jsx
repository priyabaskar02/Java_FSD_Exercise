import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from './AuthContext.jsx';
import Spinner from '../components/Spinner.jsx';

export default function RequireAuth({ adminOnly = false, children }) {
  const { user, admin, loading } = useAuth();
  const location = useLocation();

  if (loading) return <Spinner label="Checking your session…" />;
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  if (adminOnly && !admin) {
    return (
      <div className="card empty">
        <h2>Admin access required</h2>
        <p className="muted">This page is available only to ADMIN users.</p>
      </div>
    );
  }
  return children;
}
