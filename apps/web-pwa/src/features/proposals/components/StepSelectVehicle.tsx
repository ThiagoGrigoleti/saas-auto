"use client";

import { useState, useCallback } from 'react';
import { Search, Car } from 'lucide-react';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Button } from '@/components/ui/button';
import { cn } from '@/lib/cn';
import { useVehicles } from '@/features/inventory/hooks/useVehicles';
import { formatCurrency, formatMileage, statusLabel, statusVariant } from '@/features/inventory/lib/vehicle-utils';
import type { Vehicle } from '@/features/inventory/types/vehicle';

interface StepSelectVehicleProps {
    selected: Vehicle | null;
    onSelect: (vehicle: Vehicle) => void;
    onBack: () => void;
    onNext: () => void;
}

export function StepSelectVehicle({ selected, onSelect, onBack, onNext }: StepSelectVehicleProps) {
    const [search, setSearch] = useState('');

    const { data, isLoading } = useVehicles({
        page: 0,
        size: 50,
        sort: 'createdAt,desc',
        filters: search ? { make: search } : { status: 'AVAILABLE' },
    });

    const handleSearch = useCallback((e: React.ChangeEvent<HTMLInputElement>) => {
        setSearch(e.target.value.trim());
    }, []);

    return (
        <div className="space-y-4">
            <div className="relative">
                <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-muted" />
                <Input
                    placeholder="Search by make..."
                    className="pl-9"
                    onChange={handleSearch}
                />
            </div>

            <div className="max-h-[420px] space-y-2 overflow-y-auto">
                {isLoading && Array.from({ length: 5 }).map((_, i) => (
                    <Skeleton key={i} className="h-20 w-full rounded-xl" />
                ))}

                {data?.content.map((vehicle) => (
                    <button
                        key={vehicle.id}
                        type="button"
                        onClick={() => onSelect(vehicle)}
                        className={cn(
                            'flex w-full items-start gap-4 rounded-xl border p-4 text-left transition-colors',
                            selected?.id === vehicle.id
                                ? 'border-primary bg-primary/5'
                                : 'border-border bg-card hover:border-primary/50'
                        )}
                    >
                        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-surface">
                            <Car size={18} className="text-muted" />
                        </div>
                        <div className="min-w-0 flex-1">
                            <p className="text-sm font-semibold text-foreground">
                                {vehicle.make} {vehicle.model}
                            </p>
                            <div className="mt-1 flex flex-wrap items-center gap-3 text-xs text-muted">
                                <span>{vehicle.modelYear}</span>
                                <span>{formatMileage(vehicle.mileage)}</span>
                                <span>{vehicle.color}</span>
                            </div>
                        </div>
                        <div className="flex flex-col items-end gap-1">
                            <span className="text-sm font-semibold text-foreground">
                                {formatCurrency(vehicle.price)}
                            </span>
                            <Badge variant={statusVariant(vehicle.status)}>
                                {statusLabel(vehicle.status)}
                            </Badge>
                        </div>
                    </button>
                ))}

                {data && data.content.length === 0 && (
                    <div className="flex h-32 items-center justify-center rounded-xl border border-dashed border-border">
                        <p className="text-sm text-muted">No vehicles found</p>
                    </div>
                )}
            </div>

            <div className="flex justify-between pt-2">
                <Button variant="outline" onClick={onBack}>Back</Button>
                <Button disabled={!selected} onClick={onNext}>Continue</Button>
            </div>
        </div>
    );
}
