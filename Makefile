.PHONY: help build up down restart logs clean rebuild test test-local test-watch shell db-shell

# Default target
help:
	@echo "Comandos disponíveis para Chronos Work:"
	@echo ""
	@echo "  make build        - Builda as imagens Docker"
	@echo "  make up           - Inicia os containers"
	@echo "  make down         - Para os containers"
	@echo "  make restart      - Reinicia os containers"
	@echo "  make logs         - Mostra os logs dos containers"
	@echo "  make logs-app     - Mostra os logs apenas da aplicação"
	@echo "  make logs-db      - Mostra os logs apenas do banco"
	@echo "  make clean        - Remove containers, volumes e imagens"
	@echo "  make rebuild      - Rebuild completo (clean + build + up)"
	@echo "  make shell        - Acessa o shell do container da aplicação"
	@echo "  make db-shell     - Acessa o shell do PostgreSQL"
	@echo "  make ps           - Lista os containers em execução"
	@echo "  make test         - Roda os testes no Docker"
	@echo "  make test-local   - Roda os testes localmente (sem Docker)"
	@echo "  make test-watch   - Roda os testes em modo watch (local)"
	@echo ""

# Detecta qual comando usar (docker-compose ou docker compose)
DOCKER_COMPOSE := $(shell which docker-compose 2>/dev/null)
ifndef DOCKER_COMPOSE
	DOCKER_COMPOSE := docker compose
endif

# Build das imagens
build:
	@echo "🔨 Buildando as imagens Docker..."
	$(DOCKER_COMPOSE) build --no-cache

# Inicia os containers
up:
	@echo "🚀 Iniciando os containers..."
	$(DOCKER_COMPOSE) up -d
	@echo "✅ Containers iniciados!"
	@echo "📡 Aplicação disponível em: http://localhost:8000"
	@echo "📚 Documentação API em: http://localhost:8000/docs"

# Para os containers
down:
	@echo "🛑 Parando os containers..."
	$(DOCKER_COMPOSE) down

# Reinicia os containers
restart:
	@echo "🔄 Reiniciando os containers..."
	$(DOCKER_COMPOSE) restart

# Mostra os logs
logs:
	$(DOCKER_COMPOSE) logs -f

# Logs apenas da aplicação
logs-app:
	$(DOCKER_COMPOSE) logs -f app

# Logs apenas do banco
logs-db:
	$(DOCKER_COMPOSE) logs -f postgres

# Remove tudo (containers, volumes, imagens)
clean:
	@echo "🧹 Limpando containers, volumes e imagens..."
	$(DOCKER_COMPOSE) down -v --rmi all --remove-orphans
	@echo "✅ Limpeza concluída!"

# Rebuild completo
rebuild: clean build up

# Acessa o shell do container da aplicação
shell:
	$(DOCKER_COMPOSE) exec app sh

# Acessa o shell do PostgreSQL
db-shell:
	$(DOCKER_COMPOSE) exec postgres psql -U postgres -d chronos_work

# Lista containers
ps:
	$(DOCKER_COMPOSE) ps

# Roda os testes no Docker (usa container temporário com Maven)
test:
	@echo "🧪 Rodando testes no Docker..."
	@docker run --rm -v $(PWD):/app -w /app maven:3.9-eclipse-temurin-17 mvn test

# Roda os testes localmente
test-local:
	@echo "🧪 Rodando testes localmente..."
	@mvn test

# Roda os testes em modo watch (local)
test-watch:
	@echo "🧪 Rodando testes em modo watch..."
	@mvn test -Dtest.watch=true

# Verifica status dos serviços
status:
	@echo "📊 Status dos serviços:"
	@$(DOCKER_COMPOSE) ps
	@echo ""
	@echo "🏥 Health checks:"
	@docker inspect chronos-work-postgres | grep -A 5 '"Health"' 2>/dev/null || echo "Container postgres não encontrado"
	@docker inspect chronos-work-app | grep -A 5 '"Health"' 2>/dev/null || echo "Container app não encontrado"
