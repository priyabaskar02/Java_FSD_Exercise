import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';

export default function Layout() {
  const { user, roles, admin, logout } = useAuth();

  return (
    <div className="app">
      <header className="topbar">
        <NavLink to="/" className="brand">Approval<span>Flow</span></NavLink>
        <nav>
          <NavLink to="/" end>Dashboard</NavLink>
          <NavLink to="/requests">Requests</NavLink>
          {admin && <NavLink to="/admin">Admin</NavLink>}
        </nav>
        <div className="who">
          {roles.map((r) => (
            <span key={r} className={`role-chip${r === 'ADMIN' ? ' role-admin' : ''}`}>{r}</span>
          ))}
          <span className="small"><strong>{user?.name || user?.email}</strong></span>
          <button className="btn btn-ghost btn-small" onClick={logout}>Log out</button>
        </div>
      </header>
      <main className="content">
        <Outlet />
      </main>
    </div>
  );
}
