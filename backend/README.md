# API Vôlei de Areia em Dupla

## Rodar
    docker compose up -d
    export JWT_SECRET="troque-por-um-segredo-aleatorio-com-32+caracteres"
    mvn spring-boot:run        # Swagger: http://localhost:8080/swagger-ui.html
    mvn test

## 1. Modelagem (MER)
```mermaid
erDiagram
  USERS ||--o{ CIRCLE_MEMBERS : participa
  CIRCLES ||--o{ CIRCLE_MEMBERS : tem
  CIRCLES ||--o{ SEASONS : define
  CIRCLES ||--o{ TEAMS : possui
  CIRCLE_MEMBERS ||--o{ TEAMS : forma
  SEASONS ||--o{ MATCHES : contem
  TEAMS ||--o{ MATCHES : duplaA
  TEAMS ||--o{ MATCHES : duplaB
  USERS { bigint id PK
    string nome
    string email UK
    string senha_hash
    date data_nascimento
    int altura_cm }
  CIRCLES { bigint id PK
    string nome
    string codigo_convite UK
    bool permite_registro_por_membros }
  CIRCLE_MEMBERS { bigint id PK
    bigint circle_id FK
    bigint user_id FK
    string papel
    bool ativo }
  SEASONS { bigint id PK
    bigint circle_id FK
    string nome
    date data_inicio
    date data_fim
    string status
    text relatorio_final }
  TEAMS { bigint id PK
    bigint circle_id FK
    bigint player1_id FK
    bigint player2_id FK }
  MATCHES { bigint id PK
    bigint circle_id
    bigint season_id FK
    date game_date
    bigint team_a_id FK
    bigint team_b_id FK
    int tipo_placar
    int score_a
    int score_b
    bigint winner_team_id
    string observacoes
    bigint version }
```
Constraints principais (ver V1__schema.sql):
- Dupla única: `player1_id < player2_id` + `UNIQUE(circle_id, player1_id, player2_id)`.
- Isolamento: FKs compostas com `circle_id` impedem misturar dados de círculos diferentes.
- Um período ativo por círculo: índice único parcial.
- Sem empate; vencedora coerente com o placar.
- O "dia de jogo" é o campo `game_date`; não há limite de duplas por dia.

## 2. Estrutura (pacote por domínio)
    br/com/voleiareia
    ├── VoleiApplication.java
    ├── shared/    erros e Problem Details
    ├── security/  JWT e Spring Security
    ├── user/      cadastro, login, perfil
    ├── circle/    círculos, membros, AccessGuard
    ├── season/    períodos, encerramento, job
    ├── team/      duplas
    ├── match/     partidas (DTOs, service, controller)
    └── ranking/   consultas, estatísticas, destaques

## 3. Endpoints
"Membro" inclui o admin. "Pronto" indica o que está implementado nesta etapa.

| Método | Rota | Acesso | Descrição | Pronto |
|---|---|---|---|---|
| POST | /auth/register | público | cadastro | sim |
| POST | /auth/login | público | token JWT | sim |
| GET | /users/me | autenticado | perfil com idade | sim |
| POST | /circles | autenticado | cria círculo (vira ADMIN) | sim |
| POST | /circles/join | autenticado | entra por convite | sim |
| GET | /circles | autenticado | meus círculos | não |
| GET | /circles/{c}/members | MEMBRO | lista membros | sim |
| DELETE | /circles/{c}/members/{u} | ADMIN | inativa membro | não |
| POST | /circles/{c}/invite-code | ADMIN | gera novo convite | não |
| POST | /circles/{c}/seasons | ADMIN | cria período | sim |
| GET | /circles/{c}/seasons | MEMBRO | lista períodos | não |
| POST | /circles/{c}/seasons/{s}/activate | ADMIN | ativa | sim |
| POST | /circles/{c}/seasons/{s}/close | ADMIN | encerra e congela | sim |
| GET | /circles/{c}/seasons/{s}/matches | MEMBRO | lista partidas | não |
| POST | .../seasons/{s}/matches | ADMIN, ou MEMBRO participante* | registra | sim |
| PUT | .../seasons/{s}/matches/{m} | ADMIN, ou MEMBRO participante* | edita | sim |
| DELETE | .../seasons/{s}/matches/{m} | ADMIN, ou MEMBRO participante* | remove | sim |
| GET | .../seasons/{s}/ranking | MEMBRO | duplas, jogadores, acirrados, destaques | sim |
| GET | .../seasons/{s}/head-to-head?duplaA=&duplaB= | MEMBRO | confronto direto no período | sim |
| GET | .../seasons/{s}/report | MEMBRO | relatório final imutável | sim |

\* se o círculo tiver `permiteRegistroPorMembros=true`.

## Decisões a confirmar
- Ordem do ranking: vitórias, aproveitamento, saldo, pontos pró.
- Jogo acirrado: diferença <= 2. `menorDiferenca` e `diferencaMedia` consideram todos os jogos.
- Sequência: atual e maiores (vitórias e derrotas), na ordem data do jogo + ordem de registro.
- Placar: cada partida escolhe 10, 15 ou 21 (`tipoPlacar`), com vantagem de 2 pontos.

## Antes de produção
- Testes de integração (Testcontainers) para o SQL do ranking e as constraints.
- Limite de tentativas em login e convite; renovação/revogação de token.

## Exemplo de registro de partida
```json
{
  "dataJogo": "2026-12-20",
  "tipoPlacar": 15,
  "duplaA": { "jogador1Id": 1, "jogador2Id": 2 },
  "duplaB": { "jogador1Id": 3, "jogador2Id": 4 },
  "placarA": 15,
  "placarB": 13
}
```
