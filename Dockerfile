# Etapa 1: construir con el JDK completo
FROM docker.io/library/eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x mvnw && ./mvnw -B package -DskipTests   # las pruebas ya corren en CI

# Etapa 2: ejecutar solo con el JRE
FROM docker.io/library/eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 1001 app                  # no ejecutar como root
COPY --from=build /app/target/*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
