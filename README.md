# JWT Auth Provider

API REST de autenticacao para portfolio, com cadastro, login, perfil autenticado e recuperacao de senha por e-mail.

## Stack

- Java 21
- Spring Boot 4
- Spring Web MVC
- Spring Security
- BCrypt
- JJWT
- PostgreSQL
- Spring Data JPA
- Hibernate
- Flyway
- JavaMailSender
- Springdoc OpenAPI / Swagger
- Docker CLI e Docker Compose via terminal
- H2 apenas para testes automatizados

Flyway foi usado como ferramenta de migrations. Liquibase seria uma alternativa valida, mas manter as duas no mesmo projeto pequeno deixaria a manutencao desnecessariamente confusa.

## Como rodar

O projeto foi preparado para uso pelo terminal com Docker CLI (`docker` e `docker compose`). Nao ha dependencia de fluxo visual pelo Docker Desktop.

Suba banco e SMTP local:

```powershell
docker compose up -d postgres mailpit
```

Rode a API pelo Maven Wrapper:

```powershell
$env:JAVA_HOME = "C:\program files\java\jdk-25"
.\mvnw.cmd spring-boot:run
```

Ou rode tudo via Docker:

```powershell
docker compose up --build
```

Servicos locais:

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Mailpit: `http://localhost:8025`

## Endpoints

### Cadastro

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Julio","email":"julio@example.com","password":"StrongPass123"}'
```

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"julio@example.com","password":"StrongPass123"}'
```

### Perfil autenticado

```bash
curl http://localhost:8080/api/me \
  -H "Authorization: Bearer <accessToken>"
```

### Solicitar recuperacao de senha

```bash
curl -X POST http://localhost:8080/api/auth/forgot-password \
  -H "Content-Type: application/json" \
  -d '{"email":"julio@example.com"}'
```

### Redefinir senha

```bash
curl -X POST http://localhost:8080/api/auth/reset-password \
  -H "Content-Type: application/json" \
  -d '{"token":"<token-do-email>","newPassword":"NewStrongPass123"}'
```

## SMTP externo

Copie `.env.example` para `.env` e preencha as variaveis conforme o provedor.

Para Mailtrap, use as credenciais SMTP do inbox sandbox e habilite `SMTP_AUTH=true`. Para SendGrid, use o host SMTP do SendGrid, usuario `apikey` e a API key como senha.

## Testes

```powershell
$env:JAVA_HOME = "C:\program files\java\jdk-25"
.\mvnw.cmd test
```

Os testes usam H2 em modo PostgreSQL e executam as migrations do Flyway.
