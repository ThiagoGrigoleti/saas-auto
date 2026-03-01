"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { Button } from "@/components/ui/button";

export default function AuthenticatedError({
    error,
    reset,
}: {
    error: Error & { digest?: string };
    reset: () => void;
}) {
    const router = useRouter();

    useEffect(() => {
        if (process.env.NODE_ENV === "development") {
            console.error(error);
        }
    }, [error]);

    return (
        <div className="flex min-h-screen items-center justify-center bg-background p-6">
            <div className="w-full max-w-md space-y-6 text-center">
                <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-destructive/10">
                    <span className="text-2xl font-bold text-destructive">!</span>
                </div>
                <div className="space-y-2">
                    <h1 className="text-xl font-semibold text-foreground">
                        Something went wrong
                    </h1>
                    <p className="text-sm text-muted">
                        An unexpected error occurred. Please try again or go back to the dashboard.
                    </p>
                </div>
                <div className="flex gap-3">
                    <Button variant="outline" onClick={() => router.push("/dashboard")} className="flex-1">
                        Dashboard
                    </Button>
                    <Button onClick={reset} className="flex-1">
                        Try again
                    </Button>
                </div>
            </div>
        </div>
    );
}
