# Maven 빌드 환경
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B -DskipTests package

#실행 환경
FROM eclipse-temurin:17-jre

WORKDIR /app

# Render 무료 인스턴스 메모리 최적화
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65.0 -XX:+UseSerialGC -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Seoul"

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]