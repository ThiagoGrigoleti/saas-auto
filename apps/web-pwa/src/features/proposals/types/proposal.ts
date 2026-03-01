import type { Lead } from '@/features/leads/types/lead';
import type { Vehicle } from '@/features/inventory/types/vehicle';
import type { SimulationResult } from '@/features/financing/types/simulation';

export interface ProposalDraft {
    lead: Lead | null;
    vehicle: Vehicle | null;
    downPayment: number;
    selectedScenario: SimulationResult | null;
}

export interface ProposalRequest {
    storeName: string;
    customerName: string;
    customerDocument: string;
    customerPhone: string;
    vehicleMake: string;
    vehicleModel: string;
    vehicleYear: string;
    vehiclePrice: number;
    downPayment: number;
    installments: number;
    interestRate: number;
    monthlyInstallment: number;
}

export const PROPOSAL_STEPS = [
    { title: 'Client', description: 'Select lead' },
    { title: 'Vehicle', description: 'Choose vehicle' },
    { title: 'Financing', description: 'Run simulation' },
    { title: 'Review', description: 'Generate proposal' },
] as const;
