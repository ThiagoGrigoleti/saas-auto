FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /build

COPY pom.xml .
COPY services/lead-service/pom.xml services/lead-service/pom.xml

RUN apk add --no-cache maven && \
    mvn dependency:go-offline -pl services/lead-service -am -B -q || true

COPY services/lead-service/src/ services/lead-service/src/

RUN mvn clean package -pl services/lead-service -am -DskipTests -B -q

FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S app && adduser -S app -G app

WORKDIR /app

COPY --from=builder /build/services/lead-service/target/*.jar app.jar

RUN chown -R app:app /app
USER app

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]
