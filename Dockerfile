FROM gradle:7.6.0-jdk11 as builder
COPY . .
RUN gradle bootJar && cp build/libs/*.jar /app.jar

FROM openjdk:11
COPY --from=builder /app.jar /app.jar

ENV TZ=Asia/Seoul

EXPOSE 5005
EXPOSE 10000
ENTRYPOINT ["java","-jar","-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005", "-Duser.timezone=Asia/Seoul", "app.jar"]