"use client";

import { useAuthStore } from "@/features/auth/stores/useAuthStore";
import { useRouter } from "next/navigation";
import { LogOut, Building2, Shield } from "lucide-react";
import { Button } from "@/components/ui/button";

export default function DashboardPage() {
    const { username, roles, isAuthenticated, logout, tenantId } =
        useAuthStore();
    const router = useRouter();

    if (!isAuthenticated) return null;

    const handleLogout = () => {
        logout();
        router.push("/login");
    };

    return (
        <div className="min-h-screen bg-background p-6">
            <div className="mx-auto max-w-3xl">
                <div className="flex items-center justify-between">
                    <h1 className="text-xl font-semibold text-foreground">Dashboard</h1>
                    <Button
                        variant="destructive"
                        size="sm"
                        onClick={handleLogout}
                    >
                        <LogOut size={16} className="mr-2" />
                        Logout
                    </Button>
                </div>

                <div className="mt-6 rounded-2xl border border-border bg-card p-6 shadow-sm">
                    <p className="text-foreground">
                        Welcome back,{" "}
                        <span className="font-semibold">{username}</span>
                    </p>

                    <div className="mt-4 space-y-3">
                        <div className="flex items-center gap-3 rounded-lg bg-background p-4">
                            <Building2 size={18} className="text-muted" />
                            <div>
                                <p className="text-xs font-medium text-muted">Tenant</p>
                                <p className="text-sm font-semibold text-foreground">
                                    {tenantId || "Not selected"}
                                </p>
                            </div>
                        </div>
                        <div className="flex items-center gap-3 rounded-lg bg-background p-4">
                            <Shield size={18} className="text-muted" />
                            <div>
                                <p className="text-xs font-medium text-muted">Roles</p>
                                <p className="text-sm font-semibold text-foreground">
                                    {roles.join(", ")}
                                </p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}
