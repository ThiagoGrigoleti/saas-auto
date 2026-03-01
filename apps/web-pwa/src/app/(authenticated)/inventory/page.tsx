"use client";

import { useState, useCallback } from 'react';
import Link from 'next/link';
import { SlidersHorizontal, Plus } from 'lucide-react';
import { Button, buttonVariants } from '@/components/ui/button';
import { useVehicles } from '@/features/inventory/hooks/useVehicles';
import { VehicleTable } from '@/features/inventory/components/VehicleTable';
import { VehicleFilters } from '@/features/inventory/components/VehicleFilters';
import { Pagination } from '@/features/inventory/components/Pagination';
import type { VehicleFilter } from '@/features/inventory/types/vehicle';

const PAGE_SIZE = 20;

export default function InventoryPage() {
    const [page, setPage] = useState(0);
    const [filters, setFilters] = useState<VehicleFilter>({});
    const [filtersOpen, setFiltersOpen] = useState(false);

    const { data, isLoading, isError } = useVehicles({
        page,
        size: PAGE_SIZE,
        sort: 'createdAt,desc',
        filters,
    });

    const activeFilterCount = Object.values(filters).filter(Boolean).length;

    const handleApplyFilters = useCallback((next: VehicleFilter) => {
        setFilters(next);
        setPage(0);
    }, []);

    return (
        <div className="min-h-screen bg-background p-6">
            <div className="mx-auto max-w-7xl space-y-6">
                <div className="flex items-center justify-between">
                    <div>
                        <h1 className="text-xl font-semibold text-foreground">Inventory</h1>
                        <p className="mt-1 text-sm text-muted">
                            {data && !isLoading
                                ? `${data.totalElements} vehicle${data.totalElements !== 1 ? 's' : ''}`
                                : 'Loading vehicles...'}
                        </p>
                    </div>
                    <div className="flex gap-3">
                        <Button
                            variant="outline"
                            size="sm"
                            onClick={() => setFiltersOpen(true)}
                        >
                            <SlidersHorizontal size={16} className="mr-2" />
                            Filters
                            {activeFilterCount > 0 && (
                                <span className="ml-2 flex h-5 w-5 items-center justify-center rounded-full bg-primary text-[11px] font-semibold text-white">
                                    {activeFilterCount}
                                </span>
                            )}
                        </Button>
                        <Link href="/inventory/new" className={buttonVariants({ size: 'sm' })}>
                            <Plus size={16} className="mr-2" />
                            New Vehicle
                        </Link>
                    </div>
                </div>

                {isError && (
                    <div className="rounded-2xl border border-destructive/20 bg-destructive/5 p-6 text-center text-sm text-destructive">
                        Failed to load vehicles. Please try again later.
                    </div>
                )}

                <VehicleTable
                    vehicles={data?.content ?? []}
                    isLoading={isLoading}
                />

                {data && (
                    <Pagination
                        page={data.number}
                        totalPages={data.totalPages}
                        onPageChange={setPage}
                    />
                )}
            </div>

            <VehicleFilters
                open={filtersOpen}
                onClose={() => setFiltersOpen(false)}
                filters={filters}
                onApply={handleApplyFilters}
            />
        </div>
    );
}
