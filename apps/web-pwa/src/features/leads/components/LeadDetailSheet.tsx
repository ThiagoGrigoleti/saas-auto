import { Phone, Mail, Car, DollarSign, MapPin, Calendar, Tag } from 'lucide-react';
import { toast } from 'sonner';
import { Sheet } from '@/components/ui/sheet';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import type { Lead, LeadStatus } from '../types/lead';
import { LEAD_STATUS_LABELS, LEAD_SOURCE_LABELS, KANBAN_COLUMNS } from '../types/lead';
import { useUpdateLeadStatus } from '../hooks/useLeads';

interface LeadDetailSheetProps {
    lead: Lead | null;
    open: boolean;
    onClose: () => void;
}

function formatCurrency(value: number | null): string {
    if (value == null) return '-';
    return new Intl.NumberFormat('pt-BR', {
        style: 'currency',
        currency: 'BRL',
        minimumFractionDigits: 0,
    }).format(value);
}

function formatDate(dateString: string | null): string {
    if (!dateString) return '-';
    return new Date(dateString).toLocaleDateString('pt-BR', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
    });
}

function InfoRow({ icon: Icon, label, value }: { icon: typeof Phone; label: string; value: string }) {
    return (
        <div className="flex items-start gap-3 py-2">
            <Icon size={14} className="mt-0.5 shrink-0 text-muted" />
            <div className="min-w-0 flex-1">
                <p className="text-xs text-muted">{label}</p>
                <p className="mt-0.5 text-sm text-foreground">{value}</p>
            </div>
        </div>
    );
}

export function LeadDetailSheet({ lead, open, onClose }: LeadDetailSheetProps) {
    const { mutate: updateStatus, isPending } = useUpdateLeadStatus();

    if (!lead) return null;

    const temperature = lead.score >= 60 ? 'HOT' : lead.score >= 30 ? 'WARM' : 'COLD';
    const currentIndex = KANBAN_COLUMNS.indexOf(lead.status);

    const handleAdvance = (nextStatus: LeadStatus) => {
        updateStatus(
            { id: lead.id, status: nextStatus },
            {
                onSuccess: () => {
                    toast.success(`Lead moved to ${LEAD_STATUS_LABELS[nextStatus]}`);
                    onClose();
                },
            },
        );
    };

    return (
        <Sheet open={open} onClose={onClose} title="Lead Details">
            <div className="space-y-6">
                <div className="space-y-3">
                    <div className="flex items-start justify-between gap-3">
                        <div>
                            <p className="text-base font-semibold text-foreground">
                                {lead.firstName} {lead.lastName}
                            </p>
                            <p className="mt-0.5 text-xs text-muted">
                                {LEAD_SOURCE_LABELS[lead.source]}
                            </p>
                        </div>
                        <div className="flex items-center gap-2">
                            <Badge variant={
                                temperature === 'HOT' ? 'destructive' :
                                temperature === 'WARM' ? 'warning' : 'secondary'
                            }>
                                Score {lead.score}
                            </Badge>
                        </div>
                    </div>

                    <div className="flex flex-wrap gap-1.5">
                        <Badge variant={lead.status === 'WON' ? 'success' : lead.status === 'LOST' ? 'destructive' : 'default'}>
                            {LEAD_STATUS_LABELS[lead.status]}
                        </Badge>
                        {lead.financingNeeded && (
                            <Badge variant="warning">Financing</Badge>
                        )}
                    </div>
                </div>

                <div className="rounded-xl border border-border bg-card p-4">
                    <p className="mb-2 text-xs font-semibold uppercase tracking-wider text-muted">
                        Contact
                    </p>
                    <InfoRow icon={Phone} label="Phone" value={lead.phone} />
                    {lead.alternativePhone && (
                        <InfoRow icon={Phone} label="Alternative" value={lead.alternativePhone} />
                    )}
                    <InfoRow icon={Mail} label="Email" value={lead.email} />

                    <div className="mt-3 flex gap-2">
                        <a
                            href={`tel:${lead.phone}`}
                            className="inline-flex h-12 flex-1 items-center justify-center gap-2 rounded-lg bg-primary text-sm font-medium text-white transition-colors hover:bg-primary-hover"
                        >
                            <Phone size={16} />
                            Call Client
                        </a>
                        <a
                            href={`mailto:${lead.email}`}
                            className="inline-flex h-12 flex-1 items-center justify-center gap-2 rounded-lg border border-border bg-card text-sm font-medium text-foreground transition-colors hover:bg-background"
                        >
                            <Mail size={16} />
                            Send Email
                        </a>
                    </div>
                </div>

                {(lead.vehicleMake || lead.interestedVehicleType) && (
                    <div className="rounded-xl border border-border bg-card p-4">
                        <p className="mb-2 text-xs font-semibold uppercase tracking-wider text-muted">
                            Vehicle Interest
                        </p>
                        {lead.vehicleMake && lead.vehicleModel && (
                            <InfoRow
                                icon={Car}
                                label="Vehicle"
                                value={`${lead.vehicleMake} ${lead.vehicleModel}`}
                            />
                        )}
                        {lead.interestedVehicleType && (
                            <InfoRow icon={Car} label="Type" value={lead.interestedVehicleType} />
                        )}
                        {lead.vehiclePrice != null && (
                            <InfoRow icon={DollarSign} label="Price" value={formatCurrency(lead.vehiclePrice)} />
                        )}
                        {(lead.budgetMin != null || lead.budgetMax != null) && (
                            <InfoRow
                                icon={DollarSign}
                                label="Budget Range"
                                value={`${formatCurrency(lead.budgetMin)} - ${formatCurrency(lead.budgetMax)}`}
                            />
                        )}
                    </div>
                )}

                <div className="rounded-xl border border-border bg-card p-4">
                    <p className="mb-2 text-xs font-semibold uppercase tracking-wider text-muted">
                        Timeline
                    </p>
                    <InfoRow icon={Calendar} label="Created" value={formatDate(lead.createdAt)} />
                    {lead.lastContactDate && (
                        <InfoRow icon={Calendar} label="Last Contact" value={formatDate(lead.lastContactDate)} />
                    )}
                    {lead.nextFollowupDate && (
                        <InfoRow icon={Calendar} label="Next Follow-up" value={formatDate(lead.nextFollowupDate)} />
                    )}
                </div>

                {lead.tags.length > 0 && (
                    <div className="rounded-xl border border-border bg-card p-4">
                        <p className="mb-2 text-xs font-semibold uppercase tracking-wider text-muted">
                            Tags
                        </p>
                        <div className="flex flex-wrap gap-1.5">
                            {lead.tags.map((tag) => (
                                <Badge key={tag} variant="secondary">{tag}</Badge>
                            ))}
                        </div>
                    </div>
                )}

                {lead.notes && (
                    <div className="rounded-xl border border-border bg-card p-4">
                        <p className="mb-2 text-xs font-semibold uppercase tracking-wider text-muted">
                            Notes
                        </p>
                        <p className="text-sm text-foreground whitespace-pre-wrap">{lead.notes}</p>
                    </div>
                )}

                {currentIndex >= 0 && currentIndex < KANBAN_COLUMNS.length - 1 && lead.status !== 'LOST' && (
                    <div className="flex gap-3 pt-2">
                        <Button
                            variant="outline"
                            className="flex-1"
                            disabled={isPending}
                            onClick={() => handleAdvance('LOST')}
                        >
                            Mark as Lost
                        </Button>
                        <Button
                            className="flex-1"
                            disabled={isPending}
                            onClick={() => handleAdvance(KANBAN_COLUMNS[currentIndex + 1])}
                        >
                            Move to {LEAD_STATUS_LABELS[KANBAN_COLUMNS[currentIndex + 1]]}
                        </Button>
                    </div>
                )}
            </div>
        </Sheet>
    );
}
