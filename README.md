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

## Локальный запуск

### 1. Сборка релизных артефактов

```bash
./scripts/build-release.sh
```

### 2. Запуск ZooKeeper

```bash
docker compose -f monitoring/docker-compose.yml up -d zookeeper
```

Порт ZooKeeper:

- `2181` — порт, по которому `service1`, `service2` и `client` подключаются к ZooKeeper

### 3. Запуск provider

```bash
./run-provider.sh 8080 localhost localhost:2181 /services/currency-rate-provider service1
./run-provider.sh 8081 localhost localhost:2181 /services/currency-rate-provider service2
```

Эндпоинты:

- `http://localhost:8080/api/rate`
- `http://localhost:8080/actuator/prometheus`
- `http://localhost:8081/api/rate`
- `http://localhost:8081/actuator/prometheus`

### 4. Запуск client

```bash
./run-printer.sh localhost:2181 5 /services/currency-rate-provider client 8090
```

Эндпоинт:

- `http://localhost:8090/actuator/prometheus`

### 5. Запуск мониторинга

```bash
docker compose -f monitoring/docker-compose.yml up -d prometheus grafana
```

Эндпоинты:

- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000`
- логин Grafana: `admin/admin`

В локальном сценарии Prometheus собирает метрики с хоста через порты `8080`, `8081` и `8090`

## Production-like запуск через Docker Compose

### 1. Сборка образов

```bash
docker compose -f docker-compose.app.yml build
```

### 2. Запуск приложения

```bash
docker compose -f docker-compose.app.yml up -d
```

Будут подняты:

- `zookeeper`
- `service1`
- `service2`
- `client`
- `prometheus`
- `grafana`

Эндпоинты:

- `http://localhost:8090/actuator/prometheus`
- `http://localhost:9090`
- `http://localhost:3000`

Остановка:

```bash
docker compose -f docker-compose.app.yml down
```

## Конфигурация

Основные переменные окружения provider:

- `SERVER_PORT`
- `PROVIDER_INSTANCE_NAME`
- `PROVIDER_ADVERTISED_HOST`
- `PROVIDER_ZK_CONNECT`
- `PROVIDER_REGISTRY_PATH`
- `PROVIDER_ZK_SESSION_TIMEOUT`
- `PROVIDER_ZK_CONNECT_TIMEOUT`
- `APP_SHUTDOWN_TIMEOUT`

Основные переменные окружения client:

- `SERVER_PORT`
- `PRINTER_INSTANCE_NAME`
- `PRINTER_ZK_CONNECT`
- `PRINTER_INTERVAL`
- `PRINTER_REGISTRY_PATH`
- `PRINTER_ZK_SESSION_TIMEOUT`
- `PRINTER_ZK_CONNECT_TIMEOUT`
- `PRINTER_HTTP_CONNECT_TIMEOUT`
- `PRINTER_HTTP_READ_TIMEOUT`
- `PRINTER_SHUTDOWN_TIMEOUT`
- `APP_SHUTDOWN_TIMEOUT`

Профили:

- `dev` — локальный профиль по умолчанию
- `prod` — используется в `docker-compose.app.yml`

## Логи

- provider и client пишут логи в консоль
- логи контейнеров можно смотреть через `docker compose logs`
- отдельные log-файлы приложением не создаются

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


## Что изменено для 12-factor-app

- `V. Сборка, релиз, выполнение`:
  - сборка вынесена в отдельный шаг `./scripts/build-release.sh`
  - `run-provider.sh` и `run-printer.sh` запускают уже собранные `jar`, а не `mvn spring-boot:run`
  - для production-like запуска добавлены `Dockerfile` и `docker-compose.app.yml`

- `IX. Одноразовость (Disposability)`:
  - включён graceful shutdown через Spring Boot
  - provider снимает регистрацию в ZooKeeper при остановке
  - client завершает фоновую задачу аккуратно, без немедленного прерывания активного цикла

- `X. Паритет разработки/работы приложения`:
  - локальный и контейнерный запуск используют один и тот же собранный артефакт
  - локальная среда по умолчанию работает с профилем `dev`
  - контейнерный сценарий запускает сервисы с профилем `prod`

- `XI. Журналирование (Logs)`:
  - все сообщения приложения идут через стандартный логгер
  - логи пишутся в консольный поток и читаются через `stdout`

/+

- убраны жёстко заданные IP-адреса из Prometheus-конфига для локального запуска
- вынесены в конфигурацию таймауты ZooKeeper и HTTP-клиента у `rate-printer`