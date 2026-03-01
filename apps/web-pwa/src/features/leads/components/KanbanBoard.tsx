import { Skeleton } from '@/components/ui/skeleton';
import { cn } from '@/lib/cn';
import type { Lead, LeadStatus } from '../types/lead';
import { LEAD_STATUS_LABELS, KANBAN_COLUMNS } from '../types/lead';
import { LeadCard } from './LeadCard';

interface KanbanBoardProps {
    leads: Lead[];
    isLoading: boolean;
    onLeadClick?: (lead: Lead) => void;
}

function groupByStatus(leads: Lead[]): Record<LeadStatus, Lead[]> {
    const groups: Record<string, Lead[]> = {};
    for (const col of KANBAN_COLUMNS) {
        groups[col] = [];
    }
    for (const lead of leads) {
        if (groups[lead.status]) {
            groups[lead.status].push(lead);
        }
    }
    return groups as Record<LeadStatus, Lead[]>;
}

function ColumnSkeleton() {
    return (
        <div className="flex min-w-[280px] flex-col gap-3">
            <div className="flex items-center justify-between rounded-xl bg-card px-4 py-3 border border-border">
                <Skeleton className="h-4 w-20" />
                <Skeleton className="h-5 w-8 rounded-full" />
            </div>
            {Array.from({ length: 3 }).map((_, i) => (
                <Skeleton key={i} className="h-36 w-full rounded-xl" />
            ))}
        </div>
    );
}

export function KanbanBoard({ leads, isLoading, onLeadClick }: KanbanBoardProps) {
    if (isLoading) {
        return (
            <div className="flex gap-4 overflow-x-auto pb-4">
                {KANBAN_COLUMNS.map((col) => (
                    <ColumnSkeleton key={col} />
                ))}
            </div>
        );
    }

    const grouped = groupByStatus(leads);

    return (
        <div className="flex gap-4 overflow-x-auto pb-4">
            {KANBAN_COLUMNS.map((status) => {
                const columnLeads = grouped[status] || [];
                return (
                    <div
                        key={status}
                        className={cn(
                            'flex min-w-[280px] max-w-[320px] flex-1 flex-col gap-3',
                        )}
                    >
                        <div className="flex items-center justify-between rounded-xl bg-card px-4 py-3 border border-border">
                            <span className="text-xs font-semibold uppercase tracking-wider text-foreground">
                                {LEAD_STATUS_LABELS[status]}
                            </span>
                            <span className="flex h-6 min-w-6 items-center justify-center rounded-full bg-surface px-1.5 text-xs font-semibold text-muted">
                                {columnLeads.length}
                            </span>
                        </div>

                        <div className="flex flex-col gap-2.5">
                            {columnLeads.length === 0 && (
                                <div className="flex h-24 items-center justify-center rounded-xl border border-dashed border-border">
                                    <span className="text-xs text-muted">No leads</span>
                                </div>
                            )}
                            {columnLeads.map((lead) => (
                                <LeadCard
                                    key={lead.id}
                                    lead={lead}
                                    onClick={onLeadClick}
                                />
                            ))}
                        </div>
                    </div>
                );
            })}
        </div>
    );
}
