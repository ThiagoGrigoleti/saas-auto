interface LogContext {
    tenantId?: string;
    userId?: string;
    requestId?: string;
    operation?: string;
    [key: string]: any;
}
declare class StructuredLogger {
    private logger;
    constructor();
    info(message: string, context?: LogContext, meta?: any): void;
    error(message: string, error?: Error, context?: LogContext, meta?: any): void;
    warn(message: string, context?: LogContext, meta?: any): void;
    debug(message: string, context?: LogContext, meta?: any): void;
}
export declare const logger: StructuredLogger;
export type { LogContext };
//# sourceMappingURL=index.d.ts.map