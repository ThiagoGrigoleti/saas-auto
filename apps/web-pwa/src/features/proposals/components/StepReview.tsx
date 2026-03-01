"use client";

import { Loader2, FileDown, User, Car, Banknote } from 'lucide-react';
import { Button } from '@/components/ui/button';
import type { Lead } from '@/features/leads/types/lead';
import type { Vehicle } from '@/features/inventory/types/vehicle';
import type { SimulationResult } from '@/features/financing/types/simulation';

interface StepReviewProps {
    lead: Lead;
    vehicle: Vehicle;
    downPayment: number;
    scenario: SimulationResult;
    isPending: boolean;
    onBack: () => void;
    onGenerate: () => void;
}

const fmt = (v: number) =>
    new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(v);

function Section({ icon: Icon, title, children }: { icon: React.ElementType; title: string; children: React.ReactNode }) {
    return (
        <div className="rounded-xl border border-border bg-card p-5">
            <div className="mb-3 flex items-center gap-2">
                <Icon size={16} className="text-primary" />
                <p className="text-xs font-semibold uppercase tracking-wider text-muted">{title}</p>
            </div>
            <div className="space-y-2">{children}</div>
        </div>
    );
}

function Row({ label, value }: { label: string; value: string }) {
    return (
        <div className="flex items-center justify-between">
            <span className="text-sm text-muted">{label}</span>
            <span className="text-sm font-medium text-foreground">{value}</span>
        </div>
    );
}

export function StepReview({ lead, vehicle, downPayment, scenario, isPending, onBack, onGenerate }: StepReviewProps) {
    const financed = vehicle.price - downPayment;
    const total = scenario.monthlyInstallment * scenario.term;

    return (
        <div className="space-y-4">
            <Section icon={User} title="Client">
                <Row label="Name" value={`${lead.firstName} ${lead.lastName}`} />
                <Row label="Email" value={lead.email} />
                <Row label="Phone" value={lead.phone} />
            </Section>

            <Section icon={Car} title="Vehicle">
                <Row label="Make / Model" value={`${vehicle.make} ${vehicle.model}`} />
                <Row label="Year" value={String(vehicle.modelYear)} />
                <Row label="Color" value={vehicle.color} />
                <Row label="Price" value={fmt(vehicle.price)} />
            </Section>

            <Section icon={Banknote} title="Financing">
                <Row label="Bank" value={scenario.bankName} />
                <Row label="Table" value={scenario.tableName} />
                <Row label="Down Payment" value={fmt(downPayment)} />
                <Row label="Financed" value={fmt(financed)} />
                <Row label="Installments" value={`${scenario.term}x of ${fmt(scenario.monthlyInstallment)}`} />
                <Row label="Total Cost" value={fmt(total)} />
                <Row label="Commission" value={fmt(scenario.totalCommission)} />
            </Section>

            <div className="flex justify-between pt-2">
                <Button variant="outline" onClick={onBack}>Back</Button>
                <Button onClick={onGenerate} disabled={isPending}>
                    {isPending ? (
                        <Loader2 size={18} className="mr-2 animate-spin" />
                    ) : (
                        <FileDown size={18} className="mr-2" />
                    )}
                    {isPending ? 'Generating...' : 'Generate Proposal PDF'}
                </Button>
            </div>
        </div>
    );
}
