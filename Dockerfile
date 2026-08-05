# syntax=docker/dockerfile:1

# === Build stage
FROM eclipse-temurin:25-jdk AS builder
WORKDIR /workspace

# Copy just the wrapper + build files first so dependency resolution is cached
# in its own layer and doesn't re-run on every source change.
COPY gradlew gradlew.bat ./
COPY gradle ./gradle
COPY build.gradle.kts settings.gradle.kts ./
RUN chmod +x gradlew && ./gradlew --version

COPY src ./src
RUN ./gradlew bootJar --no-daemon -x test

# === Runtime stage
FROM eclipse-temurin:25-jre AS runtime

RUN groupadd --system monnet && useradd --system --gid monnet --home-dir /app monnet
WORKDIR /app

COPY --from=builder /workspace/build/libs/*.jar app.jar
RUN chown -R monnet:monnet /app
USER monnet

EXPOSE 8080

# No curl/wget in the base JRE image; use bash's /dev/tcp to hit the actuator
# health endpoint without adding extra packages.
HEALTHCHECK --interval=30s --timeout=3s --start-period=30s --retries=3 \
  CMD bash -c '\
    exec 3<>/dev/tcp/127.0.0.1/8080 && \
    printf "GET /actuator/health HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n" >&3 && \
    timeout 2 cat <&3 | grep -q "\"status\":\"UP\""' || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
