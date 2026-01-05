#!/bin/bash
set -euo pipefail

echo "🔍 SaaS Auto Health Check"
echo "========================"

# Initialize status flags
API_HEALTHY=true
DB_HEALTHY=true
REDIS_HEALTHY=true

# Check API
echo -n "API Health: "
if curl -sf http://localhost:3000/health > /dev/null; then
    echo "✅ Healthy"
    API_STATUS=$(curl -s http://localhost:3000/health | jq -r '.status')
    echo "  Status: $API_STATUS"
else
    echo "❌ Unhealthy"
    API_HEALTHY=false
fi

# Check Database
echo -n "Database: "
if docker-compose exec -T postgres pg_isready -U postgres > /dev/null 2>&1; then
    echo "✅ Connected"
else
    echo "❌ Connection failed"
    DB_HEALTHY=false
fi

# Check Redis
echo -n "Redis: "
if docker-compose exec -T redis redis-cli ping > /dev/null 2>&1; then
    echo "✅ Connected"
else
    echo "❌ Connection failed"
    REDIS_HEALTHY=false
fi

# Check logs for errors
echo -n "Recent Errors: "
ERROR_COUNT=$(docker-compose logs api --tail=100 2>/dev/null | grep -i error | wc -l || echo "0")
if [ "$ERROR_COUNT" -eq 0 ]; then
    echo "✅ No recent errors"
else
    echo "⚠️  $ERROR_COUNT errors found in last 100 log lines"
fi

# Check disk space
echo -n "Disk Space: "
DISK_USAGE=$(df / | awk 'NR==2 {print $5}' | sed 's/%//')
if [ "$DISK_USAGE" -lt 80 ]; then
    echo "✅ ${DISK_USAGE}% used"
else
    echo "⚠️  ${DISK_USAGE}% used (getting full)"
fi

echo ""
echo "🎯 Quick Access:"
echo "  API: http://localhost:3000"
echo "  Docs: http://localhost:3000/api-docs"
echo "  Metrics: http://localhost:3000/metrics"
echo "  Logs: make dev-logs"

# Exit with error if any health check failed
if [ "$API_HEALTHY" = false ] || [ "$DB_HEALTHY" = false ] || [ "$REDIS_HEALTHY" = false ]; then
    echo ""
    echo "❌ Health check failed"
    exit 1
fi

echo ""
echo "✅ All systems healthy"
exit 0
