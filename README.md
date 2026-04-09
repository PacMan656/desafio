# Desafio Coupon API

API REST para gerenciamento de cupons, construída com Spring Boot, JPA e banco H2 em memória.

## Sumário

1. [Visão geral](#visao-geral)
2. [Tecnologias](#tecnologias)
3. [Pré-requisitos](#pre-requisitos)
4. [Execução local](#execucao-local)
5. [Execução com Docker](#execucao-com-docker)
6. [Configuração](#configuracao)
7. [Endpoints](#endpoints)
8. [Decisões técnicas](#decisoes-tecnicas)
9. [Pontos de atenção](#pontos-de-atencao)

## Visão geral

O projeto expõe operações para:

- Criar um cupom
- Buscar cupom por ID
- Excluir cupom por ID

A aplicação sobe na porta `8080-8081` por padrão e utiliza H2 em memória para persistência durante a execução.

Caso a 8080 esteja ocupada ele utilizara a 8081.

## Tecnologias

- Java 21
- Spring Boot 4.0.5
- Spring Web
- Spring Data JPA
- Bean Validation
- H2 Database
- Springdoc OpenAPI (Swagger UI)
- Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Pré-requisitos

- JDK 21 instalado
- Docker (opcional, para execução em container)

## Execução local

### Windows (PowerShell)

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux/Mac

```bash
./mvnw spring-boot:run
```

### Build e testes

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package
```

## Execução com Docker

Este projeto já possui o plugin do Spring Boot para geração de imagem OCI via Buildpacks.

### 1. Gerar a imagem

```powershell
.\mvnw.cmd spring-boot:build-image -Dspring-boot.build-image.imageName=desafio-coupon-api:latest
```

### 2. Executar container

```powershell
docker run --rm -p 8081:8081 --name desafio-coupon-api desafio-coupon-api:latest
```

### 3. Validar aplicação

- API: `http://localhost:8081`
- Swagger UI: `http://localhost:8081/swagger-ui/index.html`
- H2 Console: `http://localhost:8081/h2-console`

## Configuração

Configuração principal em `src/main/resources/application.yaml`:

- `server.port: 8081`
- `spring.datasource.url: jdbc:h2:mem:couponsdb;DB_CLOSE_DELAY=-1`
- `spring.h2.console.enabled: true`
- `spring.jpa.hibernate.ddl-auto: update`
- `external.coupon-api.base-url: https://n1m0i5k0zu.apidog.io`

## Endpoints

Base path do controller: `/coupon`

### 1) Criar cupom

- Método: `POST`
- Rota: `/coupon`
- Body:

```json
{
  "code": "abc123",
  "description": "Cupom de teste",
  "discountValue": 10.50,
  "expirationDate": "2026-12-31",
  "published": true
}
```

Exemplo com curl:

```bash
curl -X POST http://localhost:8081/coupon \
  -H "Content-Type: application/json" \
  -d '{
    "code":"abc123",
    "description":"Cupom de teste",
    "discountValue":10.50,
    "expirationDate":"2026-12-31",
    "published":true
  }'
```

Resposta esperada: `201 Created`

### 2) Buscar cupom por ID

- Método: `GET`
- Rota: `/coupon/{id}`

Exemplo:

```bash
curl http://localhost:8081/coupon/00000000-0000-0000-0000-000000000000
```

Resposta esperada: `200 OK`

### 3) Excluir cupom por ID

- Método: `DELETE`
- Rota: `/coupon/{id}`

Exemplo:

```bash
curl -X DELETE http://localhost:8081/coupon/00000000-0000-0000-0000-000000000000
```

Resposta esperada: `204 No Content`

## Decisões técnicas

- Arquitetura em camadas: Controller -> Service -> Repository.
- Regras de negócio centralizadas em domínio/serviço:
  - Código sanitizado para alfanumérico e caixa alta.
  - Valor mínimo de desconto validado.
  - Data de expiração validada contra data atual.
- Persistência com JPA/Hibernate e banco H2 para ambiente de desenvolvimento.
- Uso de `Clock` injetável (`ClockConfig`) para desacoplamento de tempo e maior testabilidade.
- API documentada com Springdoc OpenAPI e metadata customizada em `OpenApiConfig`.
- DTOs com Bean Validation para validação de entrada no boundary HTTP.

## Pontos de atenção

- O projeto possui apenas teste de contexto (`contextLoads`), sem testes de unidade/integração dos casos de negócio.
- A exceção de negócio (`BusinessException`) não tem, no estado atual, um handler global dedicado para padronizar payload de erro HTTP.
- O campo de resposta no DTO está nomeado como `expirateDate` (grafia atual do código).
- Existe intenção de exclusão lógica (`deleted` + filtro `@Where`), mas a implementação atual do método `delete()` deve ser revisada para garantir a marcação correta de exclusão.

## Referências úteis

- Swagger UI: `http://localhost:8081/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`
- H2 Console: `http://localhost:8081/h2-console`
