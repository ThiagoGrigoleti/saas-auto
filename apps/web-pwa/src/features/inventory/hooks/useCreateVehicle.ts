import { useMutation, useQueryClient } from '@tanstack/react-query';
import { api } from '@/lib/axios';
import type { Vehicle } from '../types/vehicle';
import type { VehicleFormData } from '../schemas/vehicleSchema';

function toPayload(data: VehicleFormData) {
    return {
        make: data.make,
        model: data.model,
        version: data.version || null,
        manufacturingYear: data.manufacturingYear,
        modelYear: data.modelYear,
        color: data.color,
        fuelType: data.fuelType,
        transmission: data.transmission,
        mileage: data.mileage,
        plate: data.plate.toUpperCase(),
        chassis: data.chassis.toUpperCase(),
        price: data.price,
        acquisitionCost: data.acquisitionCost || null,
        estimatedReconCost: data.estimatedReconCost || null,
        classification: data.classification || null,
        status: data.status || 'AVAILABLE',
    };
}

export function useCreateVehicle() {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: async (data: VehicleFormData): Promise<Vehicle> => {
            const response = await api.post<Vehicle>('/inventory/vehicles', toPayload(data));
            return response.data;
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['vehicles'] });
        },
    });
}
