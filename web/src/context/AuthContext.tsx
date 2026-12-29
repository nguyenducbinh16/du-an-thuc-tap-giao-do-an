import React, { createContext, useContext, useEffect, useState } from 'react';
import type { AuthUser } from '../types/api';
import { apiRequest, authBaseUrl, getToken, setToken } from '../services/http';

interface AuthContextValue {
  token: string | null;
  user: AuthUser | null;
  loading: boolean;
  login: (email: string, password: string) => Promise<void>;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

function decodeJwtPayload(token: string): Record<string, unknown> | null {
  try {
    const part = token.split('.')[1];
    const normalized = part.replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(normalized));
  } catch {
    return null;
  }
}

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [token, setTokenState] = useState<string | null>(() => getToken());
  const [user, setUser] = useState<AuthUser | null>(null);
  const [loading, setLoading] = useState<boolean>(false);

  const loadMe = async (activeToken: string) => {
    const claims = decodeJwtPayload(activeToken);
    const roleFromClaim = String(claims?.role || '');
    try {
      const me = await apiRequest<AuthUser>(`${authBaseUrl}/api/v1/users/me`);
      setUser({ ...me, role: me.role || roleFromClaim });
    } catch {
      setUser({
        id: Number(claims?.userId || 0),
        email: String(claims?.sub || ''),
        role: roleFromClaim,
      });
    }
  };

  useEffect(() => {
    if (token) {
      loadMe(token).catch(() => setTokenState(null));
    }
    const onUnauthorized = () => {
      setTokenState(null);
      setUser(null);
    };
    window.addEventListener('auth:unauthorized', onUnauthorized);
    return () => window.removeEventListener('auth:unauthorized', onUnauthorized);
  }, [token]);

  const login = async (email: string, password: string) => {
    setLoading(true);
    try {
      const data = await apiRequest<{ token: string }>(`${authBaseUrl}/api/v1/auth/login`, {
        method: 'POST',
        body: JSON.stringify({ email, password }),
      });
      setToken(data.token);
      setTokenState(data.token);
      await loadMe(data.token);
    } finally {
      setLoading(false);
    }
  };

  const logout = async () => {
    try {
      await apiRequest<void>(`${authBaseUrl}/api/v1/auth/logout`, { method: 'POST' });
    } catch {
      // JWT stateless: vẫn xóa token phía client
    } finally {
      setToken(null);
      setTokenState(null);
      setUser(null);
    }
  };

  return (
    <AuthContext.Provider value={{ token, user, loading, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}