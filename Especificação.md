# Projeto: Aves de Rapina (Hub da Guilda)

## Visão Geral do Projeto

Este projeto consiste no desenvolvimento de uma plataforma web que atua como um quadro de missões de uma guilda de heróis. O sistema conecta pessoas comuns que precisam de ajuda (Solicitantes) com aqueles dispostos a resolver os problemas (Aventureiros). O projeto foi idealizado para ser construído em duas etapas integradas:

* **Fase 1 (Plataforma Web):** Criação do portal "Aves de Rapina", contemplando o cadastro de usuários, gestão de perfis, gestão de grupos, painel de missões, central de notificações, ranking de grupos e um banco de dados persistente, com estética medieval em tema escuro padrão.
* **Fase 2 (Integração RPG em Texto):** Desenvolvimento de um jogo de RPG por texto que consumirá a API construída na Fase 1, demonstrando interoperabilidade e uso avançado de rotas.

O detalhamento completo de User Stories, Requisitos Não Funcionais, Regras de Negócio e Requisitos de Interface encontra-se em [Requisitos.md](Requisitos.md).

## Funcionalidades Principais

* Cadastro, autenticação (JWT), alteração/recuperação de senha, encerramento de sessão (logout) e exclusão de conta.
* Visualização pública e edição de perfis de Solicitantes, Aventureiros e Grupos de Aventureiros (incluindo upload/exibição de foto de perfil para usuários e foto de grupo gerenciada pelo Chefe).
* Identificação explícita de `#ID` nas entidades e pesquisa interativa por nome, classe e/ou ID ao convidar aventureiros ou ofertar missões diretamente a grupos.
* Criação e gerenciamento de Missões (com múltiplas recompensas simultâneas, autor destacado com atalho para perfil, ofertas diretas para grupos e controle de conclusão) e Grupos de Aventureiros (com convites, expiração em 7 dias, transferência de chefia e grupo solo padrão).
* Fluxo colaborativo de missões: aceite formal exclusivo pelo Chefe do Grupo, sugestão de missões por membros comuns com exibição dos comentários da equipe para o Chefe nos detalhes da missão, e resposta a ofertas diretas.
* Ranking geral de grupos (ordenado por missões realizadas com sucesso e taxa de sucesso).
* Sistema de busca avançada com filtros paginados (para missões, grupos e aventureiros).
* Central de notificações para convites, sugestões, ofertas diretas e atualizações de status de missões, com marcação automática como lida ao abrir o link da notificação.
* API RESTful documentada (Swagger/OpenAPI) para integração externa (Jogo de RPG em Texto) e carga inicial de dados de teste no perfil de desenvolvimento (`dev`).

## Perfis de Usuário

| Perfil | Descrição e Permissões |
| :--- | :--- |
| **Visitante** | Pode navegar pelo quadro de missões, pesquisar, aplicar filtros, visualizar o ranking geral de grupos e acessar os perfis públicos de grupos de aventureiros, aventureiros e solicitantes cadastrados, bem como os detalhes das missões. Pode criar uma conta para se tornar um Solicitante ou Aventureiro. |
| **Solicitante** | Responsável por criar, publicar, editar e cancelar suas próprias missões (com 0..n recompensas). Pode ofertar trabalhos diretamente para grupos específicos (pesquisando por nome ou ID), administrar o status das missões em andamento (definindo conclusão e o único grupo vencedor), receber notificações e gerenciar seu perfil público, senha e exclusão de conta. |
| **Aventureiro** | Pode buscar missões, aceitar missões para seu grupo solo ou grupos onde seja Chefe, desistir de missões abertas como Chefe e sugerir missões ao Chefe (com comentário opcional visível ao Chefe na missão) nos grupos onde é membro comum. Tem permissão para criar e gerenciar grupos de aventureiros (incluindo foto do grupo, convidar por nome/classe/ID, remover, transferir liderança, dissolver), responder convites de grupo e ofertas diretas, receber notificações e gerenciar seu perfil público, senha e exclusão de conta. |

## Entidades e Modelagem de Dados

| Entidade | Propriedades e Relacionamentos (Multiplicidade) |
| :--- | :--- |
| **Missão** | ID (1), Nome (1), Objetivo (1), Local (1), Recompensa (0..n), Solicitante (1), Grupos que aceitaram (0..n), Ofertas diretas (0..n), Sugestões (0..n), Foi realizada (Boolean), Realizada com sucesso (Boolean), Grupo que concluiu (0..1), Data de criação (1). |
| **Recompensa** | ID (1), Descrição/Valor (1), Missão (1). |
| **Grupo de Aventureiros** | ID (1), Nome (1), Descrição (0..1), Foto do grupo (0..1), É grupo solo (Boolean), Ativo (Boolean), Chefe do grupo (1), Aventureiros membros (1..n), Convites pendentes (0..n), Missões aceitas (0..n), Missões realizadas com sucesso (0..n). |
| **Solicitante** | ID (1), Nome (1), E-mail (1, único globalmente), Cidade (1), Senha (1, hash), Quantidade de missões postadas (0..n), Foto de perfil (0..1), Ativo (Boolean). |
| **Aventureiro** | ID (1), Nome (1), E-mail (1, único globalmente), Senha (1, hash), Classe (1), Grupos que faz parte (1..n), Quantidade de missões aceitas (0..n), Quantidade de missões realizadas com sucesso (0..n), Descrição (0..1), Foto de perfil (0..1), Ativo (Boolean). |
| **Convite de Grupo** | ID (1), Grupo (1), Aventureiro convidado (1), Status (Pendente, Aceito, Recusado, Expirado, Cancelado) (1), Data de envio (1), Data de expiração (+7 dias corridos) (1). |
| **Sugestão de Missão** | ID (1), Missão (1), Grupo (1), Aventureiro autor (1), Observação (0..1), Status (Pendente, Visualizada, Dispensada) (1), Data de criação (1). |
| **Oferta de Missão** | ID (1), Missão (1), Grupo destinatário (1), Solicitante autor (1), Status (Pendente, Aceita, Recusada, Cancelada) (1), Data de envio (1). |
| **Notificação** | ID (1), Usuário destinatário (1), Tipo/Evento (1), Mensagem (1), Link de referência (0..1), Lida (Boolean), Data de criação (1). |
| **Token de Recuperação de Senha** | ID (1), Usuário (1), Token (1), Data de expiração (+30 minutos) (1), Utilizado (Boolean). |

## Regras de Negócio

### Missões, Recompensas e Concorrência
* Uma única missão pode oferecer múltiplas recompensas simultâneas (`0..n`).
* Uma mesma missão ativa (`foiRealizada = false`) pode ser aceita por vários grupos diferentes ao mesmo tempo, gerando concorrência.
* Somente um grupo pode ser relacionado ao "Grupo que concluiu" de uma missão, devendo obrigatoriamente estar entre os grupos que a aceitaram.
* Ao encerrar uma missão como realizada com sucesso, os contadores de missões realizadas com sucesso do grupo vencedor e de seus aventureiros membros são incrementados automaticamente; se realizada sem sucesso, o campo "Grupo que concluiu" permanece vazio.
* Missões finalizadas (`foiRealizada = true`) não podem ser editadas, excluídas, aceitas ou abandonadas.
* Solicitantes podem ofertar missões ativas diretamente para grupos específicos (sem duplicar ofertas pendentes ou para grupos já participantes), cabendo ao Chefe aceitar ou recusar a oferta.

### Grupos de Aventureiros e Hierarquia
* O aventureiro que cria um novo grupo de aventureiros é automaticamente designado como o "Chefe do Grupo".
* Não é permitido criar um grupo sem convidar pelo menos um outro aventureiro cadastrado, visto que todo aventureiro recém-cadastrado já possui um "grupo solo" padrão, onde ele é o único integrante e chefe.
* Grupos solo não podem receber convites de novos membros, nem ser abandonados ou dissolvidos manualmente (sendo encerrados apenas na exclusão da conta).
* A ação de aceitar formalmente uma missão, desistir de uma missão aberta, responder ofertas diretas, editar dados e foto do grupo, convidar ou remover membros, transferir liderança e dissolver o grupo é exclusiva do Chefe do Grupo.
* Membros comuns de um grupo só podem utilizar a função "Sugerir Missão" para notificar o seu Chefe, podendo anexar comentário visível ao Chefe nos detalhes da missão.
* Convites de grupo expiram automaticamente após 7 dias corridos do envio, sendo tratados como recusa; caso todos os convites de um grupo sejam recusados ou expirem (ou membros saiam) deixando apenas o Chefe sem convites pendentes, o grupo é automaticamente dissolvido e o Chefe notificado.
* Aventureiros e grupos não possuem limite de exclusividade: um aventureiro pode participar de múltiplos grupos e aceitar diversas missões ao mesmo tempo.

### Contas, Autenticação, Perfis e Ranking
* O e-mail é único em todo o sistema, não podendo ser repetido entre Solicitantes e Aventureiros (tanto no cadastro quanto na edição de perfil).
* Todas as senhas devem seguir a política de segurança (`RNF001`: 8 a 100 caracteres, ao menos uma letra maiúscula, uma minúscula, um número, um caractere especial e sem espaços) e ser armazenadas com hash seguro.
* Erros de login exibem mensagem genérica ("E-mail ou senha incorretos."), e a alteração ou recuperação de senha (token de 30 minutos de uso único) ocorre em fluxos isolados da edição de perfil.
* Perfis de Solicitantes, Aventureiros e Grupos são públicos; recursos inexistentes ou contas/grupos excluídos retornam tela de Erro 404.
* Caso o Aventureiro não preencha sua Descrição Pessoal, o perfil exibe `"Este herói é de poucas palavras"`.
* O Ranking Geral de Grupos classifica os grupos por maior número de missões realizadas com sucesso, usando a taxa de sucesso e ordem alfabética como desempates.

## Arquitetura e Stack Tecnológica

Para garantir a escalabilidade e a reutilização de código entre o portal web e o futuro jogo de texto, o projeto seguirá uma arquitetura desacoplada (Client-Server), onde o front-end e o back-end operam de forma independente, comunicando-se através de uma API.

### 1. Back-end
O back-end é responsável por toda a inteligência de dados e aplicação das regras de negócio, como a gestão de hierarquia nos grupos, expiração agendada de convites, controle de concorrência, armazenamento de imagens e processamento de recompensas e métricas das missões.

* **Linguagem:** Java 17.
* **Framework:** Spring Boot (Spring Web, Spring Data JPA, Spring Security).
* **Banco de Dados:** Banco relacional (PostgreSQL) com versionamento de schema via Flyway (`V1`–`V5`) para garantir persistência, unicidade de e-mail e integridade referencial.
* **Segurança:** Implementação de autenticação stateless via JWT (JSON Web Token) e hash de senhas (BCrypt), permitindo que usuários visitantes se autentiquem com segurança para acessar funções de Solicitante ou Aventureiro, com controle de autorização por perfil e cargo no grupo.
* **Rotinas Agendadas e Dados de Teste:** Tarefa programada (`@Scheduled`) para expiração automática de convites após 7 dias corridos e dissolução de grupos sem membros além do Chefe; carga inicial automática de dados de teste no perfil `dev` quando o banco está vazio.
* **Documentação:** Uso de Swagger/OpenAPI para documentar todos os endpoints, facilitando a integração com o jogo de texto na Fase 2.

### 2. Front-end
A interface é uma Single Page Application (SPA) focada em uma experiência de usuário fluida, reativa e responsiva, com estética medieval e tema escuro por padrão.

* **Biblioteca:** React.
* **Linguagem:** TypeScript.
* **Componentização:** Cabeçalho fixo em três regiões (título à esquerda, menus ao centro, ações do usuário à direita), botão de retorno entre telas, quadro de missões, filtros de busca, ranking geral, perfis de solicitantes, perfis de aventureiros, perfis de grupos (com upload de foto pelo Chefe), seletores pesquisáveis por nome/ID, central de notificações e formulários de cadastro/gestão divididos em componentes reutilizáveis.
* **Comunicação:** Uso da biblioteca Axios para realizar chamadas assíncronas aos endpoints da API do servidor, enviando o token JWT no cabeçalho `Authorization: Bearer <token>`.

### 3. Integração e Fluxo de Dados
A comunicação entre as partes segue o padrão REST, utilizando JSON como formato universal de troca de informações.

* **Independência:** O portal web não acessa o banco de dados diretamente; ele solicita dados à API (ex: `GET /missoes`), que processa a requisição (com suporte a busca textual, filtros e paginação) e retorna os objetos necessários.
* **Mapa de Endpoints RESTful:**
  * **Autenticação e Conta:** `POST /auth/cadastro/solicitante`, `POST /auth/cadastro/aventureiro`, `POST /auth/login`, `POST /auth/logout`, `POST /auth/recuperar-senha`, `POST /auth/redefinir-senha`, `PUT /usuarios/me/senha`, `DELETE /usuarios/me`, `PUT /usuarios/me/foto`, `GET /usuarios/{id}/foto`.
  * **Perfis e Busca de Usuários:** `GET /solicitantes/{id}`, `PUT /solicitantes/me`, `GET /solicitantes/me/missoes`, `GET /aventureiros`, `GET /aventureiros/{id}`, `PUT /aventureiros/me`, `GET /aventureiros/me/painel`.
  * **Grupos e Convites:** `GET /grupos`, `GET /grupos/{id}`, `POST /grupos`, `PUT /grupos/{id}`, `DELETE /grupos/{id}`, `PUT /grupos/{id}/foto`, `GET /grupos/{id}/foto`, `POST /grupos/{id}/convites`, `GET /convites/me`, `POST /convites/{id}/aceitar`, `POST /convites/{id}/recusar`, `POST /grupos/{id}/sair`, `DELETE /grupos/{id}/membros/{aventureiroId}`, `PUT /grupos/{id}/chefe`.
  * **Missões, Sugestões e Ofertas:** `GET /missoes`, `GET /missoes/{id}`, `POST /missoes`, `PUT /missoes/{id}`, `DELETE /missoes/{id}`, `POST /missoes/{id}/aceitar`, `POST /missoes/{id}/desistir`, `POST /missoes/{id}/sugestoes`, `POST /missoes/{id}/ofertas`, `POST /ofertas/{id}/aceitar`, `POST /ofertas/{id}/recusar`, `PATCH /missoes/{id}/concluir`.
  * **Ranking e Notificações:** `GET /ranking/grupos`, `GET /notificacoes`, `PATCH /notificacoes/{id}/lida`, `PATCH /notificacoes/ler-todas`.
* **Prontidão para Expansão:** Com esta estrutura, o Jogo de RPG por Texto (Fase 2) funcionará como um novo cliente. Ele enviará comandos autenticados para a mesma API (ex: `POST /missoes/{id}/aceitar`), garantindo que uma missão aceita no jogo seja instantaneamente atualizada no site e nas métricas da guilda.
