# Chronos.work - Sistema de Controle de Ponto

Sistema de controle de ponto desenvolvido em Java com Spring Boot.

## Tecnologias

- **Framework**: Spring Boot 3.2.x
- **ORM**: Spring Data JPA (Hibernate)
- **Banco de Dados**: PostgreSQL
- **Autenticação**: Spring Security + JWT
- **Validação**: Jakarta Validation
- **Email**: Spring Mail
- **Upload de Arquivos**: Cloudinary Java SDK
- **Build**: Maven
- **Documentação**: SpringDoc OpenAPI (Swagger)

## Pré-requisitos

- Java 17 ou superior
- Maven 3.6+
- PostgreSQL 12+
- Conta Cloudinary (para upload de imagens)

## Configuração

### 1. Variáveis de Ambiente

Copie o arquivo `.env.example` para `.env`:

```bash
cp .env.example .env
```

Edite o arquivo `.env` com suas configurações:

**Banco de Dados:**
```
DB_HOST=localhost
DB_PORT=5432
DB_USERNAME=postgres
DB_PASSWORD=postgres
DB_DATABASE=chronos_work
```

**Servidor:**
```
PORT=8000
```

**JWT:**
```
JWT_ACCESS_SECRET=your-access-token-secret
JWT_REFRESH_SECRET=your-refresh-token-secret
```

**Email (SMTP):**
```
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USER=your-email@gmail.com
SMTP_PASS=your-password
SMTP_FROM=Chronos.work <noreply@chronos.work>
```

**Frontend:**
```
FRONTEND_URL=http://localhost:3000
```

**Cloudinary:**
```
CLOUDINARY_CLOUD_NAME=your-cloud-name
CLOUDINARY_API_KEY=your-api-key
CLOUDINARY_API_SECRET=your-api-secret
```

### 2. Banco de Dados

**Opção 1: Usando Docker Compose (Recomendado)**

O Docker Compose já configura o PostgreSQL automaticamente. Apenas execute:

```bash
docker-compose up -d
```

**Opção 2: PostgreSQL Local**

Certifique-se de que o PostgreSQL está rodando e crie o banco de dados:

```sql
CREATE DATABASE chronos_work;
```

As migrations serão executadas automaticamente na primeira execução usando Flyway.

## Executando a Aplicação

### Desenvolvimento

```bash
# Instalar dependências e compilar
mvn clean install

# Executar em modo desenvolvimento
mvn spring-boot:run

# Ou executar com perfil de desenvolvimento
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Produção

```bash
# Build
mvn clean package

# Executar
java -jar target/chronos-work-1.0.0.jar --spring.profiles.active=prod
```

### Docker Compose (Recomendado)

```bash
# Copiar arquivo de exemplo de variáveis de ambiente
cp .env.example .env

# Editar .env com suas configurações
nano .env

# Iniciar todos os serviços (PostgreSQL + Aplicação)
docker-compose up -d

# Ver logs
docker-compose logs -f app

# Parar serviços
docker-compose down

# Parar e remover volumes (limpar dados)
docker-compose down -v
```

### Docker (Apenas aplicação)

```bash
# Build da imagem
docker build -t chronos-work-java .

# Executar container
docker run -p 8000:8000 --env-file .env chronos-work-java
```

## Endpoints da API

### Autenticação (`/auth`)
- `POST /auth/login` - Login
- `POST /auth/register-manager` - Registro de gestor
- `POST /auth/register-employee` - Registro de funcionário
- `POST /auth/refresh-token` - Refresh token
- `POST /auth/logout` - Logout
- `GET /auth/profile` - Obter perfil
- `PUT /auth/profile` - Atualizar perfil
- `GET /auth/profile-photo` - Obter foto de perfil
- `POST /auth/upload-photo` - Upload de foto
- `POST /auth/forgot-password` - Esqueci senha
- `POST /auth/reset-password` - Resetar senha

### Time Log (`/timelog`)
- `POST /timelog/checkin` - Check-in
- `POST /timelog/checkout` - Check-out
- `GET /timelog` - Listar registros
- `POST /timelog/manual-checkin` - Lançamento manual de check-in
- `POST /timelog/manual-checkout` - Lançamento manual de check-out
- `POST /timelog/approve` - Aprovar lançamento manual
- `POST /timelog/reject` - Rejeitar lançamento manual
- `GET /timelog/pending` - Listar pendentes de aprovação

### Manager (`/manager`)
- `GET /manager/company` - Obter empresa
- `PUT /manager/company` - Atualizar empresa
- `POST /manager/invitations` - Criar convite
- `GET /manager/invitations` - Listar convites
- `DELETE /manager/invitations/{id}` - Cancelar convite
- `GET /manager/employees` - Listar funcionários
- `GET /manager/employees/pending` - Listar pendentes de aprovação
- `POST /manager/employees/approve` - Aprovar/rejeitar funcionário

### Audit (`/audit`)
- `GET /audit/history` - Histórico de alterações
- `GET /audit/configuration` - Obter configuração de auditoria
- `PUT /audit/configuration` - Atualizar configuração
- `GET /audit/available-fields` - Listar campos disponíveis

### Outros
- `GET /health` - Health check
- `GET /docs` - Documentação Swagger UI
- `GET /openapi.json` - Especificação OpenAPI

## Documentação da API

A documentação interativa da API está disponível em:
- Swagger UI: `http://localhost:8000/docs`
- OpenAPI JSON: `http://localhost:8000/openapi.json`

## Estrutura do Projeto

```
src/
├── main/
│   ├── java/com/chronoswork/
│   │   ├── ChronosWorkApplication.java
│   │   ├── config/          # Configurações
│   │   ├── controllers/      # Controllers REST
│   │   ├── models/           # Entidades JPA
│   │   ├── repositories/     # Repositórios Spring Data
│   │   ├── services/         # Serviços de negócio
│   │   ├── dto/              # DTOs (request/response)
│   │   ├── security/         # Configuração de segurança
│   │   ├── exceptions/       # Tratamento de exceções
│   │   └── enums/            # Enumeradores
│   └── resources/
│       ├── application.properties
│       └── db/migration/     # Migrations Flyway
```

## Testes

```bash
# Executar todos os testes
mvn test

# Executar testes com cobertura
mvn test jacoco:report

# Executar testes de um controller específico
mvn test -Dtest=AuthControllerTest
```

### Cobertura de Testes

O projeto inclui testes unitários para todos os endpoints:

- **AuthControllerTest**: Testa login, registro, refresh token, logout, perfil, upload de foto, recuperação de senha
- **TimeLogControllerTest**: Testa check-in, check-out, lançamentos manuais, aprovação/rejeição
- **ManagerControllerTest**: Testa gestão de empresa, convites, funcionários, aprovações
- **AuditControllerTest**: Testa histórico de auditoria, configurações
- **HealthControllerTest**: Testa endpoint de health check

Todos os testes utilizam Mockito para mockar dependências e JUnit 5 como framework de testes.

## Estrutura de Testes

O projeto inclui testes unitários abrangentes para todos os endpoints. Veja [TESTING.md](TESTING.md) para mais detalhes.

### Executar Testes

```bash
# Todos os testes
mvn test

# Teste específico
mvn test -Dtest=AuthControllerTest

# Com cobertura
mvn test jacoco:report
```

## Variáveis de Ambiente

Todas as variáveis de ambiente necessárias estão documentadas no arquivo `.env.example`. Copie este arquivo para `.env` e configure conforme seu ambiente.

## Licença

ISC
