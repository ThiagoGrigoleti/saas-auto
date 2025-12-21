"use client";

import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { loginSchema, LoginFormData } from '../schemas/loginSchema';
import { useLogin } from '../hooks/useLogin';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';

export default function LoginForm() {
    // 1. Logic extracted to Hook
    const { mutate: loginUser, isPending } = useLogin();

    const {
        register,
        handleSubmit,
        formState: { errors },
    } = useForm<LoginFormData>({
        resolver: zodResolver(loginSchema),
    });

    const onSubmit = (data: LoginFormData) => {
        loginUser(data);
    };

    return (
        <div className="w-full max-w-sm p-6 bg-white rounded-xl shadow-lg border border-slate-100">
            <h2 className="text-2xl font-bold text-center text-slate-900 mb-6">Nova Motors</h2>

            <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
                {/* Username */}
                <div className="space-y-2">
                    <Label htmlFor="username">Username</Label>
                    <Input
                        id="username"
                        placeholder="admin"
                        {...register('username')}
                    />
                    {errors.username && (
                        <p className="text-red-500 text-xs">{errors.username.message}</p>
                    )}
                </div>

                {/* Password */}
                <div className="space-y-2">
                    <Label htmlFor="password">Password</Label>
                    <Input
                        id="password"
                        type="password"
                        placeholder="••••••"
                        {...register('password')}
                    />
                    {errors.password && (
                        <p className="text-red-500 text-xs">{errors.password.message}</p>
                    )}
                </div>

                {/* Submit */}
                <Button
                    type="submit"
                    disabled={isPending}
                    className="w-full"
                >
                    {isPending ? 'Signing In...' : 'Sign In'}
                </Button>
            </form>

            <p className="mt-4 text-center text-xs text-slate-500">
                Protected by Protocol Fortress
            </p>
        </div>
    );
}
