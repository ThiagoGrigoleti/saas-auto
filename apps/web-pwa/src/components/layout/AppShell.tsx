"use client";

import Link from 'next/link';
import { usePathname, useRouter } from 'next/navigation';
import { LayoutDashboard, Car, Users, Calculator, FileText, LogOut } from 'lucide-react';
import { useAuthStore } from '@/features/auth/stores/useAuthStore';
import { cn } from '@/lib/cn';

const NAV_ITEMS = [
    { href: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { href: '/inventory', label: 'Inventory', icon: Car },
    { href: '/leads', label: 'Leads', icon: Users },
    { href: '/financing', label: 'Financing', icon: Calculator },
    { href: '/proposals/new', label: 'Proposals', icon: FileText },
];

export function AppShell({ children }: { children: React.ReactNode }) {
    const pathname = usePathname();
    const router = useRouter();
    const { username, logout, isAuthenticated } = useAuthStore();

    if (!isAuthenticated) return null;

    const handleLogout = () => {
        logout();
        router.push('/login');
    };

    return (
        <div className="flex min-h-screen">
            <aside className="flex w-60 flex-col border-r border-border bg-card">
                <div className="flex h-16 items-center gap-3 border-b border-border px-6">
                    <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary">
                        <span className="text-sm font-bold text-white">N</span>
                    </div>
                    <span className="text-sm font-semibold text-foreground">Nova Motors</span>
                </div>

                <nav className="flex-1 space-y-1 p-3">
                    {NAV_ITEMS.map((item) => {
                        const active = pathname === item.href || pathname.startsWith(item.href + '/');
                        return (
                            <Link
                                key={item.href}
                                href={item.href}
                                className={cn(
                                    'flex h-12 items-center gap-3 rounded-lg px-3 text-sm font-medium transition-colors',
                                    active
                                        ? 'bg-primary/10 text-primary'
                                        : 'text-muted hover:bg-background hover:text-foreground'
                                )}
                            >
                                <item.icon size={18} />
                                {item.label}
                            </Link>
                        );
                    })}
                </nav>

                <div className="border-t border-border p-3">
                    <div className="flex items-center justify-between rounded-lg px-3 py-2">
                        <span className="truncate text-sm font-medium text-foreground">
                            {username}
                        </span>
                        <button
                            onClick={handleLogout}
                            className="flex h-12 w-12 items-center justify-center rounded-lg text-muted hover:bg-background hover:text-destructive transition-colors"
                        >
                            <LogOut size={16} />
                        </button>
                    </div>
                </div>
            </aside>

            <main className="flex-1">{children}</main>
        </div>
    );
}
