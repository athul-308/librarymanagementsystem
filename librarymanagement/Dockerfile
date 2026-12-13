FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn -DskipTests package -B

FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
COPY --from=build /app/target/librarymanagement-0.0.1-SNAPSHOT.jar /app/librarymanagement.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/librarymanagement.jar"]
