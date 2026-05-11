# crypto-monitor

Monitor de preços de criptomoedas em tempo real construído com Java 21, Spring Boot e Apache Kafka.

## Sobre o projeto

Consome ticks ao vivo da Binance via WebSocket, publica os eventos no Kafka e entrega as atualizações para o cliente via SSE (Server-Sent Events). Todos os ticks são persistidos no PostgreSQL para histórico.

## Arquitetura

```
Binance WebSocket
      |
BinanceWebSocketClient  (parse do JSON)
      |
PriceProducer           (publica no Kafka)
      |
Apache Kafka            (tópico: price-updates)
      |
PriceConsumer           (@KafkaListener)
      |
    /   \
PostgreSQL   SseController  -->  Browser
```

## Stack

- Java 21
- Spring Boot 4.0.6
- Apache Kafka 3.x
- PostgreSQL 15
- Java-WebSocket 1.5.4
- Docker Compose

## Pré-requisitos

- Java 21+
- Docker e Docker Compose
- Maven

## Como rodar

**1. Clone o repositório**
```bash
git clone https://github.com/seu-usuario/crypto-monitor.git
cd crypto-monitor
```

**2. Suba o ambiente com Docker**
```bash
docker compose up -d
```

Aguarde todos os containers ficarem `healthy`:
```bash
docker compose ps
```

**3. Suba a aplicação**
```bash
./mvnw spring-boot:run
```

**4. Teste o stream de preços**
```bash
curl -N http://localhost:8080/prices/stream
```

Saída esperada:
```
data:{"symbol":"BTCUSDT","price":81921.11,"changePct":1.23}
data:{"symbol":"BTCUSDT","price":81918.16,"changePct":1.21}
```

**5. Consulte o histórico no banco**
```bash
docker exec -it crypto-postgres psql -U user -d cryptodb \
  -c "SELECT symbol, price, received_at FROM price_ticks ORDER BY received_at DESC LIMIT 10;"
```

## Estrutura de pacotes

```
src/main/java/com/jota/crypto_monitor/
├── config/
│   └── KafkaConfig.java
├── model/
│   ├── PriceEventDTO.java
│   └── PriceTick.java
├── ingest/
│   ├── BinanceWebSocketClient.java
│   ├── PriceProducer.java
│   └── AppStartup.java
├── stream/
│   ├── PriceConsumer.java
│   └── SseController.java
└── repository/
    └── PriceTickRepository.java
```

## Variáveis de ambiente

| Variável | Padrão | Descrição |
|----------|--------|-----------|
| `spring.kafka.bootstrap-servers` | `localhost:9092` | Endereço do broker Kafka |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/cryptodb` | URL do banco |

## Possíveis evoluções

- Alertas configuráveis por variação percentual
- Suporte a múltiplas exchanges (Coinbase, Kraken)
- Dashboard com gráfico de preços em tempo real
- Cache Redis para último preço por símbolo
- Métricas com Micrometer + Grafana

## Licença

MIT
