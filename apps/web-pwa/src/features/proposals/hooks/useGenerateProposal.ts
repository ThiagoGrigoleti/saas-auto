import { useMutation } from '@tanstack/react-query';
import { api } from '@/lib/axios';
import type { ProposalRequest } from '../types/proposal';

async function generateProposalPdf(data: ProposalRequest): Promise<Blob> {
    const response = await api.post('/api/finance/finance/proposal/pdf', data, {
        responseType: 'blob',
    });
    return response.data;
}

export function useGenerateProposal() {
    return useMutation({
        mutationFn: generateProposalPdf,
        onSuccess: (blob) => {
            const url = URL.createObjectURL(blob);
            const link = document.createElement('a');
            link.href = url;
            link.download = 'proposta.pdf';
            link.click();
            URL.revokeObjectURL(url);
        },
    });
}
