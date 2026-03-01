"use client";

import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { Toaster } from 'sonner';
import { useState } from 'react';

export default function AppProvider({ children }: { children: React.ReactNode }) {
    const [queryClient] = useState(() => new QueryClient({
        defaultOptions: {
            queries: {
                staleTime: 60_000,
            },
        },
    }));

    return (
        <QueryClientProvider client={queryClient}>
            {children}
            <Toaster
                position="top-right"
                toastOptions={{
                    classNames: {
                        toast: 'border border-border bg-card text-foreground shadow-lg',
                        title: 'text-sm font-medium',
                        description: 'text-xs text-muted',
                        error: 'border-destructive/30 bg-destructive/5 text-destructive',
                        success: 'border-success/30 bg-success/5 text-success',
                    },
                }}
            />
        </QueryClientProvider>
    );
}
