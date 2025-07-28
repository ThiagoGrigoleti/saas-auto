"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.updateBusinessMetrics = exports.recordHttpRequest = exports.getMetrics = exports.cacheHitRate = exports.databaseConnections = exports.leadsTotal = exports.activeUsers = exports.httpRequestDuration = exports.httpRequestsTotal = void 0;
const prom_client_1 = require("prom-client");
// HTTP Request metrics
exports.httpRequestsTotal = new prom_client_1.Counter({
    name: 'http_requests_total',
    help: 'Total number of HTTP requests',
    labelNames: ['method', 'route', 'status_code']
});
exports.httpRequestDuration = new prom_client_1.Histogram({
    name: 'http_request_duration_seconds',
    help: 'HTTP request duration in seconds',
    labelNames: ['method', 'route'],
    buckets: [0.1, 0.3, 0.5, 0.7, 1, 3, 5, 7, 10]
});
// Business metrics
exports.activeUsers = new prom_client_1.Gauge({
    name: 'active_users_total',
    help: 'Number of active users'
});
exports.leadsTotal = new prom_client_1.Gauge({
    name: 'leads_total',
    help: 'Total number of leads by status',
    labelNames: ['status', 'tenant_id']
});
// System metrics
exports.databaseConnections = new prom_client_1.Gauge({
    name: 'database_connections_active',
    help: 'Number of active database connections'
});
exports.cacheHitRate = new prom_client_1.Gauge({
    name: 'cache_hit_rate',
    help: 'Cache hit rate percentage'
});
// Export metrics endpoint
const getMetrics = () => prom_client_1.register.metrics();
exports.getMetrics = getMetrics;
// Helper functions
const recordHttpRequest = (method, route, statusCode, duration) => {
    exports.httpRequestsTotal.inc({ method, route, status_code: statusCode.toString() });
    exports.httpRequestDuration.observe({ method, route }, duration / 1000);
};
exports.recordHttpRequest = recordHttpRequest;
const updateBusinessMetrics = (metrics) => {
    if (metrics.activeUsers !== undefined) {
        exports.activeUsers.set(metrics.activeUsers);
    }
    if (metrics.leadsCount) {
        metrics.leadsCount.forEach(({ status, tenantId, count }) => {
            exports.leadsTotal.set({ status, tenant_id: tenantId }, count);
        });
    }
    if (metrics.dbConnections !== undefined) {
        exports.databaseConnections.set(metrics.dbConnections);
    }
    if (metrics.cacheHitRate !== undefined) {
        exports.cacheHitRate.set(metrics.cacheHitRate);
    }
};
exports.updateBusinessMetrics = updateBusinessMetrics;
