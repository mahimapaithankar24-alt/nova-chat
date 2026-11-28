import axios, { AxiosError } from 'axios';
import type { AuthResponse } from '../types';

export const tokens = {
  get access() { return localStorage.getItem('nova.accessToken'); },
  get refresh() { return localStorage.getItem('nova.refreshToken'); },
  save(r: AuthResponse) {
    localStorage.setItem('nova.accessToken', r.accessToken);
    localStorage.setItem('nova.refreshToken', r.refreshToken);
  },
  clear() {
    localStorage.removeItem('nova.accessToken');
    localStorage.removeItem('nova.refreshToken');
  },
};

export const api = axios.create({ baseURL: '/api' });

api.interceptors.request.use((config) => {
  const token = tokens.access;
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

let refreshing: Promise<string | null> | null = null;

/** Exchanges the refresh token once, even if several requests fail at the same time. */
export function refreshAccessToken(): Promise<string | null> {
  if (!refreshing) {
    const refreshToken = tokens.refresh;
    refreshing = (refreshToken
      ? axios.post<AuthResponse>('/api/auth/refresh', { refreshToken })
          .then((r) => { tokens.save(r.data); return r.data.accessToken; })
          .catch(() => { tokens.clear(); return null; })
      : Promise.resolve(null)
    ).finally(() => { refreshing = null; });
  }
  return refreshing;
}

api.interceptors.response.use(undefined, async (error: AxiosError) => {
  const original = error.config as (typeof error.config & { _retry?: boolean }) | undefined;
  if (error.response?.status === 401 && original && !original._retry && !original.url?.startsWith('/auth/')) {
    original._retry = true;
    const token = await refreshAccessToken();
    if (token) {
      original.headers.Authorization = `Bearer ${token}`;
      return api(original);
    }
    window.dispatchEvent(new Event('nova:logout'));
  }
  return Promise.reject(error);
});

export function errorMessage(e: unknown, fallback = 'Something went wrong'): string {
  if (axios.isAxiosError(e)) {
    const data = e.response?.data as { message?: string; fieldErrors?: Record<string, string> } | undefined;
    if (data?.fieldErrors) return Object.entries(data.fieldErrors).map(([k, v]) => `${k}: ${v}`).join(', ');
    return data?.message ?? fallback;
  }
  return e instanceof Error ? e.message : fallback;
}
