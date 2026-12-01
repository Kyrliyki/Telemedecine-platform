# syntax=docker/dockerfile:1.29

FROM gradle:9.8.0-jdk25 AS build

WORKDIR /workspace
ENV GRADLE_USER_HOME=/gradle-cache

COPY gradle ./gradle
COPY build-logic ./build-logic

COPY services/api-gateway/settings.gradle.kts \
     services/api-gateway/build.gradle.kts \
     services/api-gateway/gradle.properties \
     ./services/api-gateway/

COPY services/api-gateway/src/main ./services/api-gateway/src/main


RUN --mount=type=cache,target=/gradle-cache,sharing=locked \
    gradle -p services/api-gateway bootJar \
      --no-daemon --console=plain --build-cache 

RUN java -Djarmode=tools \
      -jar services/api-gateway/build/libs/*.jar \
      extract --layers --destination /workspace/layers

FROM eclipse-temurin:25-jre-alpine

RUN addgroup -g 1000 -S app \
    && adduser -u 999 -S -D -H -G app -h /app -s /bin/sh app \
    && mkdir -p /app \
    && chown -R app:app /app

WORKDIR /app

COPY --from=build --chown=app:app /workspace/layers/dependencies/ ./
COPY --from=build --chown=app:app /workspace/layers/spring-boot-loader/ ./
COPY --from=build --chown=app:app /workspace/layers/snapshot-dependencies/ ./
COPY --from=build --chown=app:app /workspace/layers/application/*.jar /app/app.jar

USER app

HEALTHCHECK --interval=15s --timeout=5s --start-period=90s --retries=10 \
    CMD wget -q -O /dev/null "http://127.0.0.1:${MANAGEMENT_PORT:-8091}/actuator/health/readiness" || exit 1

ENTRYPOINT ["java", \
    "-XX:MaxRAMPercentage=60", \
    "-XX:InitialRAMPercentage=20", \
    "-XX:MaxMetaspaceSize=192m", \
    "-XX:ReservedCodeCacheSize=64m", \
    "-XX:MaxDirectMemorySize=128m", \
    "-Dreactor.netty.ioWorkerCount=2", \
    "-Dreactor.netty.ioSelectCount=1", \
    "-XX:+UseSerialGC", \
    "-XX:ActiveProcessorCount=2", \
    "-XX:+ExitOnOutOfMemoryError", \
    "-jar", "/app/app.jar"]
