# Build from the project root:
#   docker build -f deployment/Dockerfile -t workout-sessions .

FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build

COPY pom.xml .
COPY workout-sessions-api/pom.xml workout-sessions-api/
COPY workout-sessions-services/pom.xml workout-sessions-services/
COPY workout-sessions-persistence/pom.xml workout-sessions-persistence/

COPY workout-sessions-api/src workout-sessions-api/src
COPY workout-sessions-services/src workout-sessions-services/src
COPY workout-sessions-persistence/src workout-sessions-persistence/src

RUN mvn -B package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /build/workout-sessions-api/target/quarkus-app/lib/ lib/
COPY --from=build /build/workout-sessions-api/target/quarkus-app/*.jar ./
COPY --from=build /build/workout-sessions-api/target/quarkus-app/app/ app/
COPY --from=build /build/workout-sessions-api/target/quarkus-app/quarkus/ quarkus/

USER 1000

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]
