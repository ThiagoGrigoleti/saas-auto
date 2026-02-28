import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';

interface AuthState {
    accessToken: string | null;
    username: string | null;
    roles: string[];
    isAuthenticated: boolean;
    tenantId: string | null;
    login: (data: { access_token: string; username: string; roles: string[]; tenant_id: string }) => void;
    logout: () => void;
    setTenantId: (id: string) => void;
}

export const useAuthStore = create<AuthState>()(
    persist(
        (set) => ({
            accessToken: null,
            username: null,
            roles: [],
            isAuthenticated: false,
            tenantId: null,

            login: (data) => set({
                accessToken: data.access_token,
                username: data.username,
                roles: data.roles,
                isAuthenticated: true,
                tenantId: data.tenant_id || null,
            }),

            logout: () => set({
                accessToken: null,
                username: null,
                roles: [],
                isAuthenticated: false,
                tenantId: null,
            }),

            setTenantId: (id) => set({ tenantId: id }),
        }),
        {
            name: 'auth-storage',
            storage: createJSONStorage(() => localStorage),
        }
    )
);
