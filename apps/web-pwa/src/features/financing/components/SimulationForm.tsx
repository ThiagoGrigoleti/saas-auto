"use client";

import { useForm, Controller } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Loader2, Calculator } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { cn } from '@/lib/cn';
import { simulationSchema, DEFAULT_SIMULATION, type SimulationFormData } from '../schemas/simulationSchema';
import { TERM_OPTIONS } from '../types/simulation';

interface SimulationFormProps {
    onSubmit: (data: SimulationFormData) => void;
    isPending: boolean;
}

function CurrencyInput({
    value,
    onChange,
    id,
    placeholder,
}: {
    value: number;
    onChange: (v: number) => void;
    id: string;
    placeholder?: string;
}) {
    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const raw = e.target.value.replace(/\D/g, '');
        onChange(Number(raw) / 100);
    };

    const formatted = value > 0
        ? new Intl.NumberFormat('pt-BR', {
            style: 'currency',
            currency: 'BRL',
        }).format(value)
        : '';

    return (
        <Input
            id={id}
            type="text"
            inputMode="numeric"
            placeholder={placeholder}
            value={formatted}
            onChange={handleChange}
        />
    );
}

export function SimulationForm({ onSubmit, isPending }: SimulationFormProps) {
    const {
        control,
        handleSubmit,
        watch,
        formState: { errors },
    } = useForm<SimulationFormData>({
        resolver: zodResolver(simulationSchema),
        defaultValues: DEFAULT_SIMULATION,
    });

    const vehicleValue = watch('vehicleValue');
    const downPayment = watch('downPayment');
    const financed = Math.max(vehicleValue - downPayment, 0);

    return (
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
            <div className="rounded-xl border border-border bg-card p-6">
                <p className="mb-4 text-xs font-semibold uppercase tracking-wider text-muted">
                    Financing Data
                </p>

                <div className="grid gap-4 sm:grid-cols-2">
                    <div className="space-y-1.5">
                        <Label htmlFor="vehicleValue">Vehicle Value</Label>
                        <Controller
                            name="vehicleValue"
                            control={control}
                            render={({ field }) => (
                                <CurrencyInput
                                    id="vehicleValue"
                                    placeholder="R$ 0,00"
                                    value={field.value}
                                    onChange={field.onChange}
                                />
                            )}
                        />
                        {errors.vehicleValue && (
                            <p className="text-[13px] text-destructive">{errors.vehicleValue.message}</p>
                        )}
                    </div>

                    <div className="space-y-1.5">
                        <Label htmlFor="downPayment">Down Payment</Label>
                        <Controller
                            name="downPayment"
                            control={control}
                            render={({ field }) => (
                                <CurrencyInput
                                    id="downPayment"
                                    placeholder="R$ 0,00"
                                    value={field.value}
                                    onChange={field.onChange}
                                />
                            )}
                        />
                        {errors.downPayment && (
                            <p className="text-[13px] text-destructive">{errors.downPayment.message}</p>
                        )}
                    </div>
                </div>

                {vehicleValue > 0 && (
                    <div className="mt-4 flex items-center justify-between rounded-lg bg-background px-4 py-3">
                        <span className="text-sm text-muted">Financed Amount</span>
                        <span className="text-sm font-semibold text-foreground">
                            {new Intl.NumberFormat('pt-BR', {
                                style: 'currency',
                                currency: 'BRL',
                            }).format(financed)}
                        </span>
                    </div>
                )}
            </div>

            <div className="rounded-xl border border-border bg-card p-6">
                <p className="mb-4 text-xs font-semibold uppercase tracking-wider text-muted">
                    Installment Terms
                </p>

                <Controller
                    name="terms"
                    control={control}
                    render={({ field }) => (
                        <div className="flex flex-wrap gap-2">
                            {TERM_OPTIONS.map((term) => {
                                const selected = field.value.includes(term);
                                return (
                                    <button
                                        key={term}
                                        type="button"
                                        onClick={() => {
                                            const next = selected
                                                ? field.value.filter((t) => t !== term)
                                                : [...field.value, term];
                                            field.onChange(next);
                                        }}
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
                    )}
                />
                {errors.terms && (
                    <p className="mt-2 text-[13px] text-destructive">{errors.terms.message}</p>
                )}
            </div>

            <Button type="submit" disabled={isPending} className="w-full">
                {isPending ? (
                    <Loader2 size={18} className="mr-2 animate-spin" />
                ) : (
                    <Calculator size={18} className="mr-2" />
                )}
                {isPending ? 'Calculating...' : 'Run Simulation'}
            </Button>
        </form>
    );
}
