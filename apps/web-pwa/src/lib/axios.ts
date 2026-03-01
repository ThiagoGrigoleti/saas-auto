import axios, { type InternalAxiosRequestConfig, type AxiosError } from 'axios';
import { useAuthStore } from '@/features/auth/stores/useAuthStore';
import { clearSessionCookie } from '@/lib/session';

export const api = axios.create({
    baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080',
    headers: { 'Content-Type': 'application/json' },
    timeout: 15_000,
});

api.interceptors.request.use(
    (config: InternalAxiosRequestConfig) => {
        const { accessToken, tenantId } = useAuthStore.getState();

        if (accessToken) {
            config.headers.Authorization = `Bearer ${accessToken}`;
        }
        if (tenantId) {
            config.headers['X-Tenant-ID'] = tenantId;
        }

        return config;
    },
    (error) => Promise.reject(error),
);

api.interceptors.response.use(
    (response) => response,
    (error: AxiosError) => {
        if (error.response?.status === 401) {
            const store = useAuthStore.getState();

            if (store.isAuthenticated) {
                clearSessionCookie();
                store.logout();
                if (typeof globalThis.window !== 'undefined') {
                    globalThis.window.location.href = '/login';
                }
            }
        }
        return Promise.reject(error);
    },
);
