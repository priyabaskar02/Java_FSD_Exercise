import axios from 'axios';

export function createApiError(message, status, errors = {}) {
  const apiError = new Error(message);
  apiError.status = status;
  apiError.errors = errors || {};
  apiError.fieldErrors = () => apiError.errors;
  return apiError;
}

const api = axios.create({
  baseURL: '/api',
  withCredentials: true,
  xsrfCookieName: 'XSRF-TOKEN',
  xsrfHeaderName: 'X-XSRF-TOKEN',
});

const UNSAFE = ['post', 'put', 'patch', 'delete'];
api.interceptors.request.use(async (config) => {
  if (UNSAFE.includes(config.method) && !document.cookie.includes('XSRF-TOKEN=')) {
    await axios.get('/api/auth/csrf', { withCredentials: true });
  }
  return config;
});

let onSessionExpired = () => {};
export function setSessionExpiredHandler(handler) {
  onSessionExpired = handler;
}

const NO_SESSION_URLS = ['/auth/', '/users/profile'];

api.interceptors.response.use(
  (response) => response.data,
  (error) => {
    const status = error.response?.status ?? 0;
    const body = error.response?.data;
    const message =
      body?.message ??
      (status === 0
        ? 'Cannot reach the Spring Boot backend on http://localhost:8080.'
        : `Unexpected error (${status})`);
    const apiError = createApiError(message, status, body?.errors);

    const url = error.config?.url ?? '';
    if (status === 401 && !NO_SESSION_URLS.some((u) => url.startsWith(u))) {
      onSessionExpired(message);
    }
    return Promise.reject(apiError);
  }
);

export default api;
