"use client";

import { useState } from 'react';
import { Loader2 } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Label } from '@/components/ui/label';
import { Input } from '@/components/ui/input';
import { cn } from '@/lib/cn';
import { useSimulation } from '@/features/financing/hooks/useSimulation';
import { TERM_OPTIONS } from '@/features/financing/types/simulation';
import type { SimulationResult } from '@/features/financing/types/simulation';
import type { Vehicle } from '@/features/inventory/types/vehicle';

interface StepFinancingProps {
    vehicle: Vehicle;
    downPayment: number;
    selectedScenario: SimulationResult | null;
    onDownPaymentChange: (value: number) => void;
    onSelectScenario: (scenario: SimulationResult) => void;
    onBack: () => void;
    onNext: () => void;
}

function CurrencyInput({ value, onChange, id }: { value: number; onChange: (v: number) => void; id: string }) {
    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const raw = e.target.value.replace(/\D/g, '');
        onChange(Number(raw) / 100);
    };

    const formatted = value > 0
        ? new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(value)
        : '';

    return (
        <Input id={id} type="text" inputMode="numeric" placeholder="R$ 0,00" value={formatted} onChange={handleChange} />
    );
}

const fmt = (v: number) =>
    new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(v);

export function StepFinancing({
    vehicle,
    downPayment,
    selectedScenario,
    onDownPaymentChange,
    onSelectScenario,
    onBack,
    onNext,
}: StepFinancingProps) {
    const [terms, setTerms] = useState<number[]>([24, 36, 48]);
    const { mutate, data: results, isPending } = useSimulation();

    const financed = Math.max(vehicle.price - downPayment, 0);

    const handleSimulate = () => {
        mutate({
            vehicleValue: vehicle.price,
            downPayment,
            terms,
        });
    };

    const toggleTerm = (term: number) => {
        setTerms((prev) =>
            prev.includes(term) ? prev.filter((t) => t !== term) : [...prev, term],
        );
    };

    return (
        <div className="space-y-6">
            <div className="rounded-xl border border-border bg-card p-6">
                <p className="mb-4 text-xs font-semibold uppercase tracking-wider text-muted">
                    Financing Parameters
                </p>

                <div className="mb-4 flex items-center justify-between rounded-lg bg-background px-4 py-3">
                    <span className="text-sm text-muted">Vehicle Value</span>
                    <span className="text-sm font-semibold text-foreground">{fmt(vehicle.price)}</span>
                </div>

                <div className="space-y-1.5">
                    <Label htmlFor="dp">Down Payment</Label>
                    <CurrencyInput id="dp" value={downPayment} onChange={onDownPaymentChange} />
                </div>

                {financed > 0 && (
                    <div className="mt-4 flex items-center justify-between rounded-lg bg-background px-4 py-3">
                        <span className="text-sm text-muted">Financed Amount</span>
                        <span className="text-sm font-semibold text-foreground">{fmt(financed)}</span>
                    </div>
                )}

                <div className="mt-4">
                    <Label>Installment Terms</Label>
                    <div className="mt-2 flex flex-wrap gap-2">
                        {TERM_OPTIONS.map((term) => {
                            const selected = terms.includes(term);
                            return (
                                <button
                                    key={term}
                                    type="button"
                                    onClick={() => toggleTerm(term)}
                                    className={cn(
                                        'flex h-12 min-w-[72px] items-center justify-center rounded-lg border text-sm font-medium transition-colors',
                                        selected
                                            ? 'border-primary bg-primary/10 text-primary'
                                            : 'border-border bg-card text-muted hover:border-primary/50 hover:text-foreground'
                                    )}
                                >
                                    {term}x
                                </button>
                            );
                        })}
                    </div>
                </div>

                <Button onClick={handleSimulate} disabled={isPending || terms.length === 0} className="mt-4 w-full">
                    {isPending ? <Loader2 size={18} className="mr-2 animate-spin" /> : null}
                    {isPending ? 'Calculating...' : 'Run Simulation'}
                </Button>
            </div>

            {results && results.length > 0 && (
                <div className="rounded-xl border border-border bg-card p-6">
                    <p className="mb-4 text-xs font-semibold uppercase tracking-wider text-muted">
                        Select a Scenario
                    </p>
                    <div className="space-y-2">
                        {results.map((r, i) => (
                            <button
                                key={`${r.bankName}-${r.term}-${i}`}
                                type="button"
                                onClick={() => onSelectScenario(r)}
                                className={cn(
                                    'flex w-full items-center justify-between rounded-xl border p-4 text-left transition-colors',
                                    selectedScenario === r
                                        ? 'border-primary bg-primary/5'
                                        : 'border-border bg-card hover:border-primary/50'
                                )}
                            >
                                <div>
                                    <p className="text-sm font-semibold text-foreground">{r.bankName}</p>
                                    <p className="text-xs text-muted">{r.tableName} &middot; {r.term}x</p>
                                </div>
                                <div className="text-right">
                                    <p className="text-sm font-semibold text-foreground">{fmt(r.monthlyInstallment)}</p>
                                    <p className="text-xs text-muted">Commission: {fmt(r.totalCommission)}</p>
                                </div>
                            </button>
                        ))}
                    </div>
                </div>
            )}

            <div className="flex justify-between pt-2">
                <Button variant="outline" onClick={onBack}>Back</Button>
                <Button disabled={!selectedScenario} onClick={onNext}>Continue</Button>
            </div>
        </div>
    );
}
