"use client";

import { useRouter } from 'next/navigation';
import { toast } from 'sonner';
import { useQueryClient } from '@tanstack/react-query';
import { Stepper } from '@/features/inventory/components/Stepper';
import { PROPOSAL_STEPS } from '../types/proposal';
import type { ProposalRequest } from '../types/proposal';
import { useProposalDraftStore } from '../stores/useProposalDraftStore';
import { useGenerateProposal } from '../hooks/useGenerateProposal';
import { StepSelectLead } from './StepSelectLead';
import { StepSelectVehicle } from './StepSelectVehicle';
import { StepFinancing } from './StepFinancing';
import { StepReview } from './StepReview';

export function ProposalWizard() {
    const router = useRouter();
    const queryClient = useQueryClient();
    const {
        step,
        lead,
        vehicle,
        downPayment,
        selectedScenario,
        setStep,
        setLead,
        setVehicle,
        setDownPayment,
        setSelectedScenario,
        reset,
    } = useProposalDraftStore();

    const { mutate, isPending } = useGenerateProposal();

    const handleGenerate = () => {
        if (!lead || !vehicle || !selectedScenario) return;

        const payload: ProposalRequest = {
            storeName: 'Nova Motors',
            customerName: `${lead.firstName} ${lead.lastName}`,
            customerDocument: '',
            customerPhone: lead.phone,
            vehicleMake: vehicle.make,
            vehicleModel: vehicle.model,
            vehicleYear: String(vehicle.modelYear),
            vehiclePrice: vehicle.price,
            downPayment,
            installments: selectedScenario.term,
            interestRate: 0,
            monthlyInstallment: selectedScenario.monthlyInstallment,
        };

        queryClient.setQueriesData({ queryKey: ['leads'] }, (old: unknown) => {
            if (!old || typeof old !== 'object') return old;
            const page = old as { content: Array<{ id: string; status: string }> };
            return {
                ...page,
                content: page.content.map((l) =>
                    l.id === lead.id ? { ...l, status: 'PROPOSAL_SENT' } : l,
                ),
            };
        });

        mutate(payload, {
            onSuccess: () => {
                toast.success('Proposal generated successfully');
                queryClient.invalidateQueries({ queryKey: ['leads'] });
                reset();
                router.push('/leads');
            },
            onError: () => {
                queryClient.invalidateQueries({ queryKey: ['leads'] });
            },
        });
    };

    return (
        <div className="space-y-8">
            <Stepper steps={PROPOSAL_STEPS} currentStep={step} />

            <div className="rounded-2xl border border-border bg-card p-6 shadow-sm sm:p-8">
                {step === 0 && (
                    <StepSelectLead
                        selected={lead}
                        onSelect={setLead}
                        onNext={() => setStep(1)}
                    />
                )}
                {step === 1 && (
                    <StepSelectVehicle
                        selected={vehicle}
                        onSelect={setVehicle}
                        onBack={() => setStep(0)}
                        onNext={() => setStep(2)}
                    />
                )}
                {step === 2 && vehicle && (
                    <StepFinancing
                        vehicle={vehicle}
                        downPayment={downPayment}
                        selectedScenario={selectedScenario}
                        onDownPaymentChange={setDownPayment}
                        onSelectScenario={setSelectedScenario}
                        onBack={() => setStep(1)}
                        onNext={() => setStep(3)}
                    />
                )}
                {step === 3 && lead && vehicle && selectedScenario && (
                    <StepReview
                        lead={lead}
                        vehicle={vehicle}
                        downPayment={downPayment}
                        scenario={selectedScenario}
                        isPending={isPending}
                        onBack={() => setStep(2)}
                        onGenerate={handleGenerate}
                    />
                )}
            </div>
        </div>
    );
}
