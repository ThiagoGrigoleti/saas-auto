"use strict";
var __importDefault = (this && this.__importDefault) || function (mod) {
    return (mod && mod.__esModule) ? mod : { "default": mod };
};
Object.defineProperty(exports, "__esModule", { value: true });
exports.logger = void 0;
const winston_1 = __importDefault(require("winston"));
class StructuredLogger {
    constructor() {
        this.logger = winston_1.default.createLogger({
            level: process.env.LOG_LEVEL || 'info',
            format: winston_1.default.format.combine(winston_1.default.format.timestamp(), winston_1.default.format.errors({ stack: true }), winston_1.default.format.json()),
            transports: [
                new winston_1.default.transports.Console(),
                new winston_1.default.transports.File({ filename: 'logs/error.log', level: 'error' }),
                new winston_1.default.transports.File({ filename: 'logs/combined.log' })
            ]
        });
    }
    info(message, context, meta) {
        this.logger.info(message, { context, meta, timestamp: new Date() });
    }
    error(message, error, context, meta) {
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
    warn(message, context, meta) {
        this.logger.warn(message, { context, meta, timestamp: new Date() });
    }
    debug(message, context, meta) {
        this.logger.debug(message, { context, meta, timestamp: new Date() });
    }
}
exports.logger = new StructuredLogger();
//# sourceMappingURL=index.js.map