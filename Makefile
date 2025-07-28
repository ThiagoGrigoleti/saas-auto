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

deploy: ## Deploy to environment (usage: make deploy ENV=development)
	@./infrastructure/scripts/deploy.sh $(ENV)

deploy-dev: ## Deploy to development
	@./infrastructure/scripts/deploy.sh development

deploy-prod: ## Deploy to production
	@./infrastructure/scripts/deploy.sh production

health-full: ## Complete health check
	@./infrastructure/scripts/health-check.sh

logs: ## Show all logs
	docker-compose -f docker-compose.dev.yml logs -f

status: ## Show container status
	docker-compose -f docker-compose.dev.yml ps

restart: ## Restart all services
	docker-compose -f docker-compose.dev.yml restart

update: ## Update dependencies
	npm update --workspaces

security-check: ## Run security audit
	npm audit --audit-level=high

fix-build: ## Fix build issues
	@./tools/scripts/fix-build.sh

clean-all: ## Clean everything and reinstall
	@echo "🧹 Deep cleaning..."
	@find . -name "node_modules" -type d -prune -exec rm -rf {} + 2>/dev/null || true
	@find . -name "dist" -type d -prune -exec rm -rf {} + 2>/dev/null || true
	@find . -name "package-lock.json" -delete 2>/dev/null || true
	@echo "✅ Cleaned!"
