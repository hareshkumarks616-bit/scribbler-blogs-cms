# Stage 1: Build with Maven on Java 25
FROM maven:3.9.11-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# Extract executable JAR into AOT-friendly layout
RUN java -Djarmode=tools -jar target/*.jar extract --destination extracted

# Stage 2: Minimal Java 25 JRE Runtime + Project Leyden AOT Training
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring

COPY --from=build /app/extracted ./

# Project Leyden AOT training run (heap pinned to 384m to match Render's 512MB runtime container)
RUN java \
  -Xmx384m \
  -XX:+UseCompactObjectHeaders \
  -XX:+UseSerialGC \
  -XX:AOTCacheOutput=app.aot \
  -Dspring.context.exit=onRefresh \
  -Dspring.datasource.url=jdbc:h2:mem:aotdb \
  -Dspring.flyway.enabled=false \
  -Dspring.mail.username=aot@example.com \
  -Dspring.mail.password=aot-dummy \
  -Dlogging.file.name= \
  -jar SpringStarter-0.0.1-SNAPSHOT.jar || true; \
  test -s app.aot

RUN chown -R spring:spring /app
USER spring:spring

EXPOSE 8080

# Production launch: Java 25 Compact Object Headers + Leyden AOT Cache
ENTRYPOINT ["java", \
  "-Xmx384m", \
  "-XX:+UseCompactObjectHeaders", \
  "-XX:+UseSerialGC", \
  "-XX:AOTCache=app.aot", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "SpringStarter-0.0.1-SNAPSHOT.jar"]