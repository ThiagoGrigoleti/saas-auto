"use client";

import type { VehicleFilter, VehicleStatus, InventoryClassification } from '../types/vehicle';
import { ALL_STATUSES, ALL_CLASSIFICATIONS, statusLabel, classificationLabel } from '../lib/vehicle-utils';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Select } from '@/components/ui/select';
import { Sheet } from '@/components/ui/sheet';
import { RotateCcw } from 'lucide-react';

interface VehicleFiltersProps {
    open: boolean;
    onClose: () => void;
    filters: VehicleFilter;
    onApply: (filters: VehicleFilter) => void;
}

export function VehicleFilters({ open, onClose, filters, onApply }: VehicleFiltersProps) {
    const handleSubmit = (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        const fd = new FormData(e.currentTarget);

        const next: VehicleFilter = {};
        const make = fd.get('make') as string;
        const minPrice = fd.get('minPrice') as string;
        const maxPrice = fd.get('maxPrice') as string;
        const status = fd.get('status') as string;
        const classification = fd.get('classification') as string;

        if (make) next.make = make;
        if (minPrice) next.minPrice = Number(minPrice);
        if (maxPrice) next.maxPrice = Number(maxPrice);
        if (status) next.status = status as VehicleStatus;
        if (classification) next.classification = classification as InventoryClassification;

        onApply(next);
        onClose();
    };

    const handleClear = () => {
        onApply({});
        onClose();
    };

    return (
        <Sheet open={open} onClose={onClose} title="Filters">
            <form onSubmit={handleSubmit} className="flex h-full flex-col gap-5">
                <div className="flex-1 space-y-5">
                    <div className="space-y-1.5">
                        <Label htmlFor="filter-make">Make</Label>
                        <Input
                            id="filter-make"
                            name="make"
                            placeholder="e.g. Toyota"
                            defaultValue={filters.make ?? ''}
                        />
                    </div>

                    <div className="grid grid-cols-2 gap-3">
                        <div className="space-y-1.5">
                            <Label htmlFor="filter-minPrice">Min Price</Label>
                            <Input
                                id="filter-minPrice"
                                name="minPrice"
                                type="number"
                                min={0}
                                step={1000}
                                placeholder="0"
                                defaultValue={filters.minPrice ?? ''}
                            />
                        </div>
                        <div className="space-y-1.5">
                            <Label htmlFor="filter-maxPrice">Max Price</Label>
                            <Input
                                id="filter-maxPrice"
                                name="maxPrice"
                                type="number"
                                min={0}
                                step={1000}
                                placeholder="No limit"
                                defaultValue={filters.maxPrice ?? ''}
                            />
                        </div>
                    </div>

                    <div className="space-y-1.5">
                        <Label htmlFor="filter-status">Status</Label>
                        <Select
                            id="filter-status"
                            name="status"
                            defaultValue={filters.status ?? ''}
                        >
                            <option value="">All statuses</option>
                            {ALL_STATUSES.map((s) => (
                                <option key={s} value={s}>{statusLabel(s)}</option>
                            ))}
                        </Select>
                    </div>

                    <div className="space-y-1.5">
                        <Label htmlFor="filter-classification">Classification</Label>
                        <Select
                            id="filter-classification"
                            name="classification"
                            defaultValue={filters.classification ?? ''}
                        >
                            <option value="">All classifications</option>
                            {ALL_CLASSIFICATIONS.map((c) => (
                                <option key={c} value={c}>{classificationLabel(c)}</option>
                            ))}
                        </Select>
                    </div>
                </div>

                <div className="flex gap-3 border-t border-border pt-4">
                    <Button
                        type="button"
                        variant="outline"
                        className="flex-1"
                        onClick={handleClear}
                    >
                        <RotateCcw size={16} className="mr-2" />
                        Clear
                    </Button>
                    <Button type="submit" className="flex-1">
                        Apply Filters
                    </Button>
                </div>
            </form>
        </Sheet>
    );
}
