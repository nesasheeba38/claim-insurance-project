FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apk add --no-cache maven && mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S insurance && adduser -S insurance -G insurance
COPY --from=build /app/target/*.jar app.jar
RUN mkdir -p /app/uploads && chown -R insurance:insurance /app
USER insurance
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
