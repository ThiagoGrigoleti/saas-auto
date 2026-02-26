"use client";

import { useAuthStore } from "@/features/auth/stores/useAuthStore";
import { useRouter } from "next/navigation";
import { useEffect } from "react";

export default function DashboardPage() {
    const { username, roles, isAuthenticated, logout, tenantId } = useAuthStore();
    const router = useRouter();

    useEffect(() => {
        if (!isAuthenticated) {
            router.push("/login");
        }
    }, [isAuthenticated, router]);

    return (
        <div className="p-8">
            <h1 className="text-3xl font-bold mb-4">Dashboard</h1>
            <div className="bg-white p-6 rounded-lg shadow">
                <p className="text-gray-700 mb-2">Welcome back, <span className="font-semibold">{username}</span>!</p>
                <div className="p-4 bg-blue-50 rounded mb-4">
                    <p className="text-sm text-blue-800">Tenant ID: {tenantId || "Not Selected"}</p>
                    <p className="text-sm text-blue-800">Roles: {roles.join(", ")}</p>
                </div>

                <button
                    onClick={() => {
                        logout();
                        router.push("/login");
                    }}
                    className="px-4 py-2 bg-red-600 text-white rounded hover:bg-red-700"
                >
                    Logout
                </button>
            </div>
        </div>
    );
}
