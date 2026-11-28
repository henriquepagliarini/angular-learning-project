FROM eclipse-temurin:25-jdk

WORKDIR /app

COPY gradlew .
COPY gradle gradle
COPY build.gradle.kts settings.gradle.kts ./

RUN chmod +x gradlew

RUN ./gradlew dependencies --no-daemon

COPY . .

EXPOSE 8080

CMD ["sh", "-c", "./gradlew classes --continuous --quiet & ./gradlew bootRun"]