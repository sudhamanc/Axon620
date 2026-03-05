FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY catalog-domain/pom.xml catalog-domain/
COPY catalog-application/pom.xml catalog-application/
COPY catalog-infrastructure/pom.xml catalog-infrastructure/
COPY catalog-api/pom.xml catalog-api/
RUN mvn dependency:go-offline -B

COPY catalog-domain/src catalog-domain/src
COPY catalog-application/src catalog-application/src
COPY catalog-infrastructure/src catalog-infrastructure/src
COPY catalog-api/src catalog-api/src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S axon && adduser -S axon -G axon
USER axon

COPY --from=build /app/catalog-api/target/*.jar app.jar

ENV JAVA_OPTS="-XX:+UseG1GC -XX:MaxGCPauseMillis=100 -XX:+UseStringDeduplication -Xms512m -Xmx2g"

EXPOSE 8080 8081
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
