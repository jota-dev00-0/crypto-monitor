# Crypto Monitor

Monitor de preços de criptomoedas em tempo real. O projeto recebe dados da Binance pelo WebSocket, processa os eventos com Apache Kafka, persiste os ticks no PostgreSQL e entrega as atualizações ao dashboard React por Server-Sent Events (SSE).

## Visão geral

Atualmente, o monitor acompanha o par **BTCUSDT**.

O fluxo de dados é:

```text
Binance (ticker WebSocket)
        |
        v
BinanceWebSocketClient
        |
        v
PriceProducer -> Apache Kafka (price-updates)
                        |
                        v
                 PriceConsumer
                  /         \
                 v           v
          PostgreSQL       SseController
                               |
                               v
                      Frontend React
                      (EventSource/SSE)
```

## Funcionalidades

- Consumo de atualizações do ticker BTCUSDT em tempo real.
- Publicação e consumo dos eventos pelo Apache Kafka.
- Persistência de símbolo, preço, variação e timestamp no PostgreSQL.
- Distribuição de atualizações para navegadores conectados via SSE.
- Dashboard React que exibe o ativo recebido e seu estado de conexão.
- Proxy de desenvolvimento do Vite para encaminhar `/api` ao backend.

## Tecnologias

### Backend

- Java 21
- Spring Boot 4.0.6
- Spring Kafka
- Spring Web MVC
- Java-WebSocket
- PostgreSQL 15
- Maven

### Frontend

- React 19
- TypeScript
- Vite 8
- Tailwind CSS 4
- Oxlint

### Infraestrutura local

- Apache Kafka
- Apache Zookeeper
- PostgreSQL
- Docker Compose

## Estrutura do projeto

```text
.
├── backend/
│   ├── src/main/java/com/jota/crypto_monitor/
│   │   ├── config/       # Configuração do Kafka
│   │   ├── ingest/       # WebSocket da Binance e produtor Kafka
│   │   ├── model/        # Eventos e entidade de persistência
│   │   ├── repository/   # Repositório JPA
│   │   └── stream/       # Consumidor Kafka e endpoint SSE
│   ├── src/main/resources/
│   ├── docker-compose.yml
│   ├── init.sql
│   └── pom.xml
└── frontend/
    ├── src/
    │   ├── services/     # Conexão SSE com o backend
    │   └── App.tsx
    ├── package.json
    └── vite.config.ts
```

## Pré-requisitos

- Java 21 ou superior
- Maven (ou o wrapper `mvnw`)
- Node.js e npm
- Docker e Docker Compose

## Executando o projeto

### 1. Suba Kafka e PostgreSQL

Na raiz do repositório:

```bash
cd backend
docker compose up -d
docker compose ps
```

Os containers criados são:

- `crypto-zookeeper`
- `crypto-kafka`
- `crypto-postgres`

### 2. Inicie o backend

Em outro terminal, ainda dentro de `backend/`:

```bash
./mvnw spring-boot:run
```

O backend ficará disponível em `http://localhost:8080`.

O WebSocket da Binance é aberto automaticamente quando a aplicação inicia.

### 3. Inicie o frontend

Em outro terminal:

```bash
cd frontend
npm install
npm run dev
```

O dashboard ficará disponível em `http://localhost:5173`.

Durante o desenvolvimento, o Vite encaminha `/api/prices/stream` para `http://localhost:8080/prices/stream`.

## Configuração do frontend

Por padrão, o frontend tenta se conectar a `/api/prices/stream`. Esse endereço funciona com o proxy configurado no Vite.

Para apontar diretamente para outra API, defina `VITE_API_BASE_URL` antes de iniciar ou compilar o frontend:

```bash
VITE_API_BASE_URL=http://localhost:8080 npm run dev
```

Nesse formato, o endereço final usado será `http://localhost:8080/prices/stream`.

## Endpoints

| Método | Caminho | Descrição |
|--------|---------|-----------|
| `GET` | `/prices/stream` | Abre o stream SSE com eventos nomeados `price-update` |

Exemplo de payload recebido pelo frontend:

```json
{
  "symbol": "BTCUSDT",
  "price": 81921.11,
  "variation": 1.23,
  "receivedAt": "2026-12-17T02:00:05Z"
}
```

Você também pode testar o stream diretamente:

```bash
curl -N -H "Accept: text/event-stream" http://localhost:8080/prices/stream
```

## Banco de dados

O PostgreSQL usa o banco `cryptodb` e o usuário `user`.

O arquivo `backend/init.sql` cria a tabela `price_ticks` na primeira inicialização do volume:

```sql
SELECT symbol, price, change_pct, received_at
FROM price_ticks
ORDER BY received_at DESC
LIMIT 10;
```

Com os containers ativos:

```bash
docker exec -it crypto-postgres psql -U user -d cryptodb
```

## Comandos úteis

### Backend

```bash
cd backend
./mvnw test
./mvnw spring-boot:run
```

### Frontend

```bash
cd frontend
npm run dev
npm run build
npm run lint
npm run preview
```

### Infraestrutura

```bash
cd backend
docker compose ps
docker compose logs -f
docker compose down
```

Para remover também o volume com os dados do PostgreSQL:

```bash
cd backend
docker compose down -v
```

## Configurações principais

As configurações padrão do backend estão em `backend/src/main/resources/application.properties`.

| Configuração | Valor padrão | Descrição |
|--------------|--------------|-----------|
| `spring.kafka.bootstrap-servers` | `localhost:9092` | Endereço do broker Kafka |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/cryptodb` | URL do PostgreSQL |
| `spring.datasource.username` | `user` | Usuário do PostgreSQL |
| `spring.jpa.hibernate.ddl-auto` | `validate` | Validação do schema pelo Hibernate |

## Possíveis evoluções

- Monitoramento de múltiplos pares e exchanges.
- Reconexão automática com indicador de estado no frontend.
- Gráficos históricos e seleção de ativos.
- Alertas configurados por variação percentual.
- Lista paginada do histórico no banco.
- Métricas com Micrometer, Prometheus e Grafana.
