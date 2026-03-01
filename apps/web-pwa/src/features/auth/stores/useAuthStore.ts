import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';
import { setSessionCookie, clearSessionCookie } from '@/lib/session';

interface AuthState {
    accessToken: string | null;
    username: string | null;
    roles: string[];
    tenantId: string | null;
    expiresAt: number | null;
    isAuthenticated: boolean;

    login: (data: {
        access_token: string;
        username: string;
        roles: string[];
        tenant_id: string;
        expires_in: number;
    }) => void;
    logout: () => void;
    setTenantId: (id: string) => void;
    isTokenValid: () => boolean;
}

const INITIAL_STATE: Pick<AuthState, 'accessToken' | 'username' | 'roles' | 'tenantId' | 'expiresAt' | 'isAuthenticated'> = {
    accessToken: null,
    username: null,
    roles: [],
    tenantId: null,
    expiresAt: null,
    isAuthenticated: false,
};

export const useAuthStore = create<AuthState>()(
    persist(
        (set, get) => ({
            ...INITIAL_STATE,

            login: (data) => {
                setSessionCookie(data.access_token, data.expires_in);
                set({
                    accessToken: data.access_token,
                    username: data.username,
                    roles: data.roles,
                    tenantId: data.tenant_id || null,
                    expiresAt: Date.now() + data.expires_in * 1000,
                    isAuthenticated: true,
                });
            },

            logout: () => {
                clearSessionCookie();
                set({ ...INITIAL_STATE });
            },

            setTenantId: (id) => set({ tenantId: id }),

            isTokenValid: () => {
                const { accessToken, expiresAt } = get();
                if (!accessToken || !expiresAt) return false;
                return Date.now() < expiresAt;
            },
        }),
        {
            name: 'nova-motors-auth',
            storage: createJSONStorage(() => localStorage),
            partialize: (state) => ({
                accessToken: state.accessToken,
                username: state.username,
                roles: state.roles,
                tenantId: state.tenantId,
                expiresAt: state.expiresAt,
                isAuthenticated: state.isAuthenticated,
            }),
        },
    ),
);
