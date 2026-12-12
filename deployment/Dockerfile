# syntax=docker/dockerfile:1

# ---------- Etapa 1: compilación ----------
# Compila el jar dentro de Docker: no hace falta tener Java instalado en la máquina.
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace

COPY . .
# La caché de Gradle se conserva entre construcciones (BuildKit) para no descargar
# las dependencias cada vez. Las pruebas corren en la CI, no al construir la imagen.
RUN --mount=type=cache,target=/root/.gradle \
    chmod +x gradlew && \
    ./gradlew :app-service:bootJar -x test --no-daemon --console=plain

# ---------- Etapa 2: ejecución ----------
# Solo el JRE y el jar: imagen más liviana y con menos superficie de ataque.
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
WORKDIR /app
COPY --from=build --chown=appuser:appgroup /workspace/applications/app-service/build/libs/FranchiseApi.jar app.jar

ENV JAVA_OPTS="-XX:MaxRAMPercentage=70 -XX:+ExitOnOutOfMemoryError -Djava.security.egd=file:/dev/./urandom"
USER appuser
EXPOSE 8080

HEALTHCHECK --interval=15s --timeout=5s --start-period=40s --retries=3 \
    CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["/bin/sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
