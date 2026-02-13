FROM gradle:8.7-jdk21

WORKDIR /workspace

COPY gradlew gradlew.bat settings.gradle build.gradle /workspace/
COPY gradle /workspace/gradle

RUN ./gradlew --no-daemon dependencies

COPY src /workspace/src

EXPOSE 8080

CMD ["./gradlew", "--no-daemon", "bootRun"]
