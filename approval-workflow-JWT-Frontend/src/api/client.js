import axios from 'axios';

export function createApiError(message, status, errors = {}) {
  const apiError = new Error(message);
  apiError.status = status;
  apiError.errors = errors || {};
  apiError.fieldErrors = () => apiError.errors;
  return apiError;
}

const rawBaseUrl = import.meta.env.VITE_API_BASE_URL || '/api';
const normalizedBaseUrl = rawBaseUrl.replace(/\/+$/, '');

const api = axios.create({
  baseURL: normalizedBaseUrl,
  withCredentials: true,
  xsrfCookieName: 'XSRF-TOKEN',
  xsrfHeaderName: 'X-XSRF-TOKEN',
});

const UNSAFE = ['post', 'put', 'patch', 'delete'];
let csrfAttempted = false;

api.interceptors.request.use(async (config) => {
  const method = String(config.method || '').toLowerCase();
  const isAuthCall = String(config.url || '').includes('/auth/');
  if (
    UNSAFE.includes(method) &&
    !isAuthCall &&
    !csrfAttempted &&
    !document.cookie.includes('XSRF-TOKEN=')
  ) {
    csrfAttempted = true;
    try {
      await axios.get(`${normalizedBaseUrl}/auth/csrf`, { withCredentials: true });
    } catch {
      // Backend does not expose /auth/csrf; continue without blocking request
    }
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
        ? 'Cannot reach the Spring Boot backend.'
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