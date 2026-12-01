# WorkoutHub developer commands. Run `make` or `make help` to list them.
.DEFAULT_GOAL := help
COMPOSE := docker compose -f infra/compose.yaml
BACKEND := apps/backend

.PHONY: help infra-up infra-down infra-reset infra-logs db-shell db-reset backend backend-test backend-build

help: ## Show this help
	@grep -E '^[a-zA-Z_-]+:.*?## ' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-14s\033[0m %s\n", $$1, $$2}'

infra-up: ## Start PostgreSQL, Redis and Mailpit in Docker
	$(COMPOSE) up -d --wait

infra-down: ## Stop the infrastructure (data is kept)
	$(COMPOSE) down

infra-reset: ## Stop the infrastructure and delete all its data
	$(COMPOSE) down -v

infra-logs: ## Follow infrastructure logs
	$(COMPOSE) logs -f

db-shell: ## Open psql on the dev database
	$(COMPOSE) exec postgres psql -U workouthub -d workouthub

db-reset: ## Wipe the dev database; the next backend start re-runs migrations and re-seeds demo data
	$(COMPOSE) rm -sfv postgres
	docker volume rm -f workouthub_postgres-data
	$(COMPOSE) up -d --wait postgres

backend: infra-up ## Run the backend (dev profile) on http://localhost:8080
	cd $(BACKEND) && ./mvnw spring-boot:run

backend-test: ## Run all backend tests (needs Docker for Testcontainers)
	cd $(BACKEND) && ./mvnw verify

backend-build: ## Build the backend jar without running tests
	cd $(BACKEND) && ./mvnw -DskipTests package
