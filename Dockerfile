FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

# Copy gradle files
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

# Copy source code
COPY src src

# Make gradlew executable and build
RUN chmod +x ./gradlew
RUN ./gradlew bootJar --no-daemon

# Run the application
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "build/libs/SagarRealtyProperties.jar"]
