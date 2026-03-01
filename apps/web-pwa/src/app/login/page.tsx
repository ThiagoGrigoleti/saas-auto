import { Suspense } from 'react';
import LoginForm from '@/features/auth/components/LoginForm';

export const metadata = {
    title: 'Sign In — Nova Motors',
};

export default function LoginPage() {
    return (
        <main className="flex min-h-screen items-center justify-center bg-background px-4">
            <Suspense>
                <LoginForm />
            </Suspense>
        </main>
    );
}
