import { useMutation } from '@tanstack/react-query';
import { useRouter, useSearchParams } from 'next/navigation';
import { toast } from 'sonner';
import axios from 'axios';

import { api } from '@/lib/axios';
import { isProblemDetail, problemMessage } from '@/lib/errors';
import { useAuthStore } from '../stores/useAuthStore';
import type { LoginFormData, AuthResponse } from '../schemas/loginSchema';

export function useLogin() {
    const router = useRouter();
    const searchParams = useSearchParams();
    const login = useAuthStore((s) => s.login);

    return useMutation({
        mutationFn: async (data: LoginFormData): Promise<AuthResponse> => {
            const response = await api.post<AuthResponse>('/auth/token', {
                username: data.email,
                password: data.password,
            });
            return response.data;
        },

        onSuccess: (data) => {
            login(data);
            toast.success(`Welcome back, ${data.username}`);
            const callbackUrl = searchParams.get('callbackUrl') || '/dashboard';
            router.push(callbackUrl);
        },

        onError: (error: unknown) => {
            if (axios.isAxiosError(error) && error.response?.data) {
                const body = error.response.data;

                if (isProblemDetail(body)) {
                    toast.error(problemMessage(body));
                    return;
                }

                const message =
                    (body as Record<string, unknown>).message ??
                    (body as Record<string, unknown>).error ??
                    'Authentication failed';
                toast.error(String(message));
                return;
            }

            toast.error('Unable to reach the server. Please try again later.');
        },
    });
}
