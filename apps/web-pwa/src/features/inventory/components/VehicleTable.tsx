"use client";

import type { Vehicle } from '../types/vehicle';
import { statusLabel, statusVariant, formatCurrency, formatMileage } from '../lib/vehicle-utils';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import {
    Table,
    TableHeader,
    TableBody,
    TableRow,
    TableHead,
    TableCell,
} from '@/components/ui/table';

interface VehicleTableProps {
    vehicles: Vehicle[];
    isLoading: boolean;
}

function TableSkeleton() {
    return (
        <>
            {Array.from({ length: 8 }).map((_, i) => (
                <TableRow key={i}>
                    <TableCell><Skeleton className="h-4 w-24" /></TableCell>
                    <TableCell><Skeleton className="h-4 w-16" /></TableCell>
                    <TableCell><Skeleton className="h-4 w-12" /></TableCell>
                    <TableCell><Skeleton className="h-4 w-20" /></TableCell>
                    <TableCell><Skeleton className="h-4 w-16" /></TableCell>
                    <TableCell><Skeleton className="h-5 w-20" /></TableCell>
                </TableRow>
            ))}
        </>
    );
}

export function VehicleTable({ vehicles, isLoading }: VehicleTableProps) {
    return (
        <div className="rounded-2xl border border-border bg-card shadow-sm">
            <Table>
                <TableHeader>
                    <TableRow>
                        <TableHead>Vehicle</TableHead>
                        <TableHead>Year</TableHead>
                        <TableHead>Color</TableHead>
                        <TableHead className="text-right">Price</TableHead>
                        <TableHead className="text-right">Mileage</TableHead>
                        <TableHead>Status</TableHead>
                    </TableRow>
                </TableHeader>
                <TableBody>
                    {isLoading && <TableSkeleton />}

                    {!isLoading && vehicles.length === 0 && (
                        <TableRow>
                            <TableCell colSpan={6} className="h-32 text-center text-muted">
                                No vehicles found
                            </TableCell>
                        </TableRow>
                    )}

                    {!isLoading && vehicles.map((v) => (
                        <TableRow key={v.id}>
                            <TableCell>
                                <div>
                                    <p className="font-medium">{v.make} {v.model}</p>
                                    {v.version && (
                                        <p className="text-xs text-muted">{v.version}</p>
                                    )}
                                </div>
                            </TableCell>
                            <TableCell>{v.modelYear}</TableCell>
                            <TableCell>{v.color}</TableCell>
                            <TableCell className="text-right font-medium">
                                {formatCurrency(v.price)}
                            </TableCell>
                            <TableCell className="text-right text-muted">
                                {formatMileage(v.mileage)}
                            </TableCell>
                            <TableCell>
                                <Badge variant={statusVariant(v.status)}>
                                    {statusLabel(v.status)}
                                </Badge>
                            </TableCell>
                        </TableRow>
                    ))}
                </TableBody>
            </Table>
        </div>
    );
}
