"use client";

import { useState } from 'react';
import { useSimulation } from '@/features/financing/hooks/useSimulation';
import { SimulationForm } from '@/features/financing/components/SimulationForm';
import { SimulationResults } from '@/features/financing/components/SimulationResults';
import type { SimulationFormData } from '@/features/financing/schemas/simulationSchema';
import type { SimulationResult } from '@/features/financing/types/simulation';

export default function FinancingPage() {
    const [results, setResults] = useState<SimulationResult[]>([]);
    const { mutate, isPending } = useSimulation();

    const handleSubmit = (data: SimulationFormData) => {
        mutate(data, {
            onSuccess: (res) => setResults(res),
        });
    };

    return (
        <div className="min-h-screen bg-background p-6">
            <div className="mx-auto max-w-4xl space-y-6">
                <div>
                    <h1 className="text-xl font-semibold text-foreground">Financing Simulator</h1>
                    <p className="mt-1 text-sm text-muted">
                        Compare installment plans across all partner banks
                    </p>
                </div>

                <div className="grid gap-6 lg:grid-cols-[400px_1fr]">
                    <div className="lg:sticky lg:top-6 lg:self-start">
                        <SimulationForm onSubmit={handleSubmit} isPending={isPending} />
                    </div>

                    <div>
                        {results.length === 0 && !isPending && (
                            <div className="flex h-64 items-center justify-center rounded-xl border border-dashed border-border">
                                <p className="text-sm text-muted">
                                    Enter the vehicle details and run a simulation
                                </p>
                            </div>
                        )}

                        <SimulationResults results={results} />
                    </div>
                </div>
            </div>
        </div>
    );
}
