# software-design-2

## Требования

- Java 11+
- Maven 3.9+
- Docker
- Bash (для `*.sh` скриптов)

## Запуск ZooKeeper

```
docker run --name zookeeper -p 2181:2181 -d zookeeper:3.9
```

## Запуск сервисов

Provider (2 экземпляра для round-robin):

```
./run-provider.sh 8080 localhost localhost:2181 /services/currency-rate-provider
./run-provider.sh 8081 localhost localhost:2181 /services/currency-rate-provider
```

Printer:

```
./run-printer.sh localhost:2181 2 /services/currency-rate-provider
```

## Запуск Pact Broker

```
docker compose -f pact-broker/docker-compose.yml up -d
```

Broker: `http://localhost:9292`

## Consumer contract (rate-printer)

Сгенерировать pact-файлы:

```
mvn -pl rate-printer clean test
```

Опубликовать в broker:

```
./scripts/pact/publish-pacts.sh
```

Опциональные переменные:

- `PACT_BROKER_BASE_URL` (по умолчанию `http://localhost:9292`)
- `PACT_CONSUMER_VERSION` (по умолчанию `local-dev`)
- `PACT_CONSUMER_BRANCH` (по умолчанию `main`)

## Provider verification (currency-rate-provider)

Проверить API provider по контрактам из Pact Broker:

```
./scripts/pact/verify-provider.sh
```

Или напрямую Maven-командой:

```
mvn -pl currency-rate-provider test \
  -Dpactbroker.url=http://localhost:9292 \
  -Dpact.verifier.publishResults=true \
  -Dpact.provider.version=1.0.0
```

Опциональные переменные для скрипта:

- `PACT_BROKER_BASE_URL`
- `PACT_PROVIDER_VERSION`
- `PACT_PROVIDER_TAG`
