FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY target/gateway-service.jar app.jar

EXPOSE 9000

ENTRYPOINT ["java", "-jar", "app.jar"]
