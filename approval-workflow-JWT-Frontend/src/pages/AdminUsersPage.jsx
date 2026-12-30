import { useCallback, useEffect, useState } from 'react';
import { adminApi, userApi, unwrap } from '../api/endpoints.js';
import { getUserRoles } from '../utils/roles.js';
import Field from '../components/Field.jsx';
import Modal from '../components/Modal.jsx';
import Spinner from '../components/Spinner.jsx';
import { useToast } from '../components/Toast.jsx';

export default function AdminUsersPage() {
  const toast = useToast();
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showCreate, setShowCreate] = useState(false);
  const [editing, setEditing] = useState(null);
  const [busy, setBusy] = useState(false);

  const [newUser, setNewUser] = useState({ name: '', email: '', password: '', roles: ['USER'] });
  const [editRoles, setEditRoles] = useState([]);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      let res;
      try {
        res = await userApi.list();
      } catch {
        res = await adminApi.users();
      }
      const data = unwrap(res);
      setUsers(Array.isArray(data) ? data : data?.content || []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  function toggleRole(list, role) {
    return list.includes(role) ? list.filter((r) => r !== role) : [...list, role];
  }

  async function handleCreateUser(e) {
    e.preventDefault();
    setBusy(true);
    try {
      await adminApi.createUser({
        name: newUser.name.trim(),
        email: newUser.email.trim(),
        password: newUser.password,
        roles: newUser.roles.length ? newUser.roles : ['USER'],
      });
      toast.show('User created');
      setShowCreate(false);
      setNewUser({ name: '', email: '', password: '', roles: ['USER'] });
      await load();
    } catch (err) {
      toast.show(err.message, 'error');
    } finally {
      setBusy(false);
    }
  }

  async function handleUpdateRoles() {
    if (!editing) return;
    setBusy(true);
    try {
      const id = editing.id || editing._id;
      await adminApi.updateRoles(id, editRoles.length ? editRoles : ['USER']);
      toast.show('Roles updated');
      setEditing(null);
      await load();
    } catch (err) {
      toast.show(err.message, 'error');
    } finally {
      setBusy(false);
    }
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Admin · Users</h1>
          <p className="muted small mono">GET /api/users · GET /api/admin/users · POST /api/admin/users · PUT /api/admin/users/{'{id}'}/roles</p>
        </div>
        <button className="btn" onClick={() => setShowCreate(true)}>+ Create User</button>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {loading ? (
        <Spinner />
      ) : (
        <div className="card table-card">
          <table className="table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Roles</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => {
                const id = u.id || u._id;
                const roles = getUserRoles(u);
                return (
                  <tr key={id}>
                    <td><strong>{u.name || '—'}</strong></td>
                    <td className="mono">{u.email}</td>
                    <td>
                      <div className="actions">
                        {roles.map((r) => (
                          <span key={r} className={`role-chip${r === 'ADMIN' ? ' role-admin' : ''}`}>{r}</span>
                        ))}
                      </div>
                    </td>
                    <td>
                      <button
                        className="btn btn-ghost btn-small"
                        onClick={() => {
                          setEditing(u);
                          setEditRoles(roles);
                        }}
                      >
                        Edit Roles
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}

      {showCreate && (
        <Modal
          title="Create User"
          onClose={() => setShowCreate(false)}
          footer={
            <>
              <button className="btn btn-ghost" onClick={() => setShowCreate(false)}>Cancel</button>
              <button className="btn" disabled={busy} form="create-user-form">
                {busy ? 'Saving…' : 'Create'}
              </button>
            </>
          }
        >
          <form id="create-user-form" onSubmit={handleCreateUser}>
            <Field label="Name">
              <input value={newUser.name} onChange={(e) => setNewUser({ ...newUser, name: e.target.value })} required />
            </Field>
            <Field label="Email">
              <input type="email" value={newUser.email} onChange={(e) => setNewUser({ ...newUser, email: e.target.value })} required />
            </Field>
            <Field label="Password">
              <input type="password" value={newUser.password} onChange={(e) => setNewUser({ ...newUser, password: e.target.value })} required />
            </Field>
            <div className="field">
              <span className="field-label">Roles</span>
              <div className="checkbox-row">
                {['USER', 'ADMIN'].map((role) => (
                  <label key={role}>
                    <input
                      type="checkbox"
                      checked={newUser.roles.includes(role)}
                      onChange={() => setNewUser({ ...newUser, roles: toggleRole(newUser.roles, role) })}
                    />
                    {role}
                  </label>
                ))}
              </div>
            </div>
          </form>
        </Modal>
      )}

      {editing && (
        <Modal
          title={`Update roles for ${editing.name || editing.email}`}
          onClose={() => setEditing(null)}
          footer={
            <>
              <button className="btn btn-ghost" onClick={() => setEditing(null)}>Cancel</button>
              <button className="btn" disabled={busy} onClick={handleUpdateRoles}>
                {busy ? 'Updating…' : 'Save Roles'}
              </button>
            </>
          }
        >
          <div className="checkbox-row">
            {['USER', 'ADMIN'].map((role) => (
              <label key={role}>
                <input
                  type="checkbox"
                  checked={editRoles.includes(role)}
                  onChange={() => setEditRoles(toggleRole(editRoles, role))}
                />
                {role}
              </label>
            ))}
          </div>
        </Modal>
      )}
    </div>
  );
}