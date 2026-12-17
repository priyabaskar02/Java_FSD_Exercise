import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { auth, userApi, unwrap } from '../api/endpoints.js';
import { setSessionExpiredHandler } from '../api/client.js';
import { useToast } from '../components/Toast.jsx';
import { getUserRoles, isAdmin } from '../utils/roles.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();
  const toast = useToast();

  const loadProfile = useCallback(async () => {
    const res = await userApi.profile();
    let profile = unwrap(res) || {};

    // Fallback to dashboard endpoint if profile lacks name or roles
    if (!profile.name || (!profile.roles && !profile.role)) {
      try {
        const dashRes = await userApi.dashboard();
        const dash = unwrap(dashRes) || {};
        profile = { ...dash, ...profile };
      } catch {
        // Keep profile data if dashboard call fails
      }
    }

    setUser(profile);
    return profile;
  }, []);

  useEffect(() => {
    auth.csrf()
      .then(() => loadProfile())
      .catch(() => setUser(null))
      .finally(() => setLoading(false));
  }, [loadProfile]);

  useEffect(() => {
    setSessionExpiredHandler((message) => {
      setUser(null);
      toast.show(`${message || 'Session expired'}. Please log in again.`, 'error');
      navigate('/login', { replace: true });
    });
  }, [navigate, toast]);

  const login = useCallback(async (email, password) => {
    await auth.csrf();
    await auth.login(email, password);
    return await loadProfile();
  }, [loadProfile]);

  const logout = useCallback(async () => {
    try {
      await auth.logout();
    } catch {
      // Clear local state even if backend cookie already cleared
    } finally {
      setUser(null);
      navigate('/login', { replace: true });
    }
  }, [navigate]);

  const value = useMemo(() => ({
    user,
    roles: getUserRoles(user),
    admin: isAdmin(user),
    loading,
    login,
    logout,
    refreshProfile: loadProfile,
  }), [user, loading, login, logout, loadProfile]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}