import type { ApiResponse } from '../types/api';

const TOKEN_KEY = 'ff_jwt_token';

export const authBaseUrl =
  import.meta.env.VITE_AUTH_BASE_URL || 'http://localhost:8081';
export const restaurantBaseUrl =
  import.meta.env.VITE_RESTAURANT_BASE_URL || 'http://localhost:8082';

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token: string | null): void {
  if (token) localStorage.setItem(TOKEN_KEY, token);
  else localStorage.removeItem(TOKEN_KEY);
}

export async function apiRequest<T>(
  url: string,
  options: RequestInit = {}
): Promise<T> {
  const token = getToken();
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string> | undefined),
  };

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const res = await fetch(url, { ...options, headers });
  const payload = (await res.json().catch(() => null)) as ApiResponse<T> | null;

  if (res.status === 401 || res.status === 403) {
    setToken(null);
    window.dispatchEvent(new Event('auth:unauthorized'));
    throw new Error(payload?.message || 'Phiên đăng nhập hết hạn hoặc thiếu quyền ROLE_RESTAURANT.');
  }

  if (!res.ok || (payload && payload.success === false)) {
    throw new Error(payload?.message || `Lỗi HTTP ${res.status}`);
  }

  return payload ? payload.data : (undefined as T);
}