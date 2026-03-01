import { Trophy, TrendingDown } from 'lucide-react';
import { Badge } from '@/components/ui/badge';
import {
    Table,
    TableHeader,
    TableBody,
    TableRow,
    TableHead,
    TableCell,
} from '@/components/ui/table';
import { cn } from '@/lib/cn';
import type { SimulationResult } from '../types/simulation';

interface SimulationResultsProps {
    results: SimulationResult[];
}

function formatCurrency(value: number): string {
    return new Intl.NumberFormat('pt-BR', {
        style: 'currency',
        currency: 'BRL',
        minimumFractionDigits: 2,
    }).format(value);
}

function groupByTerm(results: SimulationResult[]): Map<number, SimulationResult[]> {
    const grouped = new Map<number, SimulationResult[]>();
    for (const r of results) {
        const existing = grouped.get(r.term) ?? [];
        existing.push(r);
        grouped.set(r.term, existing);
    }
    return new Map([...grouped.entries()].sort(([a], [b]) => a - b));
}

export function SimulationResults({ results }: SimulationResultsProps) {
    if (results.length === 0) return null;

    const grouped = groupByTerm(results);

    return (
        <div className="space-y-6">
            <div className="rounded-xl border border-border bg-card p-6">
                <p className="mb-4 text-xs font-semibold uppercase tracking-wider text-muted">
                    Installment Summary
                </p>

                <div className="grid gap-4 sm:grid-cols-3">
                    <SummaryCard
                        label="Best Installment"
                        result={results.find((r) => r.bestInstallment)}
                        icon={<TrendingDown size={16} className="text-success" />}
                    />
                    <SummaryCard
                        label="Best Commission"
                        result={results.find((r) => r.bestProfit)}
                        icon={<Trophy size={16} className="text-warning" />}
                    />
                    <div className="flex flex-col items-center justify-center rounded-xl bg-background px-4 py-5">
                        <p className="text-xs text-muted">Total Scenarios</p>
                        <p className="mt-1 text-2xl font-bold text-foreground">{results.length}</p>
                    </div>
                </div>
            </div>

            {Array.from(grouped.entries()).map(([term, termResults]) => (
                <div key={term} className="rounded-xl border border-border bg-card">
                    <div className="flex items-center justify-between border-b border-border px-6 py-4">
                        <p className="text-sm font-semibold text-foreground">{term} Installments</p>
                        <Badge variant="secondary">{termResults.length} options</Badge>
                    </div>
                    <div className="overflow-x-auto">
                        <Table>
                            <TableHeader>
                                <TableRow>
                                    <TableHead>Bank</TableHead>
                                    <TableHead>Table</TableHead>
                                    <TableHead className="text-right">Monthly</TableHead>
                                    <TableHead className="text-right">Commission</TableHead>
                                    <TableHead className="text-right">Tags</TableHead>
                                </TableRow>
                            </TableHeader>
                            <TableBody>
                                {termResults.map((r, i) => (
                                    <TableRow
                                        key={`${r.bankName}-${r.tableName}-${i}`}
                                        className={cn(
                                            (r.bestInstallment || r.bestProfit) && 'bg-primary/[0.03]'
                                        )}
                                    >
                                        <TableCell className="font-medium">{r.bankName}</TableCell>
                                        <TableCell className="text-muted">{r.tableName || '-'}</TableCell>
                                        <TableCell className="text-right font-mono text-sm">
                                            {formatCurrency(r.monthlyInstallment)}
                                        </TableCell>
                                        <TableCell className="text-right font-mono text-sm">
                                            {formatCurrency(r.totalCommission)}
                                        </TableCell>
                                        <TableCell className="text-right">
                                            <div className="flex justify-end gap-1.5">
                                                {r.bestInstallment && (
                                                    <Badge variant="success">Lowest</Badge>
                                                )}
                                                {r.bestProfit && (
                                                    <Badge variant="warning">Top Profit</Badge>
                                                )}
                                            </div>
                                        </TableCell>
                                    </TableRow>
                                ))}
                            </TableBody>
                        </Table>
                    </div>
                </div>
            ))}
        </div>
    );
}

function SummaryCard({
    label,
    result,
    icon,
}: {
    label: string;
    result: SimulationResult | undefined;
    icon: React.ReactNode;
}) {
    if (!result) return null;

    return (
        <div className="flex flex-col items-center rounded-xl bg-background px-4 py-5 text-center">
            <div className="mb-2">{icon}</div>
            <p className="text-xs text-muted">{label}</p>
            <p className="mt-1 text-lg font-bold text-foreground">
                {formatCurrency(result.monthlyInstallment)}
            </p>
            <p className="mt-0.5 text-xs text-muted">
                {result.bankName} - {result.term}x
            </p>
        </div>
    );
}
