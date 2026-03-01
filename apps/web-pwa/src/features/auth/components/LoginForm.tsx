"use client";

import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Eye, EyeOff, Loader2, ArrowRight } from 'lucide-react';
import { useState } from 'react';

import { loginSchema, type LoginFormData } from '../schemas/loginSchema';
import { useLogin } from '../hooks/useLogin';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';

export default function LoginForm() {
    const { mutate: loginUser, isPending } = useLogin();
    const [showPassword, setShowPassword] = useState(false);

    const {
        register,
        handleSubmit,
        formState: { errors },
    } = useForm<LoginFormData>({
        resolver: zodResolver(loginSchema),
        defaultValues: { email: '', password: '' },
    });

    const onSubmit = (data: LoginFormData) => loginUser(data);

    return (
        <div className="w-full max-w-md">
            <div className="mb-8 text-center">
                <div className="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-primary">
                    <span className="text-2xl font-bold text-white">N</span>
                </div>
                <h1 className="text-xl font-semibold tracking-tight text-foreground">
                    Sign in to Nova Motors
                </h1>
                <p className="mt-1 text-sm text-muted">
                    Enter your credentials to access the platform
                </p>
            </div>

            <div className="rounded-2xl border border-border bg-card p-8 shadow-sm">
                <form onSubmit={handleSubmit(onSubmit)} className="space-y-5">
                    <div className="space-y-1.5">
                        <Label htmlFor="email">Email address</Label>
                        <Input
                            id="email"
                            type="email"
                            placeholder="you@novamotors.com"
                            autoComplete="email"
                            autoFocus
                            aria-invalid={!!errors.email}
                            {...register('email')}
                        />
                        {errors.email && (
                            <p className="text-[13px] text-destructive">{errors.email.message}</p>
                        )}
                    </div>

                    <div className="space-y-1.5">
                        <div className="flex items-center justify-between">
                            <Label htmlFor="password">Password</Label>
                            <button
                                type="button"
                                tabIndex={-1}
                                className="inline-flex h-12 items-center rounded-lg px-2 text-xs font-medium text-muted hover:text-foreground transition-colors"
                            >
                                Forgot password?
                            </button>
                        </div>
                        <div className="relative">
                            <Input
                                id="password"
                                type={showPassword ? 'text' : 'password'}
                                placeholder="Enter your password"
                                autoComplete="current-password"
                                aria-invalid={!!errors.password}
                                className="pr-12"
                                {...register('password')}
                            />
                            <button
                                type="button"
                                tabIndex={-1}
                                onClick={() => setShowPassword((v) => !v)}
                                className="absolute right-1 top-1/2 flex h-12 w-12 -translate-y-1/2 items-center justify-center rounded-lg text-muted hover:text-foreground transition-colors"
                                aria-label={showPassword ? 'Hide password' : 'Show password'}
                            >
                                {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
                            </button>
                        </div>
                        {errors.password && (
                            <p className="text-[13px] text-destructive">{errors.password.message}</p>
                        )}
                    </div>

                    <Button type="submit" disabled={isPending} className="w-full">
                        {isPending ? (
                            <>
                                <Loader2 size={18} className="mr-2 animate-spin" />
                                Signing in
                            </>
                        ) : (
                            <>
                                Sign In
                                <ArrowRight size={18} className="ml-2" />
                            </>
                        )}
                    </Button>
                </form>
            </div>

            <p className="mt-6 text-center text-xs text-muted-foreground">
                {new Date().getFullYear()} Nova Motors. All rights reserved.
            </p>
        </div>
    );
}
