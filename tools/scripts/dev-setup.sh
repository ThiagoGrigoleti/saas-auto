#!/bin/bash
set -euo pipefail

echo "🚀 SaaS Auto Development Setup"
echo "=============================="

# Check prerequisites
echo "📋 Checking prerequisites..."

command -v node >/dev/null 2>&1 || { echo "❌ Node.js is required but not installed."; exit 1; }
command -v docker >/dev/null 2>&1 || { echo "❌ Docker is required but not installed."; exit 1; }
command -v git >/dev/null 2>&1 || { echo "❌ Git is required but not installed."; exit 1; }

echo "✅ Prerequisites check passed"

# Install dependencies
echo "📦 Installing dependencies..."
npm install

# Create .env if it doesn't exist
if [ ! -f ".env" ]; then
    echo "📝 Creating .env file..."
    cp .env.example .env
    echo "⚠️  Please edit .env file with your configuration before continuing"
fi

# Build packages
echo "🔨 Building packages..."
npm run build --workspaces --if-present

# Start development environment
echo "🐳 Starting development environment..."
make dev

# Wait for services
echo "⏳ Waiting for services to start..."
sleep 15

# Health check
echo "🔍 Running health check..."
make health

echo ""
echo "🎉 Setup complete!"
echo ""
echo "📚 Next steps:"
echo "  1. Edit .env file if needed"
echo "  2. Visit http://localhost:3000/api-docs for API documentation"
echo "  3. Run 'make dev-logs' to see live logs"
echo "  4. Run 'make health-full' for detailed health check"
echo ""
echo "🛠️  Useful commands:"
echo "  make dev          # Start development"
echo "  make dev-logs     # View logs"
echo "  make health       # Quick health check"
echo "  make clean        # Clean everything"
echo ""
