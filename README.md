# software-design-2

## Требования

- Java 11+
- Maven 3.9+
- Docker
- Bash для `run-*.sh`

## Сервисы

- `service1` и `service2`: экземпляры provider с регистрацией в ZooKeeper
- `client`: клиент, который получает курс с round-robin балансировкой через ZooKeeper
- `zookeeper`: реестр сервисов
- `prometheus` и `grafana`: стек мониторинга

## Запуск ZooKeeper

```bash
docker compose -f monitoring/docker-compose.yml up -d zookeeper
```

Порт ZooKeeper:

- `2181` — порт, по которому `service1`, `service2` и `client` подключаются к ZooKeeper

## Запуск provider

```bash
./run-provider.sh 8080 localhost localhost:2181 /services/currency-rate-provider service1
./run-provider.sh 8081 localhost localhost:2181 /services/currency-rate-provider service2
```

Эндпоинты:

- `http://localhost:8080/api/rate`
- `http://localhost:8080/actuator/prometheus`
- `http://localhost:8081/api/rate`
- `http://localhost:8081/actuator/prometheus`

## Запуск client

```bash
./run-printer.sh localhost:2181 2 /services/currency-rate-provider client 8090
```

Эндпоинт:

- `http://localhost:8090/actuator/prometheus`

## Запуск мониторинга

```bash
docker compose -f monitoring/docker-compose.yml up -d prometheus grafana
```

Эндпоинты:

- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000`
- логин Grafana: `admin/admin`

В репозитории имеются:

- provisioning datasource для Prometheus
- готовый dashboard `Rate Platform Overview`
- scrape-конфигурация для `client`, `service1`, `service2` и `zookeeper`

## Метрики

Метрики provider в Prometheus:

- `rate_provider_requests_total` с тегом `client`
- `rate_provider_server_errors_total` с тегом `client`
- `rate_provider_request_latency_seconds_*` — набор метрик таймера, из которого считаются среднее время, медиана и перцентили

Пояснения:

- запросы в секунду с разбивкой по клиентам: `rate_provider_requests_total`
- количество `500`-ошибок: `rate_provider_server_errors_total`
- среднее, медиана и n-% перцентиль времени обработки: `rate_provider_request_latency_seconds_*`

В dashboard отображаются основные метрики сервисов:

- память
- потоки
- CPU

## Pact

Consumer-тесты:

```bash
mvn -pl rate-printer test
```

Перед проверкой provider-контрактов нужно поднять Pact Broker:

```bash
docker compose -f pact-broker/docker-compose.yml up -d
```

Публикация pact:

```bash
./scripts/pact/publish-pacts.sh
```

Проверка provider-контрактов:

```bash
mvn -pl currency-rate-provider test -Dpactbroker.url=http://localhost:9292
```
