# software-design-2

`currency-rate-provider` регистрируется в ZooKeeper, `rate-printer` находит все инстансы и делает round-robin балансировку.

## Запуск ZooKeeper (через Docker)

```bash
docker run --name zookeeper -p 2181:2181 -d zookeeper:3.9
```

## Зависимости Java

В папке `libs/` должны быть:

1. `zookeeper-*.jar`
2. `zookeeper-jute-*.jar`
3. `slf4j-api-*.jar`
4. `slf4j-simple-*.jar`


## Проверка балансировки

Несколько инстансов Provider:

```bash
./run-provider.sh 8080 localhost localhost:2181 /services/currency-rate-provider
./run-provider.sh 8081 localhost localhost:2181 /services/currency-rate-provider
```

Printer:

```bash
./run-printer.sh localhost:2181 2 /services/currency-rate-provider
```
