import winston from 'winston';

interface LogContext {
  tenantId?: string;
  userId?: string;
  requestId?: string;
  operation?: string;
  [key: string]: any;
}

class StructuredLogger {
  private logger: winston.Logger;
  
  constructor() {
    this.logger = winston.createLogger({
      level: process.env.LOG_LEVEL || 'info',
      format: winston.format.combine(
        winston.format.timestamp(),
        winston.format.errors({ stack: true }),
        winston.format.json()
      ),
      transports: [
        new winston.transports.Console(),
        new winston.transports.File({ filename: 'logs/error.log', level: 'error' }),
        new winston.transports.File({ filename: 'logs/combined.log' })
      ]
    });
  }
  
  info(message: string, context?: LogContext, meta?: any) {
    this.logger.info(message, { context, meta, timestamp: new Date() });
  }
  
  error(message: string, error?: Error, context?: LogContext, meta?: any) {
    this.logger.error(message, {
      context,
      meta,
      error: error ? {
        message: error.message,
        stack: error.stack,
        name: error.name
      } : undefined,
      timestamp: new Date()
    });
  }
  
  warn(message: string, context?: LogContext, meta?: any) {
    this.logger.warn(message, { context, meta, timestamp: new Date() });
  }
  
  debug(message: string, context?: LogContext, meta?: any) {
    this.logger.debug(message, { context, meta, timestamp: new Date() });
  }
}

export const logger = new StructuredLogger();
export type { LogContext };
