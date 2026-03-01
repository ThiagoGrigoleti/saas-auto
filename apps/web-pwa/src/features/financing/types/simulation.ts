export interface SimulationRequest {
    vehicleValue: number;
    downPayment: number;
    terms: number[];
}

export interface SimulationResult {
    bankName: string;
    tableName: string;
    term: number;
    monthlyInstallment: number;
    totalCommission: number;
    bestProfit: boolean;
    bestInstallment: boolean;
}

export const TERM_OPTIONS = [12, 24, 36, 48, 60] as const;
