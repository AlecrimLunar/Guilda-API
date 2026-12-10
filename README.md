# `Guilda-API` — Aves de Rapina (Servidor REST)

API RESTful em **Java 17** com **Spring Boot** e **PostgreSQL** para a guilda **Aves de Rapina**, responsável por centralizar as regras de negócio, autenticação JWT e persistência para:

* **Fase 1:** Portal Web (`Aves-de-Rapina` em React + TypeScript).
* **Fase 2:** Jogo de RPG em Texto (cliente externo consumindo os mesmos endpoints REST/JSON).

---

## Stack Tecnológica

* **Linguagem:** Java 17 (LTS)
* **Framework:** Spring Boot 3.4.1 (Web, Data JPA, Security, Validation, Actuator)
* **Banco de Dados & Migrações:** PostgreSQL 16 + Flyway (`V1` a `V5`, `ddl-auto: validate`)
* **Autenticação:** JWT stateless (`jjwt`) + BCrypt
* **Documentação da API:** Swagger / OpenAPI 3 (`springdoc-openapi`)
* **Testes:** JUnit 5, MockMvc, Spring Security Test e H2 em modo PostgreSQL (`test` profile)

---

## Pré-requisitos do Ambiente

* **JDK 17** (configurado em `JAVA_HOME` e no `PATH`)
* **Apache Maven** (`mvn` no `PATH`)
* **Docker / Docker Compose** (para subir o PostgreSQL via container) ou PostgreSQL 16+ instalado localmente

---

## Como Executar

1. **Subir o banco PostgreSQL:**
   ```bash
   docker compose up -d
   ```

2. **Executar os testes automatizados:**
   ```bash
   mvn test
   ```

3. **Iniciar a API (perfil `dev`):**
   ```bash
   mvn spring-boot:run
   ```
   > No perfil `dev`, quando o banco estiver vazio, o `DevDataSeeder` carrega automaticamente usuários, grupos, missões, convites, sugestões, ofertas diretas e notificações de exemplo (senha padrão das contas de teste: `Senha@123`).

4. **Acessar a documentação interativa (Swagger UI):**
   * `http://localhost:8080/swagger-ui.html`
   * Especificação OpenAPI JSON: `http://localhost:8080/v3/api-docs`

---

## Módulos Implementados

* **Autenticação e Conta (`/auth`, `/usuarios/me`):** cadastro de Solicitante e Aventureiro (com criação automática de grupo solo), login JWT, logout com invalidação de token, alteração/recuperação de senha e exclusão de conta.
* **Perfis Públicos, Busca e Edição (`/aventureiros`, `/solicitantes`, `/usuarios/me/foto`):** visualização pública de perfis, busca de aventureiros por nome, classe ou ID (`GET /aventureiros?termo=...`), edição de dados permitidos com unicidade global de e-mail e upload/leitura de foto de perfil (PNG/JPEG/WebP até 2 MB).
* **Grupos e Convites (`/grupos`, `/convites`):** criação de grupos multiusuário, hierarquia Chefe vs. membro comum, upload/leitura de foto do grupo pelo Chefe (`PUT/GET /grupos/{id}/foto`), busca por nome/ID/classe, convites com expiração automática em 7 dias (`@Scheduled`) e dissolução automática.
* **Missões, Sugestões e Ofertas (`/missoes`, `/ofertas`):** publicação com múltiplas recompensas (`0..n`), aceite concorrente por múltiplos grupos (exclusivo do Chefe), sugestão de missão com comentário (visível para o Chefe nos detalhes da missão em `GET /missoes/{id}`), ofertas diretas do Solicitante e conclusão única com atualização automática de métricas.
* **Busca Avançada, Ranking e Notificações (`/missoes`, `/grupos`, `/ranking/grupos`, `/notificacoes`):** listagens paginadas com filtros combinados, ranking geral por missões concluídas e taxa de sucesso, e central de notificações com marcação individual e em lote.
