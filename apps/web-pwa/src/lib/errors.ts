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
    if (problem.errors && Object.keys(problem.errors).length > 0) {
        const fields = Object.entries(problem.errors)
            .map(([field, msg]) => `${field}: ${msg}`)
            .join('; ');
        return `${problem.detail} (${fields})`;
    }
    return problem.detail || problem.title || 'An unexpected error occurred';
}

export function extractErrorMessage(data: unknown): string | null {
    if (isProblemDetail(data)) return problemMessage(data);
    if (typeof data === 'object' && data !== null) {
        const obj = data as Record<string, unknown>;
        if (typeof obj.message === 'string') return obj.message;
        if (typeof obj.error === 'string') return obj.error;
    }
    return null;
}
