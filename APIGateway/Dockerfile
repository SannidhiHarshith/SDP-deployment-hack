FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2,sharing=locked sh -c '\
    printf "%s\n" \
      "<settings xmlns=\"http://maven.apache.org/SETTINGS/1.0.0\">" \
      "  <mirrors><mirror><id>google-central</id><name>Google Maven Central mirror</name>" \
      "  <url>https://maven-central.storage-download.googleapis.com/maven2/</url><mirrorOf>central</mirrorOf>" \
      "  </mirror></mirrors></settings>" > /tmp/maven-settings.xml; \
    for attempt in 1 2 3 4 5; do \
        mvn -s /tmp/maven-settings.xml -B -U -Dmaven.test.skip=true \
            -Dmaven.wagon.http.retryHandler.count=5 package && exit 0; \
        if [ "$attempt" -lt 5 ]; then sleep $((attempt * 10)); fi; \
    done; exit 1'

FROM eclipse-temurin:21-jre

WORKDIR /app
EXPOSE 9000
COPY --from=build /app/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
