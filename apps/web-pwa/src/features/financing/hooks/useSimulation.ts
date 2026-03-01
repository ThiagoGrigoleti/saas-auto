import { useMutation } from '@tanstack/react-query';
import { api } from '@/lib/axios';
import type { SimulationRequest, SimulationResult } from '../types/simulation';

async function runSimulation(data: SimulationRequest): Promise<SimulationResult[]> {
    const response = await api.post<SimulationResult[]>(
        '/api/finance/finance/simulation',
        data,
    );
    return response.data;
}

export function useSimulation() {
    return useMutation({
        mutationFn: runSimulation,
    });
}
