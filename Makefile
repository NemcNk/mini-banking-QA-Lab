# Single entry point of the project. Run `make help`.
COMPOSE = docker compose -f infrastructure/compose/docker-compose.yml --env-file .env
BACKEND = mvn -B -Dstyle.color=always -f backend/pom.xml
QA      = mvn -B -Dstyle.color=always -f qa-automation/pom.xml

.DEFAULT_GOAL := help

.PHONY: help
help: ## List the targets
	@echo ""
	@echo "$(CYAN)$(BOLD)Mini Banking — Make Commands$(RESET)"
	@echo "$(DIM)----------------------------------------$(RESET)"
	@grep -E '^[a-zA-Z_-]+:.*## ' $(MAKEFILE_LIST) | \
	awk -F':.*## ' '{printf "  \033[36m%-22s\033[0m %s\n", $$1, $$2}'
	@echo ""

.env:
	cp .env.example .env

## ---- Environment ----
.PHONY: up up-observability down reset logs
up: .env ## Start the base environment (backend, PostgreSQL, Kafka, Redis, Colvir mock, Toxiproxy)
	@echo "$(INFO) Starting infrastructure..."
	$(COMPOSE) up -d --build --wait
	@echo "$(SUCCESS) Infrastructure started!"

up-observability: .env ## Start the base environment plus the observability profile
	$(COMPOSE) --profile observability up -d --build --wait

down: .env ## Stop and remove the environment with its data
	@echo "$(WARN) Stopping infrastructure..."
	$(COMPOSE) --profile observability down -v
	@echo "$(SUCCESS) Infrastructure stopped!"

logs: .env ## Follow the backend log
	$(COMPOSE) logs -f backend

## ---- Build and tests ----
.PHONY: build test test-unit test-contract test-api test-api-readonly test-smoke test-integration test-messaging test-e2e test-all

build: ## Build the backend without tests
	$(BACKEND) -DskipTests package

test: ## L1 unit, L5 contract and architecture tests (no environment needed)
	$(BACKEND) verify

test-unit: ## L1 unit tests of the domain
	$(BACKEND) -pl domain test

test-contract: ## L5 core banking port contract tests and architecture rules
	$(BACKEND) -pl infrastructure,api -am verify

test-smoke: ## Smoke tests against the running environment (make up first)
	$(QA) -pl api-tests -am test -Dgroups=smoke

test-api: ## L2 API tests against a FRESH environment (make down, make up first): some tests lock customers
	$(QA) -pl api-tests -am test

test-api-readonly: ## L2 API tests that can be repeated on a running environment (no lock or PIN-creation tests)
	$(QA) -pl api-tests -am test -Dgroups='!stateful'

test-integration: ## L3 integration and data tests (planned: sprint 4)
	@echo "Planned for sprint 4 (days 8-9)"

test-messaging: ## L4 messaging tests (planned: sprint 5)
	@echo "Planned for sprint 5 (days 10-11)"

test-e2e: ## L6 end-to-end tests (planned: sprint 7)
	@echo "Planned for sprint 7 (days 14-15)"

test-all: test test-api ## Everything available except mobile end-to-end tests
