"use client";

import Link from 'next/link';
import { ArrowLeft } from 'lucide-react';
import { ProposalWizard } from '@/features/proposals/components/ProposalWizard';

export default function NewProposalPage() {
    return (
        <div className="min-h-screen bg-background p-6">
            <div className="mx-auto max-w-3xl space-y-6">
                <div>
                    <Link
                        href="/leads"
                        className="inline-flex h-12 items-center gap-2 rounded-lg px-2 text-sm text-muted hover:text-foreground transition-colors"
                    >
                        <ArrowLeft size={16} />
                        Back to Leads
                    </Link>
                    <h1 className="mt-2 text-xl font-semibold text-foreground">
                        New Proposal
                    </h1>
                    <p className="mt-1 text-sm text-muted">
                        Select a client, vehicle, and financing scenario to generate a proposal PDF.
                    </p>
                </div>

                <ProposalWizard />
            </div>
        </div>
    );
}
