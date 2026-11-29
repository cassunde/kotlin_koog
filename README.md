# Kotlin + Koog AI Agents POC

Repositório prático de exploração e referência do **[Koog](https://github.com/JetBrains/koog)** (`ai.koog:koog-agents-jvm:1.3.0`) — o framework oficial da JetBrains em Kotlin para construção de **Agentes de IA**, grafos de execução (Strategies), Function Calling (Tools), Structured Outputs, Eventos e Skills, integrado ao **Spring Boot** e **Ollama** (execução 100% local).

---

## Visão Geral da Arquitetura

O projeto está dividido em duas frentes complementares:

1. **Exemplos Isolados (`com.cassunde.agent.samples`)**: Scripts executáveis (`fun main()`) focados em cada primitiva do Koog individualmente para aprendizado rápido.
2. **Aplicação Spring Boot (`com.cassunde.agent`)**: API REST integrada com PostgreSQL (Spring Data JPA) demonstrando como orquestrar agentes Koog em fluxos de negócio reais (extração estruturada + validação determinística em banco vs. raciocínio multi-hop autônomo via Tools).

```mermaid
flowchart LR
    subgraph Samples ["Samples (Standalone)"]
        B["Basic Agent"]
        E["Event Handling"]
        O["Structured Output"]
        S["Graph Strategy & Routing"]
        T["Tools (HTTP Client)"]
        SK["Agent Skills (SKILL.md)"]
    end

    subgraph SpringApp ["Spring Boot + JPA + Koog"]
        API["AgentController (/api/agent/stock)"]
        ST1["StockStrategy (Grafo Determinístico)"]
        ST2["StockAssistantStrategy (Multi-Hop Tool Loop)"]
        DB[("PostgreSQL (Product / Stock)")]
        API --> ST1
        API --> ST2
        ST1 --> DB
        ST2 --> DB
    end

    Ollama(("Ollama Local\n(Llama 3.2 / LFM3)"))
    Samples --> Ollama
    SpringApp --> Ollama
```

---

## Pré-requisitos

- **Java 21+**
- **Maven 3.9+** (ou utilize o `./mvnw` incluso)
- **[Ollama](https://ollama.com/)** rodando localmente em `http://localhost:11434`
- **PostgreSQL** (necessário apenas para subir a aplicação Spring Boot completa; os exemplos do pacote `samples` rodam de forma standalone sem banco de dados)

### Modelos Ollama Utilizados

Baixe os modelos utilizados nos exemplos antes de executar:

```bash
# Utilizado nos fluxos Spring Boot (StockStrategy / StockAssistantStrategy)
ollama pull llama3.2:3b

# Modelo customizado configurado em PrivateModels.kt (utilizado nos samples)
# Caso utilize outro modelo local (ex: llama3.2:3b ou qwen2.5), basta ajustar o id em PrivateModels.kt
ollama pull lfm3:latest
```

---

## Guia de Exemplos (`src/main/kotlin/com/cassunde/agent/samples`)

Cada arquivo abaixo possui uma função `main()` independente que pode ser executada diretamente pela IDE (IntelliJ IDEA):

### 1. Agente Básico (`samples/basic/AgentBasic.kt`)
Demonstra a configuração mínima de um `AIAgent` com `singleRunStrategy()` e `simpleOllamaAIExecutor()`.

### 2. Observabilidade e Eventos (`samples/events/AgentBasicWithEvents.kt`)
Mostra como interceptar o ciclo de vida do agente usando a feature `handleEvents`:
- `onLLMCallStarting` / `onLLMCallCompleted`
- `onAgentExecutionFailed`
- `onLLMStreamingFailed`

### 3. Structured Outputs (`samples/objects/AgentObject.kt`)
Extrai dados de um texto em linguagem natural diretamente para classes Kotlin tipadas (`ProductCatalog` e `Product`) anotadas com `@Serializable` e `@LLMDescription`, utilizando `requestLLMStructured<ProductCatalog>()` dentro de um nó do grafo.

### 4. Grafos e Roteamento Condicional (`samples/strategy/AgentCondition.kt`)
Constrói uma `strategy` customizada em formato de grafo direcionado:
- **`classificationNode`**: Avalia a entrada e classifica a requisição (`Classification.AUDIT` ou `Classification.PROCESS`).
- **Arestas Condicionais (`edge`)**: Usa `onCondition { ... } transformed { ... }` para encaminhar a execução para `auditNode` ou `freeNode` sem depender exclusivamente do LLM para o controle de fluxo.

### 5. Function Calling / Tools (`samples/tools/`)
Demonstra como expor funções Kotlin como ferramentas para o LLM usando `@Tool`, `@LLMDescription` e `ToolSet`:
- **`ProductsTool.kt`**: Implementa ferramentas que consomem uma API HTTP (`http://localhost:3000/products`) para consultar estoque (`checkStock`), listar produtos (`getAllProducts`), atualizar descrições comerciais (`updateDescription`) e reservar itens (`reserve`), retornando respostas tipadas com `sealed interface` (`ProductResponse`).
- **`AgentReservador.kt`**: Agente instruído via System Prompt a normalizar nomes para o singular, verificar o estoque via tool e efetuar a reserva apenas se houver saldo disponível.
- **`AgentUpdateDescription.kt`**: Agente que consulta todos os produtos cadastrados e reescreve suas descrições com foco comercial utilizando as tools de leitura e atualização.

> **Dica para testar os exemplos de Tools (`ProductsTool`)**: Suba uma API mock na porta `3000` (por exemplo, com `npx json-server db.json --port 3000`) contendo uma coleção `products` com os campos `id`, `name`, `stock`, `price` e `description`.

### 6. Descoberta e Injeção de Skills (`samples/skill/ResumeTextWithSkill.kt`)
Demonstra o módulo de **Skills** do Koog (`ai.koog.skills`):
- Descobre automaticamente arquivos `SKILL.md` em `src/main/resources/skills/` via `discoverSkills()`.
- Gera o bloco XML de diretrizes com `generateSkillsPrompt(discoveredSkills, SkillsPromptFormat.XML)` e o injeta no `systemPrompt` do agente combinado ao `ToolRegistry`.

---

## Aplicação Spring Boot: Assistente de Estoque

A aplicação principal (`AgentApplication.kt`) expõe dois padrões arquiteturais distintos para resolver problemas de negócio com LLMs sobre uma base PostgreSQL (`product` e `stock`):

### Padrão 1: Pipeline Determinístico com Extração Estruturada (`StockStrategy.kt`)
**Endpoint:** `POST /api/agent/stock`

O controle de fluxo pertence ao grafo da aplicação, usando o LLM onde ele é forte (interpretação de linguagem natural e geração de resposta) e código Kotlin puro para regras de negócio:
1. **`extractNode`**: Usa `requestLLMStructured<ProductCatalog>()` para extrair os produtos solicitados pelo usuário.
2. **`verifyStockNode`**: Consulta o `StockRepository` (PostgreSQL) de forma determinística para validar o saldo de cada item.
3. **Arestas Condicionais**:
   - Se todos os itens tiverem estoque (`all { it.hasStock }`), avança para `registerOrderNode`.
   - Se algum item estiver sem saldo, desvia para `outOfStockNode` informando exatamente quais itens faltam.

```bash
curl -X POST http://localhost:8080/api/agent/stock \
  -H "Content-Type: application/json" \
  -d '{"message": "Gostaria de comprar 1 Notebook Dell e 1 Mouse Gamer"}'
```

### Padrão 2: Agente Autônomo Multi-Hop com Tools (`StockAssistantStrategy.kt`)
**Endpoint:** `POST /api/agent/stock/chat`

O grafo implementa um loop de raciocínio (`nodeLLMRequest` → `nodeExecuteTools` → `nodeLLMSendToolResults`) permitindo que o LLM encadeie múltiplas chamadas de ferramentas (`StockTools`) antes de responder:
1. Consulta o produto principal com `findStockByProductName`.
2. Caso o saldo seja zero ou o produto não exista, o próprio agente decide consultar um segundo produto mencionado pelo usuário ou acionar `listAvailableProductsInStock` para sugerir alternativas disponíveis.

```bash
curl -X POST http://localhost:8080/api/agent/stock/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Vocês têm Notebook Dell em estoque? Se não tiver, quais produtos estão disponíveis?"}'
```

---

## Configurando e Executando a Aplicação Spring Boot

### 1. Variáveis de Ambiente (Banco de Dados)
A configuração em `src/main/resources/application.yml` utiliza variáveis de ambiente com valores padrão locais:

| Variável | Padrão | Descrição |
| :--- | :--- | :--- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/agent_db` | URL JDBC do PostgreSQL |
| `DB_USERNAME` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | `postgres` | Senha do banco |

### 2. Subindo um PostgreSQL rápido via Docker (Opcional)

```bash
docker run --name koog-postgres \
  -e POSTGRES_DB=agent_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -d postgres:16-alpine
```

### 3. Executando a aplicação

```bash
./mvnw spring-boot:run
```

---

## Estrutura do Projeto

```text
src/main/
├── kotlin/com/cassunde/agent/
│   ├── AgentApplication.kt                  # Entrypoint Spring Boot
│   ├── controller/
│   │   ├── AgentController.kt               # Endpoints REST dos agentes (/api/agent/stock)
│   │   └── StockController.kt               # Endpoint REST de consulta direta (/api/products/{name}/stock)
│   ├── domain/                              # Entidades JPA (ProductEntity, StockEntity) e Repositories
│   ├── llm/
│   │   ├── model/                           # DTOs @Serializable com @LLMDescription
│   │   ├── models/PrivateModels.kt          # Definição customizada de LLModel (Ollama)
│   │   ├── strategy/
│   │   │   ├── StockStrategy.kt             # Grafo determinístico com Structured Output
│   │   │   └── StockAssistantStrategy.kt    # Grafo multi-hop com chamada de Tools
│   │   └── tool/StockTools.kt               # ToolSet Spring Component integrado ao StockRepository
│   ├── samples/                             # Exemplos isolados (basic, events, objects, skill, strategy, tools)
│   └── services/StockService.kt             # Camada de serviço transacional
└── resources/
    ├── application.yml                      # Configurações Spring Datasource, JPA e Koog Ollama
    └── skills/reserva-de-produtos/SKILL.md  # Definição de Skill utilizada no exemplo de Skills
```
