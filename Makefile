.PHONY: help dev build test clean

help: ## Show help
	@echo 'Usage: make [target]'
	@echo 'Targets:'
	@awk 'BEGIN {FS = ":.*?## "} /^[a-zA-Z_-]+:.*?## / {printf "  %-15s %s\n", $$1, $$2}' $(MAKEFILE_LIST)

install: ## Install dependencies
	npm install

dev: ## Start development environment
	docker-compose -f docker-compose.dev.yml up -d

dev-logs: ## Show development logs
	docker-compose -f docker-compose.dev.yml logs -f

dev-down: ## Stop development environment
	docker-compose -f docker-compose.dev.yml down

api-logs: ## Show API logs
	docker-compose -f docker-compose.dev.yml logs -f api

build: ## Build all applications
	npm run build --workspaces

test: ## Run tests
	npm run test --workspaces

clean: ## Clean containers and volumes
	docker-compose -f docker-compose.dev.yml down -v

setup: ## Initial setup
	@echo "🚀 Setting up SaaS Auto..."
	npm install
	@echo "✅ Setup complete! Run 'make dev' to start."

health: ## Check if services are running
	@echo "🔍 Checking services..."
	@curl -s http://localhost:3000/health || echo "❌ API not running"
	@echo "✅ Health check complete"
