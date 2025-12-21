import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';
import { AuthResponse } from '../schemas/loginSchema';

interface AuthState {
    user: AuthResponse | null;
    isAuthenticated: boolean;
    tenantId: string | null;

    // Actions
    login: (data: AuthResponse) => void;
    logout: () => void;
    setTenantId: (id: string) => void;
}

export const useAuthStore = create<AuthState>()(
    persist(
        (set) => ({
            user: null,
            isAuthenticated: false,
            tenantId: null,

            login: (data) => set({
                user: data,
                isAuthenticated: true,
                // If the backend sends a default tenant, set it here. 
                // For now, prompt implies we might need to select it or it defaults.
                // We'll trust the User to set it or take from response if available.
                tenantId: data.tenantId || null
            }),

            logout: () => set({
                user: null,
                isAuthenticated: false,
                tenantId: null
            }),

            setTenantId: (id) => set({ tenantId: id }),
        }),
        {
            name: 'auth-storage', // unique name
            storage: createJSONStorage(() => localStorage),
        }
    )
);
