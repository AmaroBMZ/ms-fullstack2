# API de productos

Backend organizado en cuatro microservicios Spring Boot, con persistencia PostgreSQL 15 Alpine y despliegue local mediante Docker Compose. Los servicios siguen el patrón del ejemplo del curso (controlador, servicio, repositorio JPA y entidad) y exponen rutas versionadas `/api/v1/`.

## Requisitos

- Docker Desktop con Docker Compose
- Java 21 y Maven solo si se ejecutan servicios fuera de Docker

## Inicio

Antes del primer inicio, copia `.env.example` a `.env` y reemplaza `JWT_SECRET` por una clave aleatoria Base64 de al menos 32 bytes. Puedes generarla con `openssl rand -base64 32`. No subas `.env` a Git ni compartas su contenido. Luego ejecuta `docker compose up --build`. La primera compilación descarga dependencias e imágenes. Para detener: `docker compose down`. Los datos se conservan en el volumen `pgdata`; no ejecutes `docker compose down -v` si quieres conservarlos.

| Servicio | Puerto | Swagger UI | Base de datos |
|---|---:|---|---|
| Productos | 8081 | http://localhost:8081/swagger-ui.html | productos_db |
| Usuarios | 8082 | http://localhost:8082/swagger-ui.html | usuarios_db |
| Órdenes y seguimiento | 8083 | http://localhost:8083/swagger-ui.html | ordenes_db |
| Contacto | 8084 | http://localhost:8084/swagger-ui.html | contacto_db |
| PostgreSQL | 5433 (host) | — | cuatro bases de datos |

El servicio de productos también se publica en `http://localhost:4040` para ser compatible con el demo actualizado de React. Allí están disponibles `GET /api/productos` y `GET /api/productos/{id}` (además de las rutas versionadas `/api/v1/productos`). El JSON de producto incluye `urlImagen` y `altImagen`.

El servicio de usuarios guarda el campo `tipo` con uno de estos valores: `CLIENTE`, `VENDEDOR` o `ADMINISTRADOR`. El inicio de sesión `POST /api/v1/usuarios/login` verifica la contraseña y devuelve un JWT firmado HS256, válido por 30 minutos, junto al perfil público del usuario. Los cuatro servicios validan la firma, vigencia y emisor del token con la misma `JWT_SECRET`; la contraseña y su hash nunca se incluyen en la respuesta. El registro público siempre crea usuarios `CLIENTE`; crear usuarios con roles privilegiados requiere autorización de administrador.

### Acceso por rol

| Recurso | Acceso |
|---|---|
| Catálogo de productos (GET) | Público |
| Crear o modificar productos | `VENDEDOR` o `ADMINISTRADOR` |
| Registro de cliente e inicio de sesión | Público |
| Consultar y administrar usuarios | `ADMINISTRADOR`; cada usuario puede actualizar su propio perfil y credenciales en `/api/v1/usuarios/me` |
| Crear una encomienda | `CLIENTE` |
| Consultar seguimiento por código | Token válido |
| Listar o modificar encomiendas | `VENDEDOR` o `ADMINISTRADOR` |
| Eliminar encomiendas | `ADMINISTRADOR` |
| Enviar un mensaje de contacto | Público |
| Consultar o administrar mensajes | `ADMINISTRADOR` |
| Swagger y OpenAPI | Público |

En Swagger, autentica las operaciones protegidas con `Authorization: Bearer <accessToken>`. La tienda web debe guardar el token recibido al iniciar sesión y enviarlo en sus peticiones protegidas.

## Rutas principales

- `GET/POST /api/v1/productos`, `GET/PUT/DELETE /api/v1/productos/{id}`
- `GET/POST /api/v1/usuarios`, `GET/PUT/DELETE /api/v1/usuarios/{id}`
- `GET/POST /api/v1/mensajes`, `GET/PUT/DELETE /api/v1/mensajes/{id}`
- `GET/POST /api/v1/encomiendas`, `GET/PUT/DELETE /api/v1/encomiendas/id/{id}`
- Consultar seguimiento con `GET /api/v1/encomienda/{codigo}`, `GET /api/v1/encomiendas/{codigo}` o `GET /api/v1/encomiendas/seguimiento/{codigo}`; actualizarlo con `PUT` en esas rutas. El CRUD por ID usa `/api/v1/encomiendas/id/{id}`.

Al crear una encomienda, la API genera y devuelve un código único de seguimiento. Los estados permitidos son `EN_RECEPCION`, `EN_DESPACHO`, `EN_TRANSITO` y `ENTREGADO`. Los endpoints aceptan JSON; los campos obligatorios y formatos de correo se validan en el backend. CORS permite los orígenes locales `localhost:5173` y `localhost:3000`.

### Ejemplos

Crear producto:

```json
{"nombre":"Teclado mecánico","categoria":"Accesorios","descripcion":"Teclado USB retroiluminado","precio":25990,"stock":12,"urlImagen":"https://ejemplo.cl/teclado.jpg"}
```

Crear encomienda/orden:

```json
{"nombreCliente":"Ana Pérez","correoCliente":"ana@ejemplo.cl","direccionEnvio":"Av. Central 123, Santiago","detallePedido":"Teclado mecánico x1","total":25990}
```

La respuesta incluye `codigoSeguimiento` y comienza en `EN_RECEPCION`. Para avanzar el estado, enviar por ejemplo `PUT /api/v1/encomienda/DINO-AB12CD34` con `{"estado":"EN_TRANSITO"}`. Al conectar el frontend, usar la URL local del servicio correspondiente y enviar/recibir JSON.

## Configuración

Las credenciales locales se parametrizan con `POSTGRES_USER` y `POSTGRES_PASSWORD`; los valores de desarrollo por defecto están definidos en `docker-compose.yml`. Cámbialos antes de publicar el sistema. Cada servicio lee la conexión desde `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD`. Dentro de Docker, los servicios usan `postgres-db:5432`; desde Windows, las aplicaciones iniciadas fuera de Docker usan `127.0.0.1:5433`.
