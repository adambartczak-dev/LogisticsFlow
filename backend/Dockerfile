# Stage 1 - Build

FROM eclipse-temurin:25-jdk AS build

WORKDIR /workspace

COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src

RUN sed -i 's/\r$//' mvnw \
    && chmod +x mvnw \
    && ./mvnw -B -ntp -DskipTests package


# Stage 2 - Runtime

FROM eclipse-temurin:25-jre

WORKDIR /app

RUN groupadd --system logisticsflow \
    && useradd --system --gid logisticsflow logisticsflow

COPY --from=build \
    /workspace/target/logisticsflow-0.0.1-SNAPSHOT.jar \
    app.jar

USER logisticsflow

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]