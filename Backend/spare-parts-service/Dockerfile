# Construction
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B clean package -DskipTests

# Exécution
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8086
ENTRYPOINT ["java", "-jar", "app.jar"]

# Exemple de lancement (MySQL de l'hôte, Eureka de l'hôte) :
# docker build -t spare-parts-service .
# docker run -p 8086:8086 \
#   -e SPRING_DATASOURCE_URL="jdbc:mysql://host.docker.internal:3306/spare_parts_db?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false" \
#   -e EUREKA_URL=http://host.docker.internal:8761/eureka \
#   spare-parts-service
