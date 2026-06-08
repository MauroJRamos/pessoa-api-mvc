
API REST para gerenciamento de pessoas, desenvolvida com Spring Boot e arquitetura MVC.

## Tecnologias

- Java 21
- Spring Boot
- Spring MVC
- H2 Database (em memória)
- Maven

## 📁 Estrutura do projeto
```
src/
└── main/
    ├── java/br/com/pessoaapi/
    │   ├── controller/      # REST controllers
    │   ├── dto/             # Request e Response (classes internas)
    │   ├── exception/       # Exceções customizadas + GlobalExceptionHandler
    │   ├── model/           # Entidade Pessoa (@Entity + validações + auditoria)
    │   ├── repository/      # PessoaRepository
    │   └── service/         # Regras de negócio e conversão DTO
    └── resources/
        └── application.properties
pessoa-api-mvc.postman_collection.json  # Importe direto no Postman
```

## Como executar


mvn spring-boot:run


## Acessos locais

| Recurso | URL |
|--------|-----|
| API | http://localhost:8080/api/v1/pessoas |
| H2 Console | http://localhost:8080/h2-console |

> H2 Console — JDBC URL: \`jdbc:h2:mem:pessoadb\`

## Testando a API

Coleção do Postman disponível na raiz do projeto:
\`pessoa-api-mvc.postman_collection.json\` — importe direto no Postman.

## Roadmap

- [ ] Paginação e ordenação na listagem (\`Pageable\`)
- [ ] Migrar H2 → PostgreSQL com Docker + Flyway
- [ ] Swagger / OpenAPI
- [ ] Autenticação JWT
- [ ] Testes unitários e de integração
  ''')
  "