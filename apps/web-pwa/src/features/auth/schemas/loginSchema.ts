import { z } from 'zod';

export const loginSchema = z.object({
    email: z
        .string()
        .min(1, 'Email is required')
        .email('Enter a valid email address'),
    password: z
        .string()
        .min(6, 'Password must be at least 6 characters')
        .max(128, 'Password is too long'),
});

export type LoginFormData = z.infer<typeof loginSchema>;

export const authResponseSchema = z.object({
    access_token: z.string(),
    token_type: z.string(),
    expires_in: z.number(),
    username: z.string(),
    roles: z.array(z.string()),
    tenant_id: z.string(),
});

export type AuthResponse = z.infer<typeof authResponseSchema>;
