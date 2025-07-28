#!/bin/bash
set -euo pipefail

echo "🔨 Smart Build - Building in correct order..."

# Função para verificar se build foi bem sucedido
check_build() {
    local package_path="$1"
    local package_name="$2"

    if [ -d "$package_path/dist" ] && [ "$(ls -A $package_path/dist 2>/dev/null)" ]; then
        echo "✅ $package_name built successfully"
        return 0
    else
        echo "❌ $package_name build failed"
        return 1
    fi
}

# Limpar builds anteriores
echo "🧹 Cleaning previous builds..."
find . -name "dist" -type d -not -path "./node_modules/*" -exec rm -rf {} + 2>/dev/null || true

# Build packages na ordem de dependência
echo "📦 Building shared packages..."

echo "Building shared..."
cd packages/shared
npm run build
cd ../..
check_build "packages/shared" "shared"

echo "Building logger..."
cd packages/logger
npm run build
cd ../..
check_build "packages/logger" "logger"

echo "Building monitoring..."
cd packages/monitoring
npm run build
cd ../..
check_build "packages/monitoring" "monitoring"

# Reinstalar dependências da API para pegar os packages atualizados
echo "🔄 Refreshing API dependencies..."
cd apps/api
npm install
cd ../..

# Build apps
echo "🏗️ Building applications..."

echo "Building API..."
cd apps/api
npm run build
cd ../..
check_build "apps/api" "api"

echo "Building Web..."
cd apps/web
if [ -f "package.json" ] && grep -q "react-scripts" package.json; then
    npm run build
    echo "✅ Web built successfully"
else
    echo "⚠️ Web app not properly configured, skipping..."
fi
cd ../..

echo "🎉 Smart build completed!"
