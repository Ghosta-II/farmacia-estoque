# Etapa 1: compilação com JDK 25
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -ntp dependency:go-offline

COPY config/ config/
COPY src/ src/
RUN ./mvnw -B -ntp clean package -DskipTests

# Etapa 2: execução enxuta com JRE 25 e usuário não-root
FROM eclipse-temurin:25-jre
WORKDIR /app

ENV TZ=America/Sao_Paulo

RUN groupadd --system app && useradd --system --gid app app
COPY --from=build /app/target/backend-*.jar app.jar
RUN chown app:app app.jar

USER app
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
