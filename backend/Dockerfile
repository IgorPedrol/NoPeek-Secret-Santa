# ============================================================
# Stage 1: Build da aplicação Spring Boot (Kotlin + Java 21)
# ============================================================
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /workspace

COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle

# Garante quebra de linha LF caso o repositório tenha sido commitado no Windows
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

COPY src ./src
RUN ./gradlew bootJar --no-daemon -x test

# ============================================================
# Stage 2: Imagem final enxuta com JRE 21 e usuário não-root
# ============================================================
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=builder /workspace/build/libs/app.jar /app/app.jar
RUN chown -R appuser:appgroup /app

USER appuser
EXPOSE 8080

# Otimizações de JVM 21 para containers enxutos (Render 512MB / 1 vCPU):
# - TieredStopAtLevel=1: evita compilação C2 pesada no boot, reduzindo cold start em ~35-50%
# - UseSerialGC: menor overhead de memória e CPU em container de 1 vCPU
# - lazy-initialization + jmx=false: inicializa beans sob demanda e economiza RAM no startup
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-XX:+UseSerialGC", "-XX:+TieredCompilation", "-XX:TieredStopAtLevel=1", "-Dspring.jmx.enabled=false", "-Dspring.main.lazy-initialization=true", "-jar", "/app/app.jar"]
