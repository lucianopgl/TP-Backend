# ========================
# Stage 1: Build
# ========================
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Copiar el POM del padre primero
COPY pom.xml ./parent-pom.xml

# Copiar archivos del módulo
COPY operaciones-service/pom.xml ./pom.xml
COPY operaciones-service/mvnw .
COPY operaciones-service/.mvn .mvn

# Ajustar relativePath en el POM del módulo
RUN sed -i 's|<relativePath>../pom.xml</relativePath>|<relativePath>./parent-pom.xml</relativePath>|g' pom.xml

# Descargar dependencias
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copiar código fuente
COPY operaciones-service/src ./src

# Compilar el proyecto
RUN ./mvnw clean package -DskipTests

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
EXPOSE 8083

# Ejecutar aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
