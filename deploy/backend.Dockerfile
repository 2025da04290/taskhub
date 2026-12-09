# Build context = repository root.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY common/pom.xml common/pom.xml
COPY service/pom.xml service/pom.xml
COPY app/pom.xml app/pom.xml
COPY common/src common/src
COPY service/src service/src
COPY app/src app/src
# Build only the runnable module and the modules it depends on.
RUN mvn -B -DskipTests -pl app -am package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 appuser
COPY --from=build /src/app/target/app.jar app.jar
USER appuser
EXPOSE 8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70 -XX:+ExitOnOutOfMemoryError"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
