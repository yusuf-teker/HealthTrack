# Build stage using JDK 21 (Gradle Wrapper downloads the exact Gradle version)
FROM eclipse-temurin:21-jdk AS build
COPY . /home/gradle/src
WORKDIR /home/gradle/src
RUN chmod +x ./gradlew && ./gradlew :server:installDist --no-daemon

# Runtime stage using a lightweight JDK 21 JRE image
FROM eclipse-temurin:21-jre-alpine
EXPOSE 8080
WORKDIR /app

# Copy the built Ktor server from the build stage
COPY --from=build /home/gradle/src/server/build/install/server ./

# Render sets the PORT environment variable dynamically
ENV PORT=8080

# Run the Ktor server
CMD ["./bin/server"]
