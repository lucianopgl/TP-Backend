# TPI_Backend_G87
TPI backend grupo 87
🚛 Sistema de Gestión Logística (TPI Backend 2025)

Solución backend basada en arquitectura de microservicios para la gestión integral de transporte terrestre de contenedores. El sistema administra solicitudes de clientes, asignación de flota, cálculo de rutas y costos, integrando seguridad federada y geolocalización.

🏗️ Arquitectura del Sistema

El sistema está compuesto por microservicios independientes, orquestados mediante Docker Compose y comunicados a través de un API Gateway.

graph TD;
    Client[Cliente / Postman] -->|HTTP| Gateway[Gateway Service :8088];
    
    subgraph "Backend Ecosystem"
    Gateway -->|Enruta| Solicitudes[Solicitudes Service :8081];
    Gateway -->|Enruta| Flota[Flota Service :8084];
    Gateway -->|Enruta| Operaciones[Operaciones Service :8082];
    Gateway -->|Enruta| Clientes[Clientes Service :9090];
    Gateway -->|Enruta| Maps[Maps Adapter :8085];
    
    Solicitudes -.->|Token Relay| Flota;
    Solicitudes -.->|Token Relay| Operaciones;
    Solicitudes -.->|Token Relay| Maps;
    Clientes -.->|Token Relay| Solicitudes;
    end
    
    subgraph "Infrastructure"
    Keycloak[Keycloak IAM :8081];
    DB1[(Postgres Solicitudes)];
    DB2[(Postgres Flota)];
    DB3[(Postgres Operaciones)];
    DB4[(Postgres Clientes)];
    end

    Gateway -.->|Valida JWT| Keycloak;


Detalle de Servicios

Microservicio

Puerto Host

Descripción

Base de Datos

Gateway Service

8088

Punto de entrada único (API Gateway). Enruta el tráfico a los servicios internos.

N/A

Clientes Service

9090

Gestión de clientes, contenedores y creación de solicitudes (Token Relay).

clientes_db

Solicitudes Service

8087

"Cerebro" del sistema. Gestiona rutas, tramos y ciclo de vida del envío.

solicitudes_service_db

Flota Service

8082

Administración de camiones, conductores y tarifas.

flota_db

Operaciones Service

8083

Catálogos geográficos (Ciudades y Depósitos).

operaciones_db

Maps Adapter

8085

Adaptador para integración con APIs de Google Maps (Distance Matrix).

N/A

Keycloak

8081

Servidor de Identidad y Acceso (IAM). Proveedor OAuth2/OIDC.

keycloak

🚀 Guía de Instalación y Despliegue

Prerrequisitos

Docker Desktop (Windows) o Docker Engine (Linux).

Java 21 JDK (Opcional, para desarrollo local).

Python 3 (Para ejecutar scripts de prueba).

1. Clonar el Repositorio

git clone [https://github.com/TU_USUARIO/tpi-logistica.git](https://github.com/TU_USUARIO/tpi-logistica.git)
cd tpi-logistica


2. Compilación (Build)

Es necesario compilar los artefactos .jar antes de construir las imágenes Docker. El proyecto incluye Maven Wrapper.

# En la raíz del proyecto
./mvnw clean package -DskipTests  # Linux/Mac
.\mvnw.cmd clean package -DskipTests # Windows


3. Despliegue con Docker

El proyecto incluye configuración optimizada para entornos Windows (WSL2) y Linux, gestionando tiempos de espera y saltos de línea automáticamente.

# Levantar todo el ecosistema (con reconstrucción forzada)
docker compose up -d --build --force-recreate


⏳ Nota: El arranque inicial puede tardar unos minutos mientras Keycloak inicializa su base de datos y genera las claves RSA.

🔐 Configuración de Seguridad (Keycloak)

El sistema utiliza seguridad RBAC (Role-Based Access Control).
Credenciales de Administración: admin / admin123 (URL: http://localhost:8081)

Roles del Sistema

ADMIN: Acceso total y eliminación de registros.

OPERADOR: Gestión diaria (alta/modificación).

CLIENTE: Acceso limitado a sus propios recursos.

TRANSPORTISTA: Actualización de estados de tramos.

Importación Automática

Para configurar el Realm, Clientes y Usuarios de prueba automáticamente:

Ingresar a la consola de Keycloak.

Crear un Realm llamado tpi-backend.

Ir a Import y subir el archivo realm-export.json (provisto en la carpeta raíz).

Seleccionar "Import clients", "Import groups and roles".

🛠️ Scripts de Utilidad y Pruebas

El proyecto incluye herramientas en Python (compatibles con Windows/Linux) para facilitar el testing de la API segura.

1. Generar Datos de Demo

Crea archivos SQL con datos geográficos reales para pruebas de integración con Google Maps.

bash generate_demo_data.sh


2. Obtener Token JWT

Script interactivo que genera un Access Token válido y lo copia al portapapeles automáticamente.

python get_token.py
# Ingrese usuario (ej: admin01) y contraseña (ej: 123456)


3. Test de Integración (Smoke Test)

Ejecuta una batería de pruebas completa contra todos los microservicios, validando el flujo de negocio (Crear Cliente -> Crear Solicitud -> Asignar Ruta).

# Requiere un token válido como argumento
python test_endpoints.py TU_TOKEN_JWT


📚 Documentación de API

Cada microservicio expone su documentación OpenAPI (Swagger). Accesibles a través del navegador una vez levantado el entorno:

Gateway (Rutas): http://localhost:8088/actuator/gateway/routes

Clientes: http://localhost:9090/swagger-ui.html

Solicitudes: http://localhost:8087/swagger-ui.html

Flota: http://localhost:8082/swagger-ui.html

Operaciones: http://localhost:8083/swagger-ui.html

🧪 Colección Postman

Se incluye el archivo tpi-backend-endpoints.postman_collection.json en la raíz del proyecto.

Importar en Postman.

Auth Automatizada: Incluye scripts de pre-request para gestión de tokens.

Cobertura:

Creación de Ciudad y Depósito.

Alta de Cliente y Contenedor.

Alta de Camión y Tarifa.

Flujo completo de Solicitud (Creación -> Asignación Ruta -> Ejecución Tramo).

👥 Equipo de Desarrollo

TPI Backend G87

Facultad Regional Córdoba - Universidad Tecnológica Nacional
