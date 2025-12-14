# 🐳 Guia Docker - Chronos Work

Este guia contém todas as informações necessárias para executar o projeto Chronos Work usando Docker e Docker Compose.

## 📋 Pré-requisitos

- Docker (versão 20.10 ou superior)
- Docker Compose (versão 1.29 ou superior)
- 2GB de RAM disponível
- 5GB de espaço em disco

## 🚀 Início Rápido

### 1. Configurar variáveis de ambiente

Copie o arquivo `.env.example` para `.env`:

```bash
cp .env.example .env
```

Edite o arquivo `.env` e configure suas variáveis (principalmente as secrets JWT):

```env
# Gere secrets seguros para produção
JWT_ACCESS_SECRET=sua-chave-secreta-aqui-min-32-caracteres
JWT_REFRESH_SECRET=sua-chave-secreta-aqui-min-32-caracteres
```

### 2. Iniciar a aplicação

```bash
# Usando Make (recomendado)
make up

# OU usando docker-compose diretamente
docker-compose up -d
```

### 3. Verificar se está funcionando

Após alguns segundos, a aplicação estará disponível:

- **API**: http://localhost:8000
- **Health Check**: http://localhost:8000/health
- **Documentação (Swagger)**: http://localhost:8000/docs
- **PostgreSQL**: localhost:5432

## 📝 Comandos Úteis (Makefile)

O projeto inclui um Makefile com comandos úteis:

```bash
make help          # Lista todos os comandos disponíveis
make build         # Builda as imagens Docker
make up            # Inicia os containers
make down          # Para os containers
make restart       # Reinicia os containers
make logs          # Mostra os logs (todos os serviços)
make logs-app      # Mostra logs apenas da aplicação
make logs-db       # Mostra logs apenas do PostgreSQL
make clean         # Remove containers, volumes e imagens
make rebuild       # Rebuild completo (clean + build + up)
make shell         # Acessa o shell do container da aplicação
make db-shell      # Acessa o PostgreSQL CLI
make ps            # Lista containers em execução
make test          # Roda os testes no Docker
make test-local    # Roda os testes localmente (sem Docker)
make test-watch    # Roda os testes em modo watch (local)
make status        # Verifica status e health dos serviços
```

## 🔧 Comandos Docker-Compose Manuais

Se preferir usar docker-compose diretamente:

### Iniciar os serviços

```bash
# Modo detached (em background)
docker-compose up -d

# Modo attached (vê os logs em tempo real)
docker-compose up
```

### Parar os serviços

```bash
# Para os containers mas mantém volumes
docker-compose down

# Para e remove volumes (CUIDADO: apaga dados do banco!)
docker-compose down -v
```

### Ver logs

```bash
# Todos os serviços
docker-compose logs -f

# Apenas a aplicação
docker-compose logs -f app

# Apenas o PostgreSQL
docker-compose logs -f postgres

# Últimas 100 linhas
docker-compose logs --tail=100 -f
```

### Rebuild da aplicação

```bash
# Rebuild sem cache
docker-compose build --no-cache

# Rebuild e restart
docker-compose up -d --build
```

### Executar comandos no container

```bash
# Shell da aplicação
docker-compose exec app sh

# Shell do PostgreSQL
docker-compose exec postgres psql -U postgres -d chronos_work

# Executar Maven
docker-compose exec app mvn clean package
```

## 🗄️ Gerenciamento do Banco de Dados

### Acessar o PostgreSQL

```bash
# Via docker-compose
docker-compose exec postgres psql -U postgres -d chronos_work

# Via cliente externo
psql -h localhost -p 5432 -U postgres -d chronos_work
```

### Backup do banco

```bash
# Criar backup
docker-compose exec postgres pg_dump -U postgres chronos_work > backup.sql

# Restaurar backup
docker-compose exec -T postgres psql -U postgres chronos_work < backup.sql
```

### Ver dados persistidos

```bash
# Listar volumes
docker volume ls | grep chronos

# Inspecionar volume
docker volume inspect chronos-work-java_postgres_data
```

## 🔍 Troubleshooting

### Container não inicia

```bash
# Ver logs detalhados
docker-compose logs app

# Verificar se o PostgreSQL está healthy
docker-compose ps

# Verificar health check
docker inspect chronos-work-postgres | grep -A 5 '"Health"'
```

### Erro de conexão com banco de dados

1. Verifique se o PostgreSQL está rodando:
   ```bash
   docker-compose ps postgres
   ```

2. Verifique os logs do banco:
   ```bash
   docker-compose logs postgres
   ```

3. Teste a conexão:
   ```bash
   docker-compose exec postgres pg_isready -U postgres
   ```

### Aplicação não responde

1. Verifique os logs:
   ```bash
   docker-compose logs -f app
   ```

2. Verifique o health check:
   ```bash
   curl http://localhost:8000/health
   ```

3. Reinicie o container:
   ```bash
   docker-compose restart app
   ```

### Rebuild completo (quando nada funciona)

```bash
# Para tudo e remove volumes
docker-compose down -v

# Remove imagens antigas
docker-compose down --rmi all

# Rebuild do zero
docker-compose build --no-cache

# Inicia novamente
docker-compose up -d
```

## 🔐 Segurança

### Boas práticas de produção

1. **Nunca comite o arquivo `.env`** com secrets reais
2. **Gere secrets fortes** para JWT:
   ```bash
   # Linux/Mac
   openssl rand -base64 32

   # OU
   cat /dev/urandom | tr -dc 'a-zA-Z0-9' | fold -w 32 | head -n 1
   ```

3. **Use variáveis de ambiente** para configurações sensíveis
4. **Altere as senhas padrão** do PostgreSQL
5. **Configure CORS** adequadamente para produção

### Usuário não-root

O container da aplicação roda com usuário não-root (`spring:spring`) por segurança.

## 📊 Monitoramento

### Health Checks

O projeto possui health checks configurados:

- **Aplicação**: `http://localhost:8000/health`
- **PostgreSQL**: Verificado automaticamente pelo Docker

```bash
# Verificar status
docker-compose ps

# Ver detalhes do health check
docker inspect chronos-work-app | grep -A 10 '"Health"'
```

### Recursos e Performance

```bash
# Ver uso de recursos
docker stats

# Ver apenas containers do projeto
docker stats chronos-work-app chronos-work-postgres
```

## 🌍 Variáveis de Ambiente

### Principais variáveis configuráveis

```env
# Banco de Dados
DB_HOST=localhost
DB_PORT=5432
DB_USERNAME=postgres
DB_PASSWORD=postgres
DB_DATABASE=chronos_work

# Servidor
PORT=8000
SPRING_PROFILES_ACTIVE=prod

# JWT (OBRIGATÓRIO mudar em produção!)
JWT_ACCESS_SECRET=your-super-secret-access-token-key-change-in-production-min-32-chars
JWT_REFRESH_SECRET=your-super-secret-refresh-token-key-change-in-production-min-32-chars

# Email (SMTP)
SMTP_HOST=smtp.ethereal.email
SMTP_PORT=587
SMTP_USER=your-smtp-username
SMTP_PASS=your-smtp-password
SMTP_FROM=Chronos.work <noreply@chronos.work>

# Frontend
FRONTEND_URL=http://localhost:3000
ALLOWED_ORIGINS=http://localhost:3000,http://localhost:3001

# Cloudinary (Opcional - para upload de imagens)
CLOUDINARY_CLOUD_NAME=your-cloudinary-cloud-name
CLOUDINARY_API_KEY=your-cloudinary-api-key
CLOUDINARY_API_SECRET=your-cloudinary-api-secret
```

## 🏗️ Arquitetura

### Serviços

- **app**: Aplicação Spring Boot (porta 8000)
- **postgres**: Banco de dados PostgreSQL 15 (porta 5432)

### Volumes

- `postgres_data`: Dados persistidos do PostgreSQL

### Network

- `chronos-network`: Rede bridge isolada (172.25.0.0/16)

### Multi-stage Build

O Dockerfile usa build em múltiplos estágios:

1. **Stage 1 (build)**: Compila o projeto com Maven
2. **Stage 2 (runtime)**: Imagem otimizada apenas com JRE e JAR final

Benefícios:
- Imagem final menor (~200MB vs ~700MB)
- Mais segura (sem ferramentas de build)
- Mais rápida para deploy

## 📝 Logs

Os logs são configurados com rotação automática:

- **Tamanho máximo**: 10MB por arquivo
- **Arquivos mantidos**: 3
- **Driver**: json-file

```bash
# Ver localização dos logs
docker inspect chronos-work-app | grep LogPath
```

## 🚀 Deploy em Produção

### Recomendações

1. Use secrets do Docker:
   ```bash
   echo "secret-value" | docker secret create jwt_access_secret -
   ```

2. Configure um reverse proxy (Nginx, Traefik)
3. Use um volume externo para o PostgreSQL
4. Configure backup automático do banco
5. Monitore com Prometheus/Grafana
6. Use health checks para restart automático

### Exemplo com Docker Swarm

```bash
# Inicializar Swarm
docker swarm init

# Deploy
docker stack deploy -c docker-compose.yml chronos

# Escalar
docker service scale chronos_app=3
```

## 🧪 Testes

### Rodando os Testes

O projeto possui 35 testes unitários que cobrem os controllers principais.

#### Opção 1: Rodar testes com Docker (Recomendado)

```bash
make test
```

Este comando cria um container temporário com Maven e roda os testes.

#### Opção 2: Rodar testes localmente

```bash
make test-local
# OU
mvn test
```

#### Opção 3: Rodar testes em modo watch (desenvolvimento)

```bash
make test-watch
```

### Cobertura de Testes

Os testes cobrem:
- ✅ HealthController (1 teste)
- ✅ AuthController (11 testes)
- ✅ ManagerController (9 testes)
- ✅ AuditController (5 testes)
- ✅ TimeLogController (9 testes)

**Total: 35 testes** passando com sucesso! ✅

## 📚 Recursos Adicionais

- [Documentação Docker](https://docs.docker.com/)
- [Docker Compose Reference](https://docs.docker.com/compose/compose-file/)
- [Spring Boot Docker Guide](https://spring.io/guides/topicals/spring-boot-docker/)
- [PostgreSQL Docker Hub](https://hub.docker.com/_/postgres)
- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)

## ❓ Suporte

Se encontrar problemas:

1. Verifique os logs: `make logs`
2. Verifique o status: `make status`
3. Tente um rebuild: `make rebuild`
4. Rode os testes: `make test`
5. Consulte a seção de Troubleshooting acima

---

**Desenvolvido com ❤️ pela equipe Chronos Work**
