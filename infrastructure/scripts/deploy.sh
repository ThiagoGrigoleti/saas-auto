#!/bin/bash
set -euo pipefail

ENVIRONMENT=${1:-development}
VERSION=${2:-latest}

echo "🚀 Deploying SaaS Auto to $ENVIRONMENT environment..."

# Check if .env file exists
if [ ! -f ".env" ]; then
    echo "❌ .env file not found. Please copy .env.example to .env and configure it."
    exit 1
fi

# Load environment variables safely
set -a
source .env
set +a

# Build images
echo "📦 Building Docker images..."
docker-compose build

# Deploy based on environment
case $ENVIRONMENT in
    "development")
        echo "🔧 Deploying to development..."
        docker-compose -f docker-compose.yml up -d
        ;;
    "production")
        echo "🚀 Deploying to production..."
        # Add production deployment logic here
        docker-compose -f docker-compose.yml up -d
        ;;
    *)
        echo "❌ Unknown environment: $ENVIRONMENT"
        echo "Available environments: development, production"
        exit 1
        ;;
esac

# Health check
echo "🔍 Performing health check..."
sleep 10

if curl -f http://localhost:3000/health > /dev/null 2>&1; then
    echo "✅ Deployment successful! API is healthy."
else
    echo "❌ Deployment failed! API health check failed."
    exit 1
fi

echo "🎉 Deployment to $ENVIRONMENT completed successfully!"
