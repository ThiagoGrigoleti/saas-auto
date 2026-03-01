"use client";

import { useState, useCallback } from 'react';
import { Search, Phone, Mail } from 'lucide-react';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Button } from '@/components/ui/button';
import { cn } from '@/lib/cn';
import { useLeads } from '@/features/leads/hooks/useLeads';
import { LEAD_SOURCE_LABELS } from '@/features/leads/types/lead';
import type { Lead } from '@/features/leads/types/lead';

interface StepSelectLeadProps {
    selected: Lead | null;
    onSelect: (lead: Lead) => void;
    onNext: () => void;
}

export function StepSelectLead({ selected, onSelect, onNext }: StepSelectLeadProps) {
    const [search, setSearch] = useState('');

    const { data, isLoading } = useLeads({
        page: 0,
        size: 50,
        sort: 'createdAt,desc',
        filters: search ? { search } : {},
    });

    const handleSearch = useCallback((e: React.ChangeEvent<HTMLInputElement>) => {
        setSearch(e.target.value.trim());
    }, []);

    return (
        <div className="space-y-4">
            <div className="relative">
                <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-muted" />
                <Input
                    placeholder="Search by name, email or phone..."
                    className="pl-9"
                    onChange={handleSearch}
                />
            </div>

            <div className="max-h-[420px] space-y-2 overflow-y-auto">
                {isLoading && Array.from({ length: 5 }).map((_, i) => (
                    <Skeleton key={i} className="h-20 w-full rounded-xl" />
                ))}

                {data?.content.map((lead) => (
                    <button
                        key={lead.id}
                        type="button"
                        onClick={() => onSelect(lead)}
                        className={cn(
                            'flex w-full items-start gap-4 rounded-xl border p-4 text-left transition-colors',
                            selected?.id === lead.id
                                ? 'border-primary bg-primary/5'
                                : 'border-border bg-card hover:border-primary/50'
                        )}
                    >
                        <div className="min-w-0 flex-1">
                            <p className="text-sm font-semibold text-foreground">
                                {lead.firstName} {lead.lastName}
                            </p>
                            <div className="mt-1 flex flex-wrap items-center gap-3 text-xs text-muted">
                                <span className="flex items-center gap-1">
                                    <Mail size={11} />
                                    {lead.email}
                                </span>
                                <span className="flex items-center gap-1">
                                    <Phone size={11} />
                                    {lead.phone}
                                </span>
                            </div>
                        </div>
                        <Badge variant="secondary">{LEAD_SOURCE_LABELS[lead.source]}</Badge>
                    </button>
                ))}

                {data && data.content.length === 0 && (
                    <div className="flex h-32 items-center justify-center rounded-xl border border-dashed border-border">
                        <p className="text-sm text-muted">No leads found</p>
                    </div>
                )}
            </div>

            <div className="flex justify-end pt-2">
                <Button disabled={!selected} onClick={onNext}>
                    Continue
                </Button>
            </div>
        </div>
    );
}
