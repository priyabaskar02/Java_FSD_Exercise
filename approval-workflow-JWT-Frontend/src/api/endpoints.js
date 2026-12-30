import api from './client.js';

/** Unwrap ApiResponse wrapper ({ data: ... }) when present, otherwise return raw payload. */
export function unwrap(res) {
  if (res && typeof res === 'object' && 'data' in res && res.data !== undefined) {
    return res.data;
  }
  return res;
}

export const auth = {
  csrf: () => api.get('/auth/csrf'),
  login: (email, password) => api.post('/auth/login', { email, password }),
  register: (body) => api.post('/auth/register', body), // { name, email, password }
  refresh: () => api.post('/auth/refresh'),
  logout: () => api.post('/auth/logout'),
  me: () => api.get('/auth/me'),
};

export const userApi = {
  profile: () => api.get('/users/profile'),
  dashboard: () => api.get('/users/dashboard'),
  list: () => api.get('/users'),
};

export const requestApi = {
  list: () => api.get('/requests'),
  detail: (id) => api.get(`/requests/${id}`),
  create: (body) => api.post('/requests', body),
  update: (id, body) => api.put(`/requests/${id}`, body),
  remove: (id) => api.delete(`/requests/${id}`),
  submit: (id) => api.post(`/requests/${id}/submit`),
  approve: (id, body = {}) => api.put(`/requests/${id}/approve`, body),
  reject: (id, body = {}) => api.put(`/requests/${id}/reject`, body),
  escalate: (id, body = {}) => api.put(`/requests/${id}/escalate`, body),
  assign: (id, body) => api.put(`/requests/${id}/assign`, body),
  close: (id, body = {}) => api.put(`/requests/${id}/close`, body),
};

export const adminApi = {
  users: () => api.get('/admin/users'),
  dashboard: () => api.get('/admin/dashboard'),
  createUser: (body) => api.post('/admin/users', body), // { name, email, password, roles: [...] }
  updateRoles: (id, roles) => api.put(`/admin/users/${id}/roles`, { roles }),
};