# Sikosis Gaming API

Backend local de cuatro microservicios Spring Boot, PostgreSQL 15 y Docker Compose.

## Requisitos

- Docker Desktop con Docker Compose
- Node.js 20+ para ejecutar el front local
- Java 21 solo si se ejecuta un microservicio fuera de Docker

## Primera puesta en marcha

1. Copia `.env.example` a `.env` y define contraseñas propias. El archivo `.env` está ignorado por Git.
2. Desde esta carpeta ejecuta `docker compose up --build -d`.
3. Revisa el estado con `docker compose ps` y los registros con `docker compose logs -f`.
4. Ejecuta el front en `http://localhost:5173` desde `Evaluacion-Semestral-Fullstack-2/sikosisGaming` con `npm install` y `npm run dev`.

PostgreSQL publica el puerto 5434 para no interferir con otros proyectos. Mantiene cuatro bases aisladas: `usuarios_db`, `productos_db`, `ordenes_db` y `contacto_db`. El volumen `pgdata` conserva los datos entre reinicios. `docker compose down` detiene el stack sin borrar el volumen; `docker compose down -v` sí borra la base completa. `POSTGRES_USER` se reserva para administración. Cada aplicación se conecta con su propio usuario (`usuarios_app`, `productos_app`, `ordenes_app` y `contacto_app`), dueño de su base. `postgres-provisioner` aplica permisos idempotentes también cuando ya existe `pgdata`; conserva las cuatro claves nuevas de servicio en `.env`.

## Swagger UI

| Servicio | Puerto local | Swagger UI |
|---|---:|---|
| Productos | 8085 | http://localhost:8085/swagger-ui.html |
| Usuarios y autenticación | 8086 | http://localhost:8086/swagger-ui.html |
| Órdenes | 8087 | http://localhost:8087/swagger-ui.html |
| Contacto | 8088 | http://localhost:8088/swagger-ui.html |

En Usuarios, usa `POST /api/auth/login` con `{ "correo": "...", "password": "..." }`. Copia el token de la respuesta y pégalo en **Authorize** sin escribir el prefijo `Bearer`; Swagger lo añade. El registro público crea siempre una cuenta `ROLE_CLIENTE`.

Con un JWT vigente se puede renovar la sesión con `POST /api/auth/refresh`, enviando el token en `Authorization: Bearer <token>`. Un token ausente, inválido o vencido no permite renovar la sesión.

`ADMIN_INITIAL_EMAIL` y `ADMIN_INITIAL_PASSWORD` crean el administrador local al iniciar por primera vez; `SELLER_INITIAL_EMAIL` y `SELLER_INITIAL_PASSWORD` crean el vendedor. Las contraseñas se almacenan con BCrypt. Cambiar `.env` después de haber creado esos usuarios no cambia las claves almacenadas; usa la operación de cambio de credenciales o recrea la base solo si aceptas borrar todos sus datos.

## Permisos principales

- Catálogo de productos y seguimiento de pedidos: lectura pública.
- Crear o editar productos: `ROLE_ADMIN` o `ROLE_VENDEDOR`; eliminar: `ROLE_ADMIN`.
- Registro e inicio de sesión: públicos. Administración de usuarios: `ROLE_ADMIN`.
- Crear pedido: `ROLE_CLIENTE`, `ROLE_VENDEDOR` o `ROLE_ADMIN`; historial propio: cliente autenticado; listado global y cambios: personal autorizado.
- Enviar contacto: público; leer o administrar mensajes: `ROLE_ADMIN` o `ROLE_VENDEDOR`.

JWT stateless de 24 horas y una clave común para validar tokens en los cuatro servicios. Mantén `JWT_SECRET` aleatoria y privada; no publiques `.env`.

## Pruebas y cobertura

Cada microservicio tiene pruebas unitarias y de integración. Desde la carpeta de un servicio ejecuta `mvn verify`; las pruebas de integración levantan un PostgreSQL desechable con Testcontainers y no usan el volumen `pgdata` del stack principal. Requiere Docker Desktop activo. JaCoCo escribe el reporte HTML en `target/site/jacoco/index.html` y el XML en `target/site/jacoco/jacoco.xml`.

## Prueba web con servicios reales

Para comprobar el recorrido desde el navegador hasta PostgreSQL sin tocar los datos persistentes, usa el stack temporal:

1. Desde esta carpeta ejecuta `docker compose -p sikosis-test -f docker-compose.test.yml up --build -d`.
2. Comprueba que los cuatro servicios respondan en Swagger: puertos 18085 a 18088.
3. Desde `sikosisGaming`, ejecuta `npm run test:integration`. Playwright usa Vite en el puerto 4178 y agrega capturas de los recorridos al reporte HTML.
4. Al terminar, desde esta carpeta ejecuta `docker compose -p sikosis-test -f docker-compose.test.yml down --remove-orphans`.

El PostgreSQL de este perfil usa `tmpfs` y publica el puerto 15434; no declara volumen persistente. Los puertos, contraseñas y credenciales de administrador de prueba son exclusivos del perfil temporal. El stack principal y su volumen `sikosis-integration_pgdata` no se modifican.

`POST /api/auth/refresh` renueva el token vigente mientras la cuenta siga activa. La interfaz guarda el JWT en `sessionStorage`, lo renueva al iniciar y se limpia al cerrar sesión o la pestaña.
