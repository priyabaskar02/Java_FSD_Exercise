import { useCallback, useEffect, useState } from 'react';
import { requestApi, unwrap } from '../api/endpoints.js';
import { useAuth } from '../auth/AuthContext.jsx';
import Field from '../components/Field.jsx';
import Modal from '../components/Modal.jsx';
import Spinner from '../components/Spinner.jsx';
import { useToast } from '../components/Toast.jsx';

function statusBadgeClass(status) {
  const s = String(status || 'PENDING').toLowerCase();
  if (s === 'approved') return 'badge status-approved';
  if (s === 'rejected') return 'badge status-rejected';
  if (s === 'submitted') return 'badge status-pending';
  return 'badge status-pending';
}

export default function RequestsPage() {
  const { admin } = useAuth();
  const toast = useToast();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({ title: '', description: '' });
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await requestApi.list();
      const data = unwrap(res);
      setItems(Array.isArray(data) ? data : data?.content || []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  async function handleCreate(e) {
    e.preventDefault();
    setBusy(true);
    try {
      const res = await requestApi.create({
        title: form.title.trim(),
        description: form.description.trim(),
      });
      const created = unwrap(res);
      const id = created?.id || created?._id;
      if (id && requestApi.submit) {
        try {
          await requestApi.submit(id);
        } catch {
          // Backend may already mark created requests as submitted/pending
        }
      }
      toast.show('Request submitted');
      setForm({ title: '', description: '' });
      setShowCreate(false);
      await load();
    } catch (err) {
      toast.show(err.message, 'error');
    } finally {
      setBusy(false);
    }
  }

  async function handleSubmitExisting(id) {
    setBusy(true);
    try {
      await requestApi.submit(id);
      toast.show('Request submitted');
      await load();
    } catch (err) {
      toast.show(err.message, 'error');
    } finally {
      setBusy(false);
    }
  }

  async function handleApprove(id) {
    setBusy(true);
    try {
      await requestApi.approve(id);
      toast.show('Request approved');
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
          <h1>Approval Requests</h1>
          <p className="muted small mono">GET /api/requests · POST /api/requests · PUT /api/requests/{'{id}'}/approve</p>
        </div>
        <button className="btn" onClick={() => setShowCreate(true)}>+ New Request</button>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {loading ? (
        <Spinner />
      ) : (
        <div className="card table-card">
          {items.length === 0 ? (
            <div className="empty">No approval requests yet. Click "+ New Request" to create one.</div>
          ) : (
            <table className="table">
              <thead>
                <tr>
                  <th>Title</th>
                  <th>Description</th>
                  <th>Status</th>
                  <th>Requested By</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {items.map((r) => {
                  const id = r.id || r._id;
                  const status = r.status || 'PENDING';
                  const upper = String(status).toUpperCase();
                  return (
                    <tr key={id}>
                      <td><strong>{r.title || r.subject || '—'}</strong></td>
                      <td className="muted">{r.description || r.details || '—'}</td>
                      <td><span className={statusBadgeClass(status)}>{status}</span></td>
                      <td className="small">{r.createdBy || r.requestedBy || r.userEmail || '—'}</td>
                      <td>
                        {admin ? (
                          upper !== 'APPROVED' ? (
                            <button
                              className="btn btn-success btn-small"
                              disabled={busy}
                              onClick={() => handleApprove(id)}
                            >
                              Approve
                            </button>
                          ) : (
                            <span className="muted small">Approved</span>
                          )
                        ) : upper === 'DRAFT' ? (
                          <button
                            className="btn btn-small"
                            disabled={busy}
                            onClick={() => handleSubmitExisting(id)}
                          >
                            Submit
                          </button>
                        ) : (
                          <span className="muted small">{status}</span>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          )}
        </div>
      )}

      {showCreate && (
        <Modal
          title="New Approval Request"
          onClose={() => setShowCreate(false)}
          footer={
            <>
              <button className="btn btn-ghost" onClick={() => setShowCreate(false)}>Cancel</button>
              <button className="btn" disabled={busy} form="create-req-form">
                {busy ? 'Submitting…' : 'Submit'}
              </button>
            </>
          }
        >
          <form id="create-req-form" onSubmit={handleCreate}>
            <Field label="Title">
              <input
                value={form.title}
                onChange={(e) => setForm({ ...form, title: e.target.value })}
                placeholder="e.g. Laptop upgrade"
                required
              />
            </Field>
            <Field label="Description">
              <textarea
                rows={4}
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
                placeholder="Describe why this request is needed"
                required
              />
            </Field>
          </form>
        </Modal>
      )}
    </div>
  );
}