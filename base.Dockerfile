FROM gradle:7.6.0-jdk11 as builder
COPY . .
RUN gradle bootJar \
    && cp build/libs/*.jar /app.jar
