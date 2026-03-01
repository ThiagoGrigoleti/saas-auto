import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { Lead } from '@/features/leads/types/lead';
import type { Vehicle } from '@/features/inventory/types/vehicle';
import type { SimulationResult } from '@/features/financing/types/simulation';

interface ProposalDraftState {
    step: number;
    lead: Lead | null;
    vehicle: Vehicle | null;
    downPayment: number;
    selectedScenario: SimulationResult | null;
    setStep: (step: number) => void;
    setLead: (lead: Lead) => void;
    setVehicle: (vehicle: Vehicle) => void;
    setDownPayment: (value: number) => void;
    setSelectedScenario: (scenario: SimulationResult) => void;
    reset: () => void;
}

const INITIAL_STATE = {
    step: 0,
    lead: null,
    vehicle: null,
    downPayment: 0,
    selectedScenario: null,
};

export const useProposalDraftStore = create<ProposalDraftState>()(
    persist(
        (set) => ({
            ...INITIAL_STATE,
            setStep: (step) => set({ step }),
            setLead: (lead) => set({ lead }),
            setVehicle: (vehicle) => set({ vehicle }),
            setDownPayment: (downPayment) => set({ downPayment }),
            setSelectedScenario: (selectedScenario) => set({ selectedScenario }),
            reset: () => set(INITIAL_STATE),
        }),
        {
            name: 'proposal-draft',
            partialize: (state) => ({
                step: state.step,
                lead: state.lead,
                vehicle: state.vehicle,
                downPayment: state.downPayment,
                selectedScenario: state.selectedScenario,
            }),
        },
    ),
);
