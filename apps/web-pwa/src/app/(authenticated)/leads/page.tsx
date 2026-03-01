"use client";

import { useState, useCallback } from 'react';
import { Search } from 'lucide-react';
import { Input } from '@/components/ui/input';
import { useLeads } from '@/features/leads/hooks/useLeads';
import { KanbanBoard } from '@/features/leads/components/KanbanBoard';
import { LeadDetailSheet } from '@/features/leads/components/LeadDetailSheet';
import type { Lead, LeadFilter } from '@/features/leads/types/lead';

const PAGE_SIZE = 100;

export default function LeadsPage() {
    const [filters, setFilters] = useState<LeadFilter>({});
    const [selectedLead, setSelectedLead] = useState<Lead | null>(null);
    const [detailOpen, setDetailOpen] = useState(false);

    const { data, isLoading, isError } = useLeads({
        page: 0,
        size: PAGE_SIZE,
        sort: 'createdAt,desc',
        filters,
    });

    const handleSearch = useCallback((e: React.ChangeEvent<HTMLInputElement>) => {
        const value = e.target.value.trim();
        setFilters((prev) => ({
            ...prev,
            search: value || undefined,
        }));
    }, []);

    const handleLeadClick = useCallback((lead: Lead) => {
        setSelectedLead(lead);
        setDetailOpen(true);
    }, []);

    const handleCloseDetail = useCallback(() => {
        setDetailOpen(false);
        setSelectedLead(null);
    }, []);

    return (
        <div className="min-h-screen bg-background p-6">
            <div className="mx-auto max-w-[1600px] space-y-6">
                <div className="flex items-center justify-between gap-4">
                    <div>
                        <h1 className="text-xl font-semibold text-foreground">Leads</h1>
                        <p className="mt-1 text-sm text-muted">
                            {data && !isLoading
                                ? `${data.totalElements} lead${data.totalElements !== 1 ? 's' : ''} in pipeline`
                                : 'Loading leads...'}
                        </p>
                    </div>
                    <div className="relative w-72">
                        <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-muted" />
                        <Input
                            placeholder="Search leads..."
                            className="pl-9"
                            onChange={handleSearch}
                        />
                    </div>
                </div>

                {isError && (
                    <div className="rounded-2xl border border-destructive/20 bg-destructive/5 p-6 text-center text-sm text-destructive">
                        Failed to load leads. Please try again later.
                    </div>
                )}

                <KanbanBoard
                    leads={data?.content ?? []}
                    isLoading={isLoading}
                    onLeadClick={handleLeadClick}
                />

                <LeadDetailSheet
                    lead={selectedLead}
                    open={detailOpen}
                    onClose={handleCloseDetail}
                />
            </div>
        </div>
    );
}
