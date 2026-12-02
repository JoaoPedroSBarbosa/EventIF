# ===================== Estágio 1: build =====================
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app

# Copia apenas o necessário para resolver dependências primeiro (cache)
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copia o código e empacota (pula testes; testes rodam no CI)
COPY src ./src
RUN mvn -B package -DskipTests

# Extrai o JAR em camadas (layered JAR) para runtime mais eficiente
RUN java -Djarmode=layertools -jar target/*.jar extract

# ===================== Estágio 2: runtime =====================
FROM eclipse-temurin:21-jre-alpine

# Executa como usuário não-root (hardening)
RUN addgroup --system app && adduser --system --ingroup app app
USER app

WORKDIR /app

# Copia as camadas na ordem: menos voláteis primeiro (mais cache)
COPY --from=builder /app/dependencies/ ./
COPY --from=builder /app/spring-boot-loader/ ./
COPY --from=builder /app/snapshot-dependencies/ ./
COPY --from=builder /app/application/ ./

# JVM container-aware (75% da RAM do container) e graceful shutdown
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", \
            "org.springframework.boot.loader.launch.JarLauncher"]