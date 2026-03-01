"use client";

import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { stepPricingSchema, type StepPricingData } from '../schemas/vehicleSchema';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Select } from '@/components/ui/select';
import { Button } from '@/components/ui/button';
import { ArrowLeft, Loader2, Check } from 'lucide-react';
import { ALL_CLASSIFICATIONS, classificationLabel } from '../lib/vehicle-utils';

interface StepPricingFormProps {
    defaultValues: Partial<StepPricingData>;
    onSubmit: (data: StepPricingData) => void;
    onBack: () => void;
    isPending: boolean;
}

export function StepPricingForm({ defaultValues, onSubmit, onBack, isPending }: StepPricingFormProps) {
    const {
        register,
        handleSubmit,
        formState: { errors },
    } = useForm<StepPricingData>({
        resolver: zodResolver(stepPricingSchema),
        defaultValues,
    });

    return (
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-5">
            <div className="space-y-1.5">
                <Label htmlFor="price">Sale Price (R$)</Label>
                <Input id="price" type="number" min={1} step={100} placeholder="0" {...register('price', { valueAsNumber: true })} />
                {errors.price && <p className="text-[13px] text-destructive">{errors.price.message}</p>}
            </div>

            <div className="grid gap-5 sm:grid-cols-2">
                <div className="space-y-1.5">
                    <Label htmlFor="acquisitionCost">Acquisition Cost (R$)</Label>
                    <Input id="acquisitionCost" type="number" min={0} step={100} placeholder="Optional" {...register('acquisitionCost', { valueAsNumber: true })} />
                    {errors.acquisitionCost && <p className="text-[13px] text-destructive">{errors.acquisitionCost.message}</p>}
                </div>
                <div className="space-y-1.5">
                    <Label htmlFor="estimatedReconCost">Estimated Recon Cost (R$)</Label>
                    <Input id="estimatedReconCost" type="number" min={0} step={100} placeholder="Optional" {...register('estimatedReconCost', { valueAsNumber: true })} />
                    {errors.estimatedReconCost && <p className="text-[13px] text-destructive">{errors.estimatedReconCost.message}</p>}
                </div>
            </div>

            <div className="grid gap-5 sm:grid-cols-2">
                <div className="space-y-1.5">
                    <Label htmlFor="classification">Classification</Label>
                    <Select id="classification" {...register('classification')}>
                        <option value="">Select classification</option>
                        {ALL_CLASSIFICATIONS.map((c) => (
                            <option key={c} value={c}>{classificationLabel(c)}</option>
                        ))}
                    </Select>
                </div>
                <div className="space-y-1.5">
                    <Label htmlFor="status">Initial Status</Label>
                    <Select id="status" {...register('status')}>
                        <option value="">Available (default)</option>
                        <option value="MAINTENANCE">Maintenance</option>
                        <option value="IN_TRANSIT">In Transit</option>
                    </Select>
                </div>
            </div>

            <div className="flex justify-between pt-4">
                <Button type="button" variant="outline" onClick={onBack} disabled={isPending}>
                    <ArrowLeft size={16} className="mr-2" />
                    Back
                </Button>
                <Button type="submit" disabled={isPending}>
                    {isPending ? (
                        <>
                            <Loader2 size={16} className="mr-2 animate-spin" />
                            Saving...
                        </>
                    ) : (
                        <>
                            <Check size={16} className="mr-2" />
                            Register Vehicle
                        </>
                    )}
                </Button>
            </div>
        </form>
    );
}
