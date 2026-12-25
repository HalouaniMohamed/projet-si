FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
# The libraries change less often than the code. In their own layer, Docker downloads them only when pom.xml changes.
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
# The tests start a MySQL container, which is not possible inside a build. CI runs them before this step.
RUN mvn -B package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system app
COPY --from=build /src/target/*.jar app.jar
USER app
EXPOSE 8089
ENTRYPOINT ["java", "-jar", "app.jar"]
