FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S simulator && adduser -S simulator -G simulator
USER simulator
WORKDIR /app
COPY build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
