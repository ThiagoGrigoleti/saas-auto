import { useQuery, useMutation, useQueryClient, keepPreviousData } from '@tanstack/react-query';
import { api } from '@/lib/axios';
import type { Lead, LeadFilter, LeadStatus } from '../types/lead';
import type { Page } from '@/features/inventory/types/vehicle';

interface UseLeadsParams {
    page: number;
    size: number;
    sort?: string;
    filters?: LeadFilter;
}

async function fetchLeads({ page, size, sort, filters }: UseLeadsParams): Promise<Page<Lead>> {
    const params: Record<string, string | number> = { page, size };

    if (sort) params.sort = sort;
    if (filters?.status) params.status = filters.status;
    if (filters?.source) params.source = filters.source;
    if (filters?.qualification) params.qualification = filters.qualification;
    if (filters?.assignedToId) params.assignedToId = filters.assignedToId;
    if (filters?.search) params.search = filters.search;

    const response = await api.get<Page<Lead>>('/api/leads/v1/leads', { params });
    return response.data;
}

export function useLeads(params: UseLeadsParams) {
    return useQuery({
        queryKey: ['leads', params],
        queryFn: () => fetchLeads(params),
        placeholderData: keepPreviousData,
    });
}

async function updateLeadStatus(id: string, status: LeadStatus): Promise<Lead> {
    const response = await api.patch<Lead>(`/api/leads/v1/leads/${id}/status`, null, {
        params: { status },
    });
    return response.data;
}

export function useUpdateLeadStatus() {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: ({ id, status }: { id: string; status: LeadStatus }) =>
            updateLeadStatus(id, status),
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['leads'] });
        },
    });
}
