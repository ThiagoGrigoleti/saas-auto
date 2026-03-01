import type { VehicleStatus, InventoryClassification } from '../types/vehicle';
import type { BadgeProps } from '@/components/ui/badge';

const STATUS_LABELS: Record<VehicleStatus, string> = {
    AVAILABLE: 'Available',
    RESERVED: 'Reserved',
    SOLD: 'Sold',
    MAINTENANCE: 'Maintenance',
    IN_TRANSIT: 'In Transit',
};

const STATUS_VARIANTS: Record<VehicleStatus, BadgeProps['variant']> = {
    AVAILABLE: 'success',
    RESERVED: 'warning',
    SOLD: 'secondary',
    MAINTENANCE: 'destructive',
    IN_TRANSIT: 'default',
};

const CLASSIFICATION_LABELS: Record<InventoryClassification, string> = {
    PLATINUM: 'Platinum',
    GOLD: 'Gold',
    SILVER: 'Silver',
    BRONZE: 'Bronze',
    SCRAP: 'Scrap',
};

export function statusLabel(status: VehicleStatus): string {
    return STATUS_LABELS[status] ?? status;
}

export function statusVariant(status: VehicleStatus): BadgeProps['variant'] {
    return STATUS_VARIANTS[status] ?? 'default';
}

export function classificationLabel(classification: InventoryClassification): string {
    return CLASSIFICATION_LABELS[classification] ?? classification;
}

export function formatCurrency(value: number): string {
    return new Intl.NumberFormat('pt-BR', {
        style: 'currency',
        currency: 'BRL',
        minimumFractionDigits: 0,
        maximumFractionDigits: 0,
    }).format(value);
}

export function formatMileage(value: number): string {
    return new Intl.NumberFormat('pt-BR').format(value) + ' km';
}

export const ALL_STATUSES: VehicleStatus[] = [
    'AVAILABLE',
    'RESERVED',
    'SOLD',
    'MAINTENANCE',
    'IN_TRANSIT',
];

export const ALL_CLASSIFICATIONS: InventoryClassification[] = [
    'PLATINUM',
    'GOLD',
    'SILVER',
    'BRONZE',
    'SCRAP',
];
