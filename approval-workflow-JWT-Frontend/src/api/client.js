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
let csrfToken = null;
let csrfPromise = null;

export function setCsrfToken(token) {
  csrfToken = token || null;
}

export function clearCsrfToken() {
  csrfToken = null;
}

async function ensureCsrfToken() {
  if (csrfToken) return csrfToken;
  if (!csrfPromise) {
    csrfPromise = axios
      .get(`${normalizedBaseUrl}/auth/csrf`, { withCredentials: true })
      .then((res) => {
        const token = res?.data?.data?.token ?? res?.data?.token ?? null;
        csrfToken = token;
        return csrfToken;
      })
      .catch(() => null)
      .finally(() => {
        csrfPromise = null;
      });
  }
  return csrfPromise;
}

api.interceptors.request.use(async (config) => {
  const method = String(config.method || '').toLowerCase();
  const isAuthCall = String(config.url || '').includes('/auth/');
  config.headers = config.headers || {};

  if (UNSAFE.includes(method) && !isAuthCall) {
    const token = csrfToken || (await ensureCsrfToken());
    if (token && !config.headers['X-XSRF-TOKEN']) {
      config.headers['X-XSRF-TOKEN'] = token;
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
  (response) => {
    const bodyToken = response?.data?.data?.token;
    if (typeof bodyToken === 'string' && response?.config?.url?.includes('/auth/csrf')) {
      csrfToken = bodyToken;
    }
    return response.data;
  },
  async (error) => {
    const originalConfig = error.config;
    const status = error.response?.status ?? 0;
    const body = error.response?.data;
    const message =
      body?.message ??
      (status === 0
        ? 'Cannot reach the Spring Boot backend.'
        : `Unexpected error (${status})`);

    if (status === 403 && originalConfig && !originalConfig._csrfRetried) {
      originalConfig._csrfRetried = true;
      csrfToken = null;
      const freshToken = await ensureCsrfToken();
      if (freshToken) {
        originalConfig.headers = originalConfig.headers || {};
        originalConfig.headers['X-XSRF-TOKEN'] = freshToken;
        return api.request(originalConfig);
      }
    }

    const apiError = createApiError(message, status, body?.errors);

    const url = originalConfig?.url ?? '';
    if (status === 401 && !NO_SESSION_URLS.some((u) => url.startsWith(u))) {
      onSessionExpired(message);
    }
    return Promise.reject(apiError);
  }
);

export default api;