FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /build

COPY pom.xml .
COPY services/api-gateway/pom.xml services/api-gateway/pom.xml

RUN apk add --no-cache maven && \
    mvn dependency:go-offline -pl services/api-gateway -am -B -q || true

COPY services/api-gateway/src/ services/api-gateway/src/

RUN mvn clean package -pl services/api-gateway -am -DskipTests -B -q

FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S app && adduser -S app -G app

WORKDIR /app

COPY --from=builder /build/services/api-gateway/target/*.jar app.jar

RUN chown -R app:app /app
USER app

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
