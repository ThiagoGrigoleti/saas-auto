import axios from 'axios';
import { useAuthStore } from '../features/auth/stores/useAuthStore';


export const api = axios.create({
    baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api',
    headers: {
        'Content-Type': 'application/json',
    },
});


api.interceptors.request.use(
    (config) => {

        const store = useAuthStore.getState();
        const token = store.user?.token;
        const tenantId = store.tenantId;


        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }


        if (tenantId) {
            config.headers['X-Tenant-ID'] = tenantId;
        }

        return config;
    },
    (error) => Promise.reject(error)
);


api.interceptors.response.use(
    (response) => response,
    (error) => {

        if (error.response?.status === 401) {
            useAuthStore.getState().logout();

            if (typeof window !== 'undefined') {
                window.location.href = '/login';
            }
        }
        return Promise.reject(error);
    }
);
