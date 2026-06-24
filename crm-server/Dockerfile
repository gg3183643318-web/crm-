FROM maven:3.9.9-eclipse-temurin-21
WORKDIR /app
COPY target/crm-server-0.1.0-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
