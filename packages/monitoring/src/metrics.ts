import { register, Counter, Histogram, Gauge } from 'prom-client';

// HTTP Request metrics
export const httpRequestsTotal = new Counter({
  name: 'http_requests_total',
  help: 'Total number of HTTP requests',
  labelNames: ['method', 'route', 'status_code']
});

export const httpRequestDuration = new Histogram({
  name: 'http_request_duration_seconds',
  help: 'HTTP request duration in seconds',
  labelNames: ['method', 'route'],
  buckets: [0.1, 0.3, 0.5, 0.7, 1, 3, 5, 7, 10]
});

// Business metrics
export const activeUsers = new Gauge({
  name: 'active_users_total',
  help: 'Number of active users'
});

export const leadsTotal = new Gauge({
  name: 'leads_total',
  help: 'Total number of leads by status',
  labelNames: ['status', 'tenant_id']
});

// System metrics
export const databaseConnections = new Gauge({
  name: 'database_connections_active',
  help: 'Number of active database connections'
});

export const cacheHitRate = new Gauge({
  name: 'cache_hit_rate',
  help: 'Cache hit rate percentage'
});

// Export metrics endpoint
export const getMetrics = () => register.metrics();

// Helper functions
export const recordHttpRequest = (method: string, route: string, statusCode: number, duration: number) => {
  httpRequestsTotal.inc({ method, route, status_code: statusCode.toString() });
  httpRequestDuration.observe({ method, route }, duration / 1000);
};

export const updateBusinessMetrics = (metrics: {
  activeUsers?: number;
  leadsCount?: { status: string; tenantId: string; count: number }[];
  dbConnections?: number;
  cacheHitRate?: number;
}) => {
  if (metrics.activeUsers !== undefined) {
    activeUsers.set(metrics.activeUsers);
  }
  
  if (metrics.leadsCount) {
    metrics.leadsCount.forEach(({ status, tenantId, count }) => {
      leadsTotal.set({ status, tenant_id: tenantId }, count);
    });
  }
  
  if (metrics.dbConnections !== undefined) {
    databaseConnections.set(metrics.dbConnections);
  }
  
  if (metrics.cacheHitRate !== undefined) {
    cacheHitRate.set(metrics.cacheHitRate);
  }
};
