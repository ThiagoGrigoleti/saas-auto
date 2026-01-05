import { z } from 'zod';

export const loginSchema = z.object({
    username: z.string().min(1, 'Username is required'), // Usually email, but system uses username in some parts? Sticking to prompt "username" or generic.
    password: z.string().min(6, 'Password must be at least 6 characters'),
});

export type LoginFormData = z.infer<typeof loginSchema>;

export const authResponseSchema = z.object({
    token: z.string(),
    type: z.string(),
    username: z.string(),
    roles: z.array(z.string()),
    tenantId: z.string().optional(), // In a real scenario, this might come from the user profile or selected tenant
});

export type AuthResponse = z.infer<typeof authResponseSchema>;
