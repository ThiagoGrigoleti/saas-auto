import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';
import type { VehicleFormData } from '../schemas/vehicleSchema';

type DraftData = Partial<VehicleFormData>;

interface VehicleDraftState {
    step: number;
    draft: DraftData;
    setStep: (step: number) => void;
    updateDraft: (data: DraftData) => void;
    clearDraft: () => void;
}

const INITIAL_STATE: Pick<VehicleDraftState, 'step' | 'draft'> = {
    step: 0,
    draft: {},
};

export const useVehicleDraftStore = create<VehicleDraftState>()(
    persist(
        (set) => ({
            ...INITIAL_STATE,

            setStep: (step) => set({ step }),

            updateDraft: (data) =>
                set((state) => ({ draft: { ...state.draft, ...data } })),

            clearDraft: () => set({ ...INITIAL_STATE }),
        }),
        {
            name: 'nova-motors-vehicle-draft',
            storage: createJSONStorage(() => localStorage),
        },
    ),
);
