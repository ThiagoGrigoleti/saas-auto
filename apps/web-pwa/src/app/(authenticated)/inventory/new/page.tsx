"use client";

import Link from 'next/link';
import { ArrowLeft } from 'lucide-react';
import { VehicleWizard } from '@/features/inventory/components/VehicleWizard';

export default function NewVehiclePage() {
    return (
        <div className="min-h-screen bg-background p-6">
            <div className="mx-auto max-w-3xl space-y-6">
                <div>
                    <Link
                        href="/inventory"
                        className="inline-flex h-12 items-center gap-2 rounded-lg px-2 text-sm text-muted hover:text-foreground transition-colors"
                    >
                        <ArrowLeft size={16} />
                        Back to Inventory
                    </Link>
                    <h1 className="mt-2 text-xl font-semibold text-foreground">
                        Register New Vehicle
                    </h1>
                    <p className="mt-1 text-sm text-muted">
                        Fill in the details below. Your draft is saved automatically.
                    </p>
                </div>

                <VehicleWizard />
            </div>
        </div>
    );
}
