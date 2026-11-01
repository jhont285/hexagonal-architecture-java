# syntax=docker/dockerfile:1

# --- Build: compile the boot jar and split it into layers ---
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /workspace

# Gradle wrapper and build scripts first, so dependency resolution is cached until they change
COPY gradlew settings.gradle build.gradle lombok.config ./
COPY gradle gradle
COPY config config
RUN --mount=type=cache,target=/root/.gradle ./gradlew dependencies --no-daemon -q > /dev/null

COPY src src
# Tests and static analysis run in CI (./gradlew check), not in the image build
RUN --mount=type=cache,target=/root/.gradle ./gradlew bootJar --no-daemon -q \
    && cp "$(find build/libs -name '*.jar' ! -name '*-plain.jar')" app.jar \
    && java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted

# --- Runtime: JRE only, non-root user ---
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

RUN groupadd --system spring && useradd --system --gid spring --no-create-home spring
USER spring:spring

# Least to most frequently changing layers, for better image layer caching
COPY --from=build /workspace/extracted/dependencies/ ./
COPY --from=build /workspace/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/extracted/application/ ./

ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"

EXPOSE 8080
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
