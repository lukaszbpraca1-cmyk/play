FROM openjdk:21-slim

WORKDIR /app

COPY /target/app*.jar /app/phishing-detection.jar

EXPOSE 8080 8080

CMD ["java", "-jar", "phishing-detection.jar"]