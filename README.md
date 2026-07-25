
API REST para gerenciamento de pessoas, desenvolvida com Spring Boot e arquitetura MVC.

## Tecnologias

- Java 21
- Spring Boot 3.2.5
- Spring MVC
- Spring Data JPA + Hibernate
- PostgreSQL 12 (perfil docker)
- H2 Database em memória (perfil dev)
- Flyway — versionamento de schema
- Maven
- SpringDoc OpenAPI 2.3.0 — Swagger UI
- JUnit 5 + Mockito + MockMvc — testes
- Spring Security 6 — autenticacao e autorizacao
- JJWT 0.12.5 — geracao e validacao de JWT

## Estrutura do projeto
```
src/

└── main/
├── java/br/com/pessoaapi/
│   ├── controller/      # REST controllers
│   ├── dto/             # Request, Response e PageResponse
│   ├── exception/       # Exceções customizadas + GlobalExceptionHandler
│   ├── model/           # Entidade Pessoa (@Entity + validações + auditoria)
│   ├── repository/      # PessoaRepository (com suporte a Pageable)
│   └── service/         # Regras de negócio e conversão DTO
└── resources/
├── application.properties          # Configurações comuns
├── application-dev.properties      # Perfil dev (H2)
├── application-docker.properties   # Perfil docker (PostgreSQL)
├── data.sql                        # Seed para perfil dev (H2)
└── db/migration/
├── V1__create_table_pessoas.sql
└── V2__seed_pessoas.sql
docker-compose.yml
pessoa-api-mvc.postman_collection.json
```

## Perfis de execução

### Perfil dev — H2 em memória (sem Docker)

```bash
mvn spring-boot:run
```

### Perfil docker — PostgreSQL local

Requer PostgreSQL instalado e banco criado:

```sql
CREATE DATABASE pessoadb;
CREATE USER pessoa_user WITH PASSWORD 'pessoa_pass';
GRANT ALL PRIVILEGES ON DATABASE pessoadb TO pessoa_user;
```

Executar com o perfil docker pelo IntelliJ:
Edit Configurations → Environment variables → `SPRING_PROFILES_ACTIVE=docker`

## Autenticacao

A API usa JWT com access token (15 min) e refresh token (7 dias). Endpoints protegidos exigem o header:

\`Authorization: Bearer <accessToken>\`

### Usuarios de teste (seed)

| Email | Senha | Role |
|-------|-------|------|
| admin@email.com | admin123 | ROLE_ADMIN |
| user@email.com | user123 | ROLE_USER |

### Regras de acesso

| Endpoint | ROLE_USER | ROLE_ADMIN |
|----------|-----------|------------|
| GET /api/v1/pessoas/** | Permitido | Permitido |
| POST /api/v1/pessoas | Negado (403) | Permitido |
| PUT /api/v1/pessoas/{id} | Negado (403) | Permitido |
| DELETE /api/v1/pessoas/{id} | Negado (403) | Permitido |
| /auth/login, /auth/refresh | Publico | Publico |

### Endpoints de autenticacao

| Metodo | Endpoint | Descricao |
|--------|----------|-----------|
| POST | /auth/login | Autentica e retorna access + refresh token |
| POST | /auth/refresh | Renova o access token usando o refresh token |

Exemplo de login:
\`\`\`json
POST /auth/login
{
  "email": "admin@email.com",
  "senha": "admin123"
}
\`\`\`

## Acessos locais

| Recurso | URL | Perfil |
|---------|-----|--------|
| API | http://localhost:8080/api/v1/pessoas | todos |
| H2 Console | http://localhost:8080/h2-console | dev |
| Swagger UI | http://localhost:8080/swagger-ui.html | todos |
| OpenAPI JSON | http://localhost:8080/v3/api-docs | todos |

H2 Console — JDBC URL: `jdbc:h2:mem:pessoadb`

## Endpoints

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | /api/v1/pessoas | Criar pessoa |
| GET | /api/v1/pessoas/{id} | Buscar por ID |
| GET | /api/v1/pessoas | Listar com paginação e filtros |
| PUT | /api/v1/pessoas/{id} | Atualizar pessoa |
| DELETE | /api/v1/pessoas/{id} | Deletar pessoa |

### Parâmetros de paginação

| Parâmetro | Default | Descrição |
|-----------|---------|-----------|
| pagina | 0 | Índice da página (começa em 0) |
| tamanho | 10 | Registros por página |
| ordenarPor | nome | Campo para ordenação |
| direcao | asc | Direção: asc ou desc |
| nome | — | Filtro parcial por nome |
| cidade | — | Filtro por cidade |

### Exemplos:
- GET /api/v1/pessoas?pagina=1&tamanho=5
- GET /api/v1/pessoas?ordenarPor=criadoEm&direcao=desc
- GET /api/v1/pessoas?nome=ana&tamanho=5
- GET /api/v1/pessoas?cidade=Blumenau

## Testando a API

Importe a coleção do Postman disponível na raiz do projeto:
`pessoa-api-mvc.postman_collection.json`

## Roadmap

- [x] CRUD completo de pessoas
- [x] Validacao de campos e tratamento de erros (RFC 7807)
- [x] Paginacao e ordenacao na listagem
- [x] Migrar H2 para PostgreSQL com Flyway
- [x] Swagger / OpenAPI
- [x] Testes unitarios e de integracao
- [x] Autenticacao JWT com roles e refresh token
