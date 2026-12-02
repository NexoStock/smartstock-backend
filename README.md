# SmartStock Backend (NexoStock)

API REST para el control de inventario de pequeños negocios: productos, ventas, compras, sensores, alertas de stock bajo y reportes.

**Versión:** 1.2.0

## Tecnologías

- Java 27 y Spring Boot 4.1.1
- MySQL 8
- Spring Security con JWT
- Swagger / OpenAPI
- Maven Wrapper, Docker y GitHub Actions

## Organización

El código está en `src/main/java/com/nexostock/backend`, separado por contextos:

| Carpeta | Responsabilidad |
|---|---|
| `iam` | Registro, inicio de sesión y recuperación de contraseña |
| `catalog` | Productos |
| `inventory` | Movimientos y ajustes de stock |
| `sales` | Ventas |
| `purchasing` | Proveedores y compras |
| `devices` | Sensores y sus lecturas |
| `alerts` | Alertas, canales y notificaciones |
| `analytics` | Panel, reportes y monitoreo de inventario |
| `shared` | Elementos comunes |

Los contextos usan las capas `interfaces`, `application`, `domain` e `infrastructure`.

## Ejecución local (Windows PowerShell)

Requisitos: JDK 27 y MySQL 8 en ejecución.

El archivo `.env.example` es una referencia de las variables disponibles. Defínelas en la terminal o en la configuración del IDE y no subas credenciales al repositorio.

```powershell
$env:SPRING_PROFILES_ACTIVE = "local"
$env:DATABASE_USER = "root"
$env:DATABASE_PASSWORD = "<tu clave local>"
.\mvnw.cmd spring-boot:run
```

- API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui/index.html`
- Salud: `http://localhost:8080/actuator/health`

El perfil local crea la base de datos si no existe y permite el frontend en `http://localhost:4200`.

## Autenticación

1. Registra una cuenta con `POST /api/auth/register` o inicia sesión con `POST /api/auth/login`.
2. Envía el token recibido en el encabezado `Authorization: Bearer <token>`.

Los sensores envían lecturas a `POST /api/device-readings/{codigo}` con el encabezado `X-Device-Key`. Hay ejemplos en `http/devices.http` y un simulador en `tools/DeviceSimulator.java`.

## Pruebas

Las pruebas de integración necesitan MySQL.

```powershell
$env:TEST_MYSQL_USER = "root"
$env:TEST_MYSQL_PASSWORD = "<tu clave local>"
$env:APP_NOTIFICATIONS_ENABLED = "false"
.\mvnw.cmd clean verify
```

GitHub Actions ejecuta `clean verify` y construye la imagen Docker en los cambios hacia `main` y `develop`.

## Perfil de producción

La imagen Docker usa el perfil `prod`. Requiere como mínimo `DATABASE_URL`, `DATABASE_PORT`, `DATABASE_NAME`, `DATABASE_USER`, `DATABASE_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`, `PUBLIC_API_URL` y `APP_FRONTEND_BASEURL`.

El perfil `prod` valida el esquema de la base de datos y no lo crea.

## Notificaciones

Están desactivadas por defecto. La configuración y las limitaciones se explican en [docs/notifications-delivery.md](docs/notifications-delivery.md).

## Despliegue en producción

El backend de SmartStock se encuentra desplegado en
Railway mediante Docker, utilizando Spring Boot y una
base de datos MySQL.

| Recurso | Enlace |
| --- | --- |
| Backend API REST | [API en producción](https://smartstock-backend-production-df40118a.up.railway.app) |
| Swagger UI | [Documentación y pruebas de la API](https://smartstock-backend-production-df40118a.up.railway.app/swagger-ui/index.html) |
| OpenAPI | [Especificación JSON](https://smartstock-backend-production-df40118a.up.railway.app/v3/api-docs) |

### Acceso a los Web Services

Swagger UI permite visualizar y ejecutar los endpoints
de la API REST sin necesidad de instalar el backend
localmente.

Los endpoints protegidos requieren autenticación
mediante JWT. Para obtener un token, se debe iniciar
sesión mediante POST /api/auth/login.

El acceso directo a la ruta raíz del backend puede
devolver 401 Unauthorized.

El panel administrativo de Railway y la base de datos
MySQL son privados por motivos de seguridad.
