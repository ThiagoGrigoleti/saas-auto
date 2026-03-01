"use client";

import { useRouter } from 'next/navigation';
import { toast } from 'sonner';
import { useVehicleDraftStore } from '../stores/useVehicleDraftStore';
import { useCreateVehicle } from '../hooks/useCreateVehicle';
import { STEPS, type StepBasicData, type StepTechnicalData, type StepPricingData, type VehicleFormData } from '../schemas/vehicleSchema';
import { Stepper } from './Stepper';
import { StepBasicForm } from './StepBasicForm';
import { StepTechnicalForm } from './StepTechnicalForm';
import { StepPricingForm } from './StepPricingForm';

export function VehicleWizard() {
    const router = useRouter();
    const { step, draft, setStep, updateDraft, clearDraft } = useVehicleDraftStore();
    const { mutate, isPending } = useCreateVehicle();

    const handleBasic = (data: StepBasicData) => {
        updateDraft(data);
        setStep(1);
    };

    const handleTechnical = (data: StepTechnicalData) => {
        updateDraft(data);
        setStep(2);
    };

    const handlePricing = (data: StepPricingData) => {
        const merged = { ...draft, ...data } as VehicleFormData;

        mutate(merged, {
            onSuccess: () => {
                clearDraft();
                toast.success('Vehicle registered successfully');
                router.push('/inventory');
            },
            onError: (error) => {
                toast.error(
                    error instanceof Error
                        ? error.message
                        : 'Failed to register vehicle'
                );
            },
        });
    };

    return (
        <div className="space-y-8">
            <Stepper steps={STEPS} currentStep={step} />

            <div className="rounded-2xl border border-border bg-card p-6 shadow-sm sm:p-8">
                {step === 0 && (
                    <StepBasicForm
                        defaultValues={draft}
                        onNext={handleBasic}
                    />
                )}
                {step === 1 && (
                    <StepTechnicalForm
                        defaultValues={draft}
                        onNext={handleTechnical}
                        onBack={() => setStep(0)}
                    />
                )}
                {step === 2 && (
                    <StepPricingForm
                        defaultValues={draft}
                        onSubmit={handlePricing}
                        onBack={() => setStep(1)}
                        isPending={isPending}
                    />
                )}
            </div>
        </div>
    );
}
