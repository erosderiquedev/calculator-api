# ── Stage 1: Build ───────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jdk-alpine AS builder

LABEL authors="erosderiquedev"
WORKDIR /workspace

# Install build dependencies
RUN apk add --no-cache maven

# Copy POMs first to cache dependencies
COPY pom.xml .
COPY rest/pom.xml rest/pom.xml
COPY calculator/pom.xml calculator/pom.xml

# Download dependencies offline
RUN mvn dependency:go-offline -B --no-transfer-progress

# Copy source code
COPY rest/src rest/src
COPY calculator/src calculator/src

# Build the specific module and its dependencies
RUN mvn package -pl calculator -am -DskipTests -B --no-transfer-progress

# ── Stage 2: Runtime ──────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app
RUN mkdir -p logs

# Copy the generated JAR from builder stage
COPY --from=builder /workspace/calculator/target/*.jar app.jar

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]