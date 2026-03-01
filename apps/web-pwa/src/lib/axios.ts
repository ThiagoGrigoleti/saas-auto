import axios, { type InternalAxiosRequestConfig, type AxiosError } from 'axios';
import { toast } from 'sonner';
import { useAuthStore } from '@/features/auth/stores/useAuthStore';
import { clearSessionCookie } from '@/lib/session';
import { extractErrorMessage } from '@/lib/errors';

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
    async (error: AxiosError) => {
        if (error.response?.status === 401) {
            const store = useAuthStore.getState();

            if (store.isAuthenticated) {
                clearSessionCookie();
                store.logout();
                if (typeof globalThis.window !== 'undefined') {
                    globalThis.window.location.href = '/login';
                }
            }
            return Promise.reject(error);
        }

        if (error.response && error.response.status >= 400) {
            let payload = error.response.data;

            if (payload instanceof Blob) {
                try {
                    const text = await payload.text();
                    payload = JSON.parse(text);
                } catch {
                    payload = null;
                }
            }

            const message = extractErrorMessage(payload);
            toast.error(message ?? `Request failed (${error.response.status})`);
            return Promise.reject(error);
        }

        if (error.code === 'ECONNABORTED' || !error.response) {
            toast.error('Unable to reach the server. Please try again later.');
        }

        return Promise.reject(error);
    },
);
