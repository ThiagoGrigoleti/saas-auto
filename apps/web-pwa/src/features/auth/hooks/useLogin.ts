import { useMutation } from '@tanstack/react-query';
import { useRouter } from 'next/navigation';
import { toast } from 'sonner';
import { api } from '@/lib/axios';
import { useAuthStore } from '../stores/useAuthStore';
import { LoginFormData, AuthResponse } from '../schemas/loginSchema';
import axios from 'axios';

export function useLogin() {
    const router = useRouter();
    const login = useAuthStore((state) => state.login);

    return useMutation({
        mutationFn: async (data: LoginFormData) => {
            const response = await api.post<AuthResponse>('/auth/login', data);
            return response.data;
        },
        onSuccess: (data) => {
            login(data);
            toast.success(`Welcome back, ${data.username}!`);
            router.push('/dashboard');
        },
        onError: (error) => {
            if (axios.isAxiosError(error) && error.response?.data) {
                // Safe access to error message
                const message = error.response.data.message || 'Authentication failed';
                toast.error(message);
            } else {
                toast.error('An unexpected error occurred. Please try again.');
            }
        },
    });
}
