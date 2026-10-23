
FROM maven:3.9-eclipse-temurin-21

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

EXPOSE 10000

CMD ["sh", "-c", "mvn exec:java -Dexec.args=\"${PORT:-10000}\""]
