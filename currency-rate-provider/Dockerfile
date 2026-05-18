FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /workspace

COPY pom.xml pom.xml
COPY currency-rate-provider/pom.xml currency-rate-provider/pom.xml
COPY rate-printer/pom.xml rate-printer/pom.xml
COPY currency-rate-provider/src currency-rate-provider/src

RUN mvn -pl currency-rate-provider -am -Dmaven.test.skip=true package

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /workspace/currency-rate-provider/target/currency-rate-provider-*.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
