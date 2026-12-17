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
};

export const userApi = {
  profile: () => api.get('/users/profile'),
  dashboard: () => api.get('/users/dashboard'),
};

export const requestApi = {
  list: () => api.get('/requests'),
  create: (body) => api.post('/requests', body),
  approve: (id) => api.put(`/requests/${id}/approve`),
};

export const adminApi = {
  users: () => api.get('/admin/users'),
  dashboard: () => api.get('/admin/dashboard'),
  createUser: (body) => api.post('/admin/users', body), // { name, email, password, roles: [...] }
  updateRoles: (id, roles) => api.put(`/admin/users/${id}/roles`, { roles }),
};
