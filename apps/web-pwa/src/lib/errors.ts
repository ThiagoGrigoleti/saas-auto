export interface ProblemDetail {
    type: string;
    title: string;
    status: number;
    detail: string;
    instance?: string;
    timestamp?: string;
    errors?: Record<string, string>;
}

export function isProblemDetail(data: unknown): data is ProblemDetail {
    if (typeof data !== 'object' || data === null) return false;
    const obj = data as Record<string, unknown>;
    return (
        typeof obj.type === 'string' &&
        typeof obj.title === 'string' &&
        typeof obj.status === 'number' &&
        typeof obj.detail === 'string'
    );
}

export function problemMessage(problem: ProblemDetail): string {
    return problem.detail || problem.title || 'An unexpected error occurred';
}
