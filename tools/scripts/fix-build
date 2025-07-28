#!/bin/bash
set -euo pipefail

echo "🔧 Fixing build issues..."

# Limpar tudo
echo "🧹 Cleaning up..."
find . -name "node_modules" -type d -prune -exec rm -rf {} + 2>/dev/null || true
find . -name "dist" -type d -prune -exec rm -rf {} + 2>/dev/null || true
find . -name "package-lock.json" -delete 2>/dev/null || true

# Reinstalar tudo na ordem correta
echo "📦 Installing root dependencies..."
npm install

echo "📦 Installing package dependencies..."
cd packages/shared && npm install && cd ../..
cd packages/logger && npm install && cd ../..

echo "📦 Installing app dependencies..."
cd apps/api && npm install && cd ../..
cd apps/web && npm install && cd ../..

# Build na ordem correta
echo "🔨 Building packages..."
cd packages/shared && npm run build && cd ../..
cd packages/logger && npm run build && cd ../..

echo "🔨 Building apps..."
cd apps/api && npm run build && cd ../..

echo "✅ Build fix completed!"
