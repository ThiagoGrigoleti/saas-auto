import { Phone, Mail, Car, DollarSign, Calendar } from 'lucide-react';
import { Badge } from '@/components/ui/badge';
import { cn } from '@/lib/cn';
import type { Lead, LeadTemperature } from '../types/lead';
import { LEAD_SOURCE_LABELS } from '../types/lead';

interface LeadCardProps {
    lead: Lead;
    onClick?: (lead: Lead) => void;
}

const TEMPERATURE_STYLES: Record<LeadTemperature, string> = {
    HOT: 'border-l-destructive',
    WARM: 'border-l-warning',
    COLD: 'border-l-border',
};

function formatCurrency(value: number | null): string {
    if (value == null) return '-';
    return new Intl.NumberFormat('pt-BR', {
        style: 'currency',
        currency: 'BRL',
        minimumFractionDigits: 0,
    }).format(value);
}

function formatRelativeDate(dateString: string | null): string {
    if (!dateString) return '-';
    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now.getTime() - date.getTime();
    const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24));

    if (diffDays === 0) return 'Today';
    if (diffDays === 1) return 'Yesterday';
    if (diffDays < 7) return `${diffDays}d ago`;
    if (diffDays < 30) return `${Math.floor(diffDays / 7)}w ago`;
    return `${Math.floor(diffDays / 30)}mo ago`;
}

export function LeadCard({ lead, onClick }: LeadCardProps) {
    const temperature = lead.score >= 60 ? 'HOT' : lead.score >= 30 ? 'WARM' : 'COLD';

    return (
        <button
            type="button"
            onClick={() => onClick?.(lead)}
            className={cn(
                'w-full rounded-xl border border-border bg-card p-4 text-left transition-shadow hover:shadow-md',
                'border-l-4',
                TEMPERATURE_STYLES[temperature as LeadTemperature]
            )}
        >
            <div className="flex items-start justify-between gap-2">
                <div className="min-w-0 flex-1">
                    <p className="truncate text-sm font-semibold text-foreground">
                        {lead.firstName} {lead.lastName}
                    </p>
                    <p className="mt-0.5 text-xs text-muted">
                        {LEAD_SOURCE_LABELS[lead.source]}
                    </p>
                </div>
                {lead.score > 0 && (
                    <Badge
                        variant={temperature === 'HOT' ? 'destructive' : temperature === 'WARM' ? 'warning' : 'secondary'}
                    >
                        {lead.score}
                    </Badge>
                )}
            </div>

            <div className="mt-3 space-y-1.5">
                <div className="flex items-center gap-2 text-xs text-muted">
                    <Phone size={12} className="shrink-0" />
                    <span className="truncate">{lead.phone}</span>
                </div>
                <div className="flex items-center gap-2 text-xs text-muted">
                    <Mail size={12} className="shrink-0" />
                    <span className="truncate">{lead.email}</span>
                </div>
            </div>

            {(lead.vehicleMake || lead.interestedVehicleType) && (
                <div className="mt-3 flex items-center gap-2 rounded-lg bg-background px-2.5 py-1.5">
                    <Car size={12} className="shrink-0 text-muted" />
                    <span className="truncate text-xs font-medium text-foreground">
                        {lead.vehicleMake && lead.vehicleModel
                            ? `${lead.vehicleMake} ${lead.vehicleModel}`
                            : lead.interestedVehicleType}
                    </span>
                    {lead.vehiclePrice != null && (
                        <span className="ml-auto text-xs font-medium text-primary">
                            {formatCurrency(lead.vehiclePrice)}
                        </span>
                    )}
                </div>
            )}

            {(lead.budgetMin != null || lead.budgetMax != null) && !lead.vehiclePrice && (
                <div className="mt-2 flex items-center gap-2 text-xs text-muted">
                    <DollarSign size={12} className="shrink-0" />
                    <span>
                        {formatCurrency(lead.budgetMin)} - {formatCurrency(lead.budgetMax)}
                    </span>
                </div>
            )}

            <div className="mt-3 flex items-center justify-between text-xs text-muted">
                <div className="flex items-center gap-1">
                    <Calendar size={11} />
                    <span>{formatRelativeDate(lead.createdAt)}</span>
                </div>
                {lead.financingNeeded && (
                    <Badge variant="default">Financing</Badge>
                )}
            </div>
        </button>
    );
}
