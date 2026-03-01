"use client";

import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { stepBasicSchema, type StepBasicData } from '../schemas/vehicleSchema';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Button } from '@/components/ui/button';
import { ArrowRight } from 'lucide-react';

interface StepBasicFormProps {
    defaultValues: Partial<StepBasicData>;
    onNext: (data: StepBasicData) => void;
}

export function StepBasicForm({ defaultValues, onNext }: StepBasicFormProps) {
    const {
        register,
        handleSubmit,
        formState: { errors },
    } = useForm<StepBasicData>({
        resolver: zodResolver(stepBasicSchema),
        defaultValues,
    });

    return (
        <form onSubmit={handleSubmit(onNext)} className="space-y-5">
            <div className="grid gap-5 sm:grid-cols-2">
                <div className="space-y-1.5">
                    <Label htmlFor="make">Make</Label>
                    <Input id="make" placeholder="e.g. Toyota" {...register('make')} />
                    {errors.make && <p className="text-[13px] text-destructive">{errors.make.message}</p>}
                </div>
                <div className="space-y-1.5">
                    <Label htmlFor="model">Model</Label>
                    <Input id="model" placeholder="e.g. Corolla" {...register('model')} />
                    {errors.model && <p className="text-[13px] text-destructive">{errors.model.message}</p>}
                </div>
            </div>

            <div className="space-y-1.5">
                <Label htmlFor="version">Version</Label>
                <Input id="version" placeholder="e.g. XEi 2.0 (optional)" {...register('version')} />
                {errors.version && <p className="text-[13px] text-destructive">{errors.version.message}</p>}
            </div>

            <div className="grid gap-5 sm:grid-cols-3">
                <div className="space-y-1.5">
                    <Label htmlFor="manufacturingYear">Manufacturing Year</Label>
                    <Input id="manufacturingYear" type="number" placeholder="2024" {...register('manufacturingYear', { valueAsNumber: true })} />
                    {errors.manufacturingYear && <p className="text-[13px] text-destructive">{errors.manufacturingYear.message}</p>}
                </div>
                <div className="space-y-1.5">
                    <Label htmlFor="modelYear">Model Year</Label>
                    <Input id="modelYear" type="number" placeholder="2025" {...register('modelYear', { valueAsNumber: true })} />
                    {errors.modelYear && <p className="text-[13px] text-destructive">{errors.modelYear.message}</p>}
                </div>
                <div className="space-y-1.5">
                    <Label htmlFor="color">Color</Label>
                    <Input id="color" placeholder="e.g. Silver" {...register('color')} />
                    {errors.color && <p className="text-[13px] text-destructive">{errors.color.message}</p>}
                </div>
            </div>

            <div className="flex justify-end pt-4">
                <Button type="submit">
                    Next
                    <ArrowRight size={16} className="ml-2" />
                </Button>
            </div>
        </form>
    );
}
