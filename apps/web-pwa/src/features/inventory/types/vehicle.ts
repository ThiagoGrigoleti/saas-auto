export type VehicleStatus = 'AVAILABLE' | 'RESERVED' | 'SOLD' | 'MAINTENANCE' | 'IN_TRANSIT';

export type InventoryClassification = 'PLATINUM' | 'GOLD' | 'SILVER' | 'BRONZE' | 'SCRAP';

export interface Vehicle {
    id: string;
    make: string;
    model: string;
    version: string | null;
    manufacturingYear: number;
    modelYear: number;
    mileage: number;
    color: string;
    fuelType: string;
    transmission: string;
    plate: string;
    chassis: string;
    price: number;
    acquisitionCost: number | null;
    estimatedReconCost: number | null;
    realReconCost: number | null;
    acquisitionDate: string | null;
    targetSaleDate: string | null;
    classification: InventoryClassification | null;
    marketDaysSupply: number | null;
    marketAveragePrice: number | null;
    status: VehicleStatus;
    integrationData: Record<string, unknown> | null;
    createdAt: string;
    updatedAt: string;
}

export interface VehicleFilter {
    make?: string;
    minPrice?: number;
    maxPrice?: number;
    status?: VehicleStatus;
    classification?: InventoryClassification;
}

export interface Page<T> {
    content: T[];
    totalElements: number;
    totalPages: number;
    size: number;
    number: number;
    first: boolean;
    last: boolean;
    empty: boolean;
}
