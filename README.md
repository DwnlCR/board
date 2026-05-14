# Board — Kanban Task Manager

> 🇧🇷 [Português](#português) | 🇺🇸 [English](#english)

---

## Português

### Sobre o projeto

Aplicação de gerenciamento de tarefas no estilo **Kanban**, executada via terminal. Permite criar boards com colunas configuráveis, gerenciar cards e controlar o fluxo de trabalho com bloqueios, movimentações e cancelamentos. O projeto utiliza **JDBC puro** para acesso ao banco de dados, sem ORM, com controle manual de transações e migrations gerenciadas pelo **Liquibase**.

### Estrutura

```
src/
├── main/
│   ├── java/br/com/dwnl/
│   │   ├── dto/
│   │   │   ├── BoardColumnDTO.java        # Dados resumidos de coluna (id, nome, tipo, qtd cards)
│   │   │   ├── BoardColumnInfoDTO.java    # Dados de coluna para regras de movimentação
│   │   │   ├── BoardDetailsDTO.java       # Dados completos do board com colunas
│   │   │   └── CardDetailsDTO.java        # Dados completos do card com status de bloqueio
│   │   ├── exception/
│   │   │   ├── CardBlockedException.java  # Lançada ao tentar mover/cancelar card bloqueado
│   │   │   ├── CardFinishedException.java # Lançada ao tentar mover card já finalizado
│   │   │   └── EntityNotFoundException.java # Lançada quando entidade não é encontrada
│   │   ├── persistence/
│   │   │   ├── config/
│   │   │   │   └── ConnectionConfig.java  # Fábrica de conexões JDBC com autoCommit=false
│   │   │   ├── converter/
│   │   │   │   └── OffSetDateTimeConverter.java # Conversão entre Timestamp e OffsetDateTime UTC
│   │   │   ├── dao/
│   │   │   │   ├── BlockDAO.java          # Operações de bloqueio/desbloqueio de cards
│   │   │   │   ├── BoardColumnDAO.java    # CRUD e queries de colunas do board
│   │   │   │   ├── BoardDAO.java          # CRUD de boards
│   │   │   │   └── CardDAO.java           # CRUD e queries de cards com joins
│   │   │   ├── entity/
│   │   │   │   ├── BlockEntity.java       # Entidade de bloqueio com timestamps
│   │   │   │   ├── BoardColumnEntity.java # Entidade de coluna com lista de cards
│   │   │   │   ├── BoardColumnKindEnum.java # Enum: INITIAL, PENDING, FINAL, CANCEL
│   │   │   │   ├── BoardEntity.java       # Entidade de board com lista de colunas
│   │   │   │   └── CardEntity.java        # Entidade de card com coluna associada
│   │   │   └── migration/
│   │   │       └── MigrationStrategy.java # Execução do Liquibase redirecionando output para arquivo
│   │   ├── service/
│   │   │   ├── BoardColumnQueryService.java # Consultas de colunas
│   │   │   ├── BoardQueryService.java       # Consultas de boards com detalhes
│   │   │   ├── BoardService.java            # Criação e exclusão de boards (com transação)
│   │   │   ├── CardQueryService.java        # Consultas de cards
│   │   │   └── CardService.java            # Regras de negócio: mover, bloquear, cancelar
│   │   ├── ui/
│   │   │   ├── BoardMenu.java             # Menu interativo do board selecionado
│   │   │   └── MainMenu.java              # Menu principal: criar, selecionar, excluir board
│   │   └── Main.java                      # Ponto de entrada: executa migration e abre menu
│   └── resources/
│       └── db/changelog/
│           ├── db.changelog-master.yml    # Arquivo mestre do Liquibase
│           └── migrations/               # Scripts SQL versionados por timestamp
```

### Funcionalidades

**Boards**
- Criar board com nome e colunas configuráveis
- Selecionar board existente por ID
- Excluir board (com cascade no banco)

**Colunas**
- Coluna inicial (`INITIAL`) — obrigatória, destino dos novos cards
- Colunas intermediárias (`PENDING`) — quantidade configurável pelo usuário
- Coluna final (`FINAL`) — obrigatória, cards finalizados
- Coluna de cancelamento (`CANCEL`) — obrigatória, cards cancelados
- Visualizar coluna com seus cards

**Cards**
- Criar card (inserido automaticamente na coluna `INITIAL`)
- Mover card para a próxima coluna sequencial
- Bloquear card com motivo registrado
- Desbloquear card com motivo registrado
- Cancelar card (mover direto para coluna `CANCEL`)
- Visualizar detalhes: status de bloqueio, motivo, histórico de bloqueios, coluna atual
- Visualizar board com contagem de cards por coluna

### Regras de negócio

- Cards **bloqueados** não podem ser movidos nem cancelados
- Cards na coluna **FINAL** não podem ser movidos
- Cards nas colunas **FINAL** ou **CANCEL** não podem ser bloqueados
- Cada bloqueio registra `blocked_at` e `block_reason`; cada desbloqueio registra `unblock_at` e `unblock_reason`
- O histórico completo de bloqueios é mantido e contabilizado por card
- A movimentação segue estritamente a ordem das colunas (`order + 1`)

### Decisões de design

- **JDBC puro sem ORM** — acesso direto ao banco com `PreparedStatement`, sem abstração de JPA/Hibernate
- **autoCommit=false** — todas as conexões abrem com commit manual; cada operação de escrita faz `commit()` ou `rollback()` explicitamente
- **DAO por entidade** — cada entidade tem seu próprio DAO com queries específicas, sem DAO genérico
- **Service layer** — regras de negócio (validação de bloqueio, sequência de colunas, etc.) isoladas dos DAOs
- **DTOs com Record** — transferência de dados entre camadas usando `record` do Java, sem expor entidades
- **Exceções de domínio** — `CardBlockedException`, `CardFinishedException` e `EntityNotFoundException` para representar violações de regra de negócio
- **`OffSetDateTimeConverter`** — centraliza a conversão entre `Timestamp` do JDBC e `OffsetDateTime` em UTC
- **Liquibase com output redirecionado** — logs do Liquibase são redirecionados para `liquibase.log` para não poluir o terminal
- **`StatementImpl` para last insert ID** — uso do `getLastInsertID()` do conector MySQL para recuperar IDs gerados

### Tecnologias

| Tecnologia | Versão | Uso |
|---|---|---|
| Java | 21 | Linguagem principal |
| JDBC | — | Acesso ao banco sem ORM |
| MySQL | 8 | Banco de dados relacional |
| Liquibase | 4.29.1 | Migrations versionadas |
| Lombok | 1.18.34 | Geração de boilerplate (getters, construtores) |
| Gradle | — | Build e gerenciamento de dependências |

### Como executar

**Pré-requisitos:** Java 21+, MySQL rodando localmente, Gradle.

```bash
# 1. Crie o schema e o usuário no MySQL
CREATE DATABASE board;
CREATE USER 'board'@'localhost' IDENTIFIED BY 'board';
GRANT ALL PRIVILEGES ON board.* TO 'board'@'localhost';

# 2. Clone o repositório
git clone git@github.com:DwnlCR/board.git
cd board

# 3. Execute
./gradlew run
```

As migrations são aplicadas automaticamente pelo Liquibase na primeira execução.

---

## English

### About

A console-based **Kanban task management** application. Allows creating boards with configurable columns and managing cards through a structured workflow — including blocking, moving, and cancelling. Built with **pure JDBC** (no ORM), manual transaction control, and **Liquibase** for database migrations.

### Structure

```
src/
├── main/
│   ├── java/br/com/dwnl/
│   │   ├── dto/
│   │   │   ├── BoardColumnDTO.java        # Column summary (id, name, kind, card count)
│   │   │   ├── BoardColumnInfoDTO.java    # Column data used in movement rules
│   │   │   ├── BoardDetailsDTO.java       # Full board data with columns
│   │   │   └── CardDetailsDTO.java        # Full card data with block status
│   │   ├── exception/
│   │   │   ├── CardBlockedException.java  # Thrown when trying to move/cancel a blocked card
│   │   │   ├── CardFinishedException.java # Thrown when trying to move a finished card
│   │   │   └── EntityNotFoundException.java # Thrown when an entity is not found
│   │   ├── persistence/
│   │   │   ├── config/
│   │   │   │   └── ConnectionConfig.java  # JDBC connection factory with autoCommit=false
│   │   │   ├── converter/
│   │   │   │   └── OffSetDateTimeConverter.java # Timestamp ↔ OffsetDateTime UTC conversion
│   │   │   ├── dao/
│   │   │   │   ├── BlockDAO.java          # Block/unblock operations
│   │   │   │   ├── BoardColumnDAO.java    # Column CRUD and queries
│   │   │   │   ├── BoardDAO.java          # Board CRUD
│   │   │   │   └── CardDAO.java           # Card CRUD and queries with joins
│   │   │   ├── entity/
│   │   │   │   ├── BlockEntity.java       # Block entity with timestamps
│   │   │   │   ├── BoardColumnEntity.java # Column entity with card list
│   │   │   │   ├── BoardColumnKindEnum.java # Enum: INITIAL, PENDING, FINAL, CANCEL
│   │   │   │   ├── BoardEntity.java       # Board entity with column list
│   │   │   │   └── CardEntity.java        # Card entity with associated column
│   │   │   └── migration/
│   │   │       └── MigrationStrategy.java # Liquibase runner redirecting output to file
│   │   ├── service/
│   │   │   ├── BoardColumnQueryService.java # Column queries
│   │   │   ├── BoardQueryService.java       # Board queries with details
│   │   │   ├── BoardService.java            # Board creation and deletion (with transaction)
│   │   │   ├── CardQueryService.java        # Card queries
│   │   │   └── CardService.java            # Business rules: move, block, cancel
│   │   ├── ui/
│   │   │   ├── BoardMenu.java             # Interactive menu for the selected board
│   │   │   └── MainMenu.java              # Main menu: create, select, delete board
│   │   └── Main.java                      # Entry point: runs migration and opens menu
│   └── resources/
│       └── db/changelog/
│           ├── db.changelog-master.yml    # Liquibase master file
│           └── migrations/               # Timestamp-versioned SQL scripts
```

### Features

**Boards**
- Create a board with a name and configurable columns
- Select an existing board by ID
- Delete a board (with cascade in the database)

**Columns**
- Initial column (`INITIAL`) — required, destination for new cards
- Intermediate columns (`PENDING`) — configurable amount
- Final column (`FINAL`) — required, finished cards
- Cancellation column (`CANCEL`) — required, cancelled cards
- View a column with its cards

**Cards**
- Create a card (automatically placed in the `INITIAL` column)
- Move card to the next sequential column
- Block a card with a recorded reason
- Unblock a card with a recorded reason
- Cancel a card (move directly to the `CANCEL` column)
- View card details: block status, reason, block history, current column
- View board with card count per column

### Business rules

- **Blocked** cards cannot be moved or cancelled
- Cards in the **FINAL** column cannot be moved
- Cards in **FINAL** or **CANCEL** columns cannot be blocked
- Each block records `blocked_at` and `block_reason`; each unblock records `unblock_at` and `unblock_reason`
- Full block history is preserved and counted per card
- Movement strictly follows column order (`order + 1`)

### Design decisions

- **Pure JDBC without ORM** — direct database access via `PreparedStatement`, no JPA/Hibernate abstraction
- **autoCommit=false** — all connections open with manual commit; every write operation explicitly calls `commit()` or `rollback()`
- **DAO per entity** — each entity has its own DAO with specific queries, no generic DAO
- **Service layer** — business rules (block validation, column sequence, etc.) isolated from DAOs
- **DTOs with Record** — data transfer between layers using Java `record`, without exposing entities
- **Domain exceptions** — `CardBlockedException`, `CardFinishedException`, and `EntityNotFoundException` to represent business rule violations
- **`OffSetDateTimeConverter`** — centralizes conversion between JDBC `Timestamp` and `OffsetDateTime` in UTC
- **Liquibase with redirected output** — Liquibase logs are redirected to `liquibase.log` to keep the terminal clean
- **`StatementImpl` for last insert ID** — uses MySQL connector's `getLastInsertID()` to retrieve generated IDs

### Technologies

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 | Main language |
| JDBC | — | Database access without ORM |
| MySQL | 8 | Relational database |
| Liquibase | 4.29.1 | Versioned migrations |
| Lombok | 1.18.34 | Boilerplate generation (getters, constructors) |
| Gradle | — | Build tool and dependency management |

### How to run

**Prerequisites:** Java 21+, MySQL running locally, Gradle.

```bash
# 1. Create the schema and user in MySQL
CREATE DATABASE board;
CREATE USER 'board'@'localhost' IDENTIFIED BY 'board';
GRANT ALL PRIVILEGES ON board.* TO 'board'@'localhost';

# 2. Clone the repository
git clone git@github.com:DwnlCR/board.git
cd board

# 3. Run
./gradlew run
```

Liquibase migrations are applied automatically on first run.

---

[github.com/DwnlCR](https://github.com/DwnlCR)