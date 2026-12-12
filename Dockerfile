# Imagem do back-end para o Render.
# 1º estágio: compila o projeto com Maven e Java 25.
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

# 2º estágio: só o Java para rodar o .jar gerado.
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Pasta dos PDFs enviados (no plano grátis do Render ela é apagada quando o serviço reinicia).
RUN mkdir -p /app/arquivos
# Memória limitada para caber nos 512 MB do plano grátis.
ENV JAVA_OPTS="-Xmx350m -XX:+UseSerialGC -XX:TieredStopAtLevel=1"
EXPOSE 8080
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
