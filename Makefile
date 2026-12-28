.DEFAULT_GOAL := help

-include .env
export

API_DIR := apps/api
WEB_DIR := apps/web
COMPOSE := docker compose

.PHONY: help install dev api web \
	db-up db-down db-reset \
	docker-up docker-down docker-build \
	build build-api build-web \
	test test-api lint format clean

help: ## Show available commands
	@awk 'BEGIN {FS = ":.*## "; printf "\nUsage:\n  make <target>\n\nTargets:\n"} \
		/^[a-zA-Z0-9_-]+:.*## / {printf "  %-14s %s\n", $$1, $$2}' $(MAKEFILE_LIST)

## --- Setup ---

install: ## Install frontend dependencies
	cd $(WEB_DIR) && bun install

## --- Local Development ---

db-up: ## Start local Postgres container
	$(COMPOSE) up -d postgres

db-down: ## Stop local Compose containers
	$(COMPOSE) down

db-reset: ## Wipe Postgres volume and restart fresh
	$(COMPOSE) down -v && $(COMPOSE) up -d postgres

api: db-up ## Run Spring Boot API locally (with Postgres)
	cd $(API_DIR) && SPRING_DOCKER_COMPOSE_FILE=../../compose.yaml ./gradlew bootRun

web: ## Run Next.js dev server locally
	cd $(WEB_DIR) && bun run dev

dev: db-up ## Start Postgres, API, and Web together locally
	@sh -c 'trap "kill 0" INT TERM; \
		(cd $(API_DIR) && SPRING_DOCKER_COMPOSE_FILE=../../compose.yaml ./gradlew bootRun) & \
		(cd $(WEB_DIR) && bun run dev) & \
		wait'

## --- Docker (Full Stack) ---

docker-build: ## Build API and Web Docker images
	$(COMPOSE) --profile full build

docker-up: ## Build and run full containerized stack
	$(COMPOSE) --profile full up --build

docker-down: ## Stop full containerized stack
	$(COMPOSE) --profile full down

## --- Build, Test & Lint ---

build-api: ## Build executable Spring Boot JAR
	cd $(API_DIR) && ./gradlew bootJar

build-web: ## Build Next.js production bundle
	cd $(WEB_DIR) && bun run build

build: build-api build-web ## Build both API and Web

test-api: ## Run Spring Boot test suite
	cd $(API_DIR) && ./gradlew test

test: test-api ## Run all test suites

lint: ## Run Biome lint/check on Web
	cd $(WEB_DIR) && bun run lint

format: ## Format Web code with Biome
	cd $(WEB_DIR) && bun run format

clean: ## Remove local build artifacts
	cd $(API_DIR) && ./gradlew clean
	rm -rf $(WEB_DIR)/.next $(WEB_DIR)/out
