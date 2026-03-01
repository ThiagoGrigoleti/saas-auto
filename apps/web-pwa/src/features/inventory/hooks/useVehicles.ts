import { useQuery, keepPreviousData } from '@tanstack/react-query';
import { api } from '@/lib/axios';
import type { Vehicle, VehicleFilter, Page } from '../types/vehicle';

interface UseVehiclesParams {
    page: number;
    size: number;
    sort?: string;
    filters?: VehicleFilter;
}

async function fetchVehicles({ page, size, sort, filters }: UseVehiclesParams): Promise<Page<Vehicle>> {
    const params: Record<string, string | number> = { page, size };

    if (sort) params.sort = sort;
    if (filters?.make) params.make = filters.make;
    if (filters?.minPrice != null) params.minPrice = filters.minPrice;
    if (filters?.maxPrice != null) params.maxPrice = filters.maxPrice;
    if (filters?.status) params.status = filters.status;
    if (filters?.classification) params.classification = filters.classification;

    const response = await api.get<Page<Vehicle>>('/inventory/vehicles', { params });
    return response.data;
}

export function useVehicles(params: UseVehiclesParams) {
    return useQuery({
        queryKey: ['vehicles', params],
        queryFn: () => fetchVehicles(params),
        placeholderData: keepPreviousData,
    });
}
