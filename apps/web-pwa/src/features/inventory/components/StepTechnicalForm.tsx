"use client";

import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { stepTechnicalSchema, type StepTechnicalData } from '../schemas/vehicleSchema';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Select } from '@/components/ui/select';
import { Button } from '@/components/ui/button';
import { ArrowLeft, ArrowRight } from 'lucide-react';

interface StepTechnicalFormProps {
    defaultValues: Partial<StepTechnicalData>;
    onNext: (data: StepTechnicalData) => void;
    onBack: () => void;
}

const FUEL_OPTIONS = ['Flex', 'Gasoline', 'Ethanol', 'Diesel', 'Electric', 'Hybrid'];
const TRANSMISSION_OPTIONS = ['Automatic', 'Manual', 'CVT', 'Automated'];

export function StepTechnicalForm({ defaultValues, onNext, onBack }: StepTechnicalFormProps) {
    const {
        register,
        handleSubmit,
        formState: { errors },
    } = useForm<StepTechnicalData>({
        resolver: zodResolver(stepTechnicalSchema),
        defaultValues,
    });

    return (
        <form onSubmit={handleSubmit(onNext)} className="space-y-5">
            <div className="grid gap-5 sm:grid-cols-2">
                <div className="space-y-1.5">
                    <Label htmlFor="fuelType">Fuel Type</Label>
                    <Select id="fuelType" {...register('fuelType')}>
                        <option value="">Select fuel type</option>
                        {FUEL_OPTIONS.map((f) => (
                            <option key={f} value={f}>{f}</option>
                        ))}
                    </Select>
                    {errors.fuelType && <p className="text-[13px] text-destructive">{errors.fuelType.message}</p>}
                </div>
                <div className="space-y-1.5">
                    <Label htmlFor="transmission">Transmission</Label>
                    <Select id="transmission" {...register('transmission')}>
                        <option value="">Select transmission</option>
                        {TRANSMISSION_OPTIONS.map((t) => (
                            <option key={t} value={t}>{t}</option>
                        ))}
                    </Select>
                    {errors.transmission && <p className="text-[13px] text-destructive">{errors.transmission.message}</p>}
                </div>
            </div>

            <div className="space-y-1.5">
                <Label htmlFor="mileage">Mileage (km)</Label>
                <Input id="mileage" type="number" min={0} placeholder="0" {...register('mileage', { valueAsNumber: true })} />
                {errors.mileage && <p className="text-[13px] text-destructive">{errors.mileage.message}</p>}
            </div>

            <div className="grid gap-5 sm:grid-cols-2">
                <div className="space-y-1.5">
                    <Label htmlFor="plate">Plate (Mercosul)</Label>
                    <Input id="plate" placeholder="ABC1D23" maxLength={7} className="uppercase" {...register('plate')} />
                    {errors.plate && <p className="text-[13px] text-destructive">{errors.plate.message}</p>}
                </div>
                <div className="space-y-1.5">
                    <Label htmlFor="chassis">Chassis (VIN)</Label>
                    <Input id="chassis" placeholder="17 characters" maxLength={17} className="uppercase" {...register('chassis')} />
                    {errors.chassis && <p className="text-[13px] text-destructive">{errors.chassis.message}</p>}
                </div>
            </div>

            <div className="flex justify-between pt-4">
                <Button type="button" variant="outline" onClick={onBack}>
                    <ArrowLeft size={16} className="mr-2" />
                    Back
                </Button>
                <Button type="submit">
                    Next
                    <ArrowRight size={16} className="ml-2" />
                </Button>
            </div>
        </form>
    );
}
