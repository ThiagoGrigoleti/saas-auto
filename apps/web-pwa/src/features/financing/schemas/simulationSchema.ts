import { z } from 'zod';
import { TERM_OPTIONS } from '../types/simulation';

export const simulationSchema = z.object({
    vehicleValue: z
        .number({ message: 'Required' })
        .positive('Must be greater than 0'),
    downPayment: z
        .number({ message: 'Required' })
        .min(0, 'Cannot be negative'),
    terms: z
        .array(z.number())
        .min(1, 'Select at least one term'),
});

export type SimulationFormData = z.infer<typeof simulationSchema>;

export const DEFAULT_SIMULATION: SimulationFormData = {
    vehicleValue: 0,
    downPayment: 0,
    terms: [...TERM_OPTIONS],
};
