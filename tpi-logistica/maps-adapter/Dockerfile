# ========================
# Stage 1: Build
# ========================
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Instalar Maven
RUN apk add --no-cache maven

# Copiar el POM del padre primero
COPY pom.xml ./parent-pom.xml

# Copiar archivos del módulo
COPY maps-adapter/pom.xml ./pom.xml

# Ajustar relativePath en el POM del módulo
RUN sed -i 's|<relativePath>../pom.xml</relativePath>|<relativePath>./parent-pom.xml</relativePath>|g' pom.xml

# Descargar dependencias
RUN mvn dependency:go-offline -B

# Copiar código fuente
COPY maps-adapter/src ./src

# Compilar el proyecto
RUN mvn clean package -DskipTests

# ========================
# Stage 2: Runtime
# ========================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Agregar curl para healthchecks
RUN apk add --no-cache curl

# Copiar JAR compilado desde builder
COPY --from=builder /app/target/*.jar app.jar

# Exponer puerto
EXPOSE 8085

# Ejecutar aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
