FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /build

COPY pom.xml .
COPY libs/pom.xml libs/pom.xml
COPY libs/common-core/pom.xml libs/common-core/pom.xml
COPY libs/common-security/pom.xml libs/common-security/pom.xml
COPY services/api-gateway/pom.xml services/api-gateway/pom.xml
COPY services/auth-service/pom.xml services/auth-service/pom.xml
COPY services/financial-service/pom.xml services/financial-service/pom.xml
COPY services/inventory-service/pom.xml services/inventory-service/pom.xml
COPY services/lead-service/pom.xml services/lead-service/pom.xml

RUN apk add --no-cache maven && \
    mvn dependency:go-offline -pl services/financial-service -am -B -q || true

COPY libs/ libs/
COPY services/financial-service/src/ services/financial-service/src/

RUN mvn clean package -pl services/financial-service -am -DskipTests -B -q

FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S app && adduser -S app -G app

WORKDIR /app

COPY --from=builder /build/services/financial-service/target/financial-service.jar app.jar

RUN chown -R app:app /app
USER app

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
