import axios from 'axios';
import { useAuthStore } from '../features/auth/stores/useAuthStore';

// Create instance
export const api = axios.create({
    baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api', // Default local backend
    headers: {
        'Content-Type': 'application/json',
    },
});

// Request Interceptor
api.interceptors.request.use(
    (config) => {
        // 1. Get State from Zustand (Reading outside hook is valid in Zustand)
        const store = useAuthStore.getState();
        const token = store.user?.token;
        const tenantId = store.tenantId;

        // 2. Inject Token
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }

        // 3. Inject Tenant ID
        if (tenantId) {
            config.headers['X-Tenant-ID'] = tenantId;
        }

        return config;
    },
    (error) => Promise.reject(error)
);

// Response Interceptor
api.interceptors.response.use(
    (response) => response,
    (error) => {
        // Handle 401 Unauthorized globally
        if (error.response?.status === 401) {
            useAuthStore.getState().logout();
            // Redirect logic can go here or be handled by the Router (via useEffect in layout)
            if (typeof window !== 'undefined') {
                window.location.href = '/login';
            }
        }
        return Promise.reject(error);
    }
);
