#!/bin/sh
set -eu

# Asigna una cuenta PostgreSQL con privilegios mínimos a cada microservicio.

: "${POSTGRES_USER:?Falta POSTGRES_USER}"
: "${POSTGRES_PASSWORD:?Falta POSTGRES_PASSWORD}"
: "${USUARIOS_DB_PASSWORD:?Falta USUARIOS_DB_PASSWORD}"
: "${PRODUCTOS_DB_PASSWORD:?Falta PRODUCTOS_DB_PASSWORD}"
: "${ORDENES_DB_PASSWORD:?Falta ORDENES_DB_PASSWORD}"
: "${CONTACTO_DB_PASSWORD:?Falta CONTACTO_DB_PASSWORD}"
export PGPASSWORD="$POSTGRES_PASSWORD"

# Ejecuta en orden la creación de roles, el cambio de propietarios y los permisos de esquema.
psql --host postgres-db --port 5432 --username "$POSTGRES_USER" --dbname postgres \
  --set=ON_ERROR_STOP=1 \
  --set=bootstrap_user="$POSTGRES_USER" \
  --set=usuarios_password="$USUARIOS_DB_PASSWORD" \
  --set=productos_password="$PRODUCTOS_DB_PASSWORD" \
  --set=ordenes_password="$ORDENES_DB_PASSWORD" \
  --set=contacto_password="$CONTACTO_DB_PASSWORD" <<'SQL'
SELECT format('CREATE ROLE usuarios_app LOGIN PASSWORD %L', :'usuarios_password')
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'usuarios_app')
\gexec
ALTER ROLE usuarios_app LOGIN PASSWORD :'usuarios_password' NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS;
SELECT format('CREATE ROLE productos_app LOGIN PASSWORD %L', :'productos_password')
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'productos_app')
\gexec
ALTER ROLE productos_app LOGIN PASSWORD :'productos_password' NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS;
SELECT format('CREATE ROLE ordenes_app LOGIN PASSWORD %L', :'ordenes_password')
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'ordenes_app')
\gexec
ALTER ROLE ordenes_app LOGIN PASSWORD :'ordenes_password' NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS;
SELECT format('CREATE ROLE contacto_app LOGIN PASSWORD %L', :'contacto_password')
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'contacto_app')
\gexec
ALTER ROLE contacto_app LOGIN PASSWORD :'contacto_password' NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS;

ALTER DATABASE usuarios_db OWNER TO usuarios_app;
GRANT CONNECT ON DATABASE usuarios_db TO usuarios_app;
\connect usuarios_db
SELECT format('ALTER %s %I.%I OWNER TO %I',
  CASE c.relkind WHEN 'S' THEN 'SEQUENCE' WHEN 'v' THEN 'VIEW'
    WHEN 'm' THEN 'MATERIALIZED VIEW' WHEN 'f' THEN 'FOREIGN TABLE'
    ELSE 'TABLE' END,
  n.nspname, c.relname, 'usuarios_app')
FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE c.relowner = (SELECT oid FROM pg_roles WHERE rolname = :'bootstrap_user')
  AND c.relkind IN ('r', 'p', 'v', 'm', 'f')
  AND n.nspname NOT IN ('pg_catalog', 'information_schema')
\gexec
SELECT format('ALTER SEQUENCE %I.%I OWNER TO %I', n.nspname, c.relname, 'usuarios_app')
FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE c.relkind = 'S' AND c.relowner = (SELECT oid FROM pg_roles WHERE rolname = :'bootstrap_user')
  AND n.nspname NOT IN ('pg_catalog', 'information_schema')
\gexec
ALTER SCHEMA public OWNER TO usuarios_app;
GRANT ALL PRIVILEGES ON SCHEMA public TO usuarios_app;

\connect postgres
ALTER DATABASE productos_db OWNER TO productos_app;
GRANT CONNECT ON DATABASE productos_db TO productos_app;
\connect productos_db
SELECT format('ALTER %s %I.%I OWNER TO %I',
  CASE c.relkind WHEN 'S' THEN 'SEQUENCE' WHEN 'v' THEN 'VIEW'
    WHEN 'm' THEN 'MATERIALIZED VIEW' WHEN 'f' THEN 'FOREIGN TABLE'
    ELSE 'TABLE' END,
  n.nspname, c.relname, 'productos_app')
FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE c.relowner = (SELECT oid FROM pg_roles WHERE rolname = :'bootstrap_user')
  AND c.relkind IN ('r', 'p', 'v', 'm', 'f')
  AND n.nspname NOT IN ('pg_catalog', 'information_schema')
\gexec
SELECT format('ALTER SEQUENCE %I.%I OWNER TO %I', n.nspname, c.relname, 'productos_app')
FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE c.relkind = 'S' AND c.relowner = (SELECT oid FROM pg_roles WHERE rolname = :'bootstrap_user')
  AND n.nspname NOT IN ('pg_catalog', 'information_schema')
\gexec
ALTER SCHEMA public OWNER TO productos_app;
GRANT ALL PRIVILEGES ON SCHEMA public TO productos_app;

\connect postgres
ALTER DATABASE ordenes_db OWNER TO ordenes_app;
GRANT CONNECT ON DATABASE ordenes_db TO ordenes_app;
\connect ordenes_db
SELECT format('ALTER %s %I.%I OWNER TO %I',
  CASE c.relkind WHEN 'S' THEN 'SEQUENCE' WHEN 'v' THEN 'VIEW'
    WHEN 'm' THEN 'MATERIALIZED VIEW' WHEN 'f' THEN 'FOREIGN TABLE'
    ELSE 'TABLE' END,
  n.nspname, c.relname, 'ordenes_app')
FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE c.relowner = (SELECT oid FROM pg_roles WHERE rolname = :'bootstrap_user')
  AND c.relkind IN ('r', 'p', 'v', 'm', 'f')
  AND n.nspname NOT IN ('pg_catalog', 'information_schema')
\gexec
SELECT format('ALTER SEQUENCE %I.%I OWNER TO %I', n.nspname, c.relname, 'ordenes_app')
FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE c.relkind = 'S' AND c.relowner = (SELECT oid FROM pg_roles WHERE rolname = :'bootstrap_user')
  AND n.nspname NOT IN ('pg_catalog', 'information_schema')
\gexec
ALTER SCHEMA public OWNER TO ordenes_app;
GRANT ALL PRIVILEGES ON SCHEMA public TO ordenes_app;

\connect postgres
ALTER DATABASE contacto_db OWNER TO contacto_app;
GRANT CONNECT ON DATABASE contacto_db TO contacto_app;
\connect contacto_db
SELECT format('ALTER %s %I.%I OWNER TO %I',
  CASE c.relkind WHEN 'S' THEN 'SEQUENCE' WHEN 'v' THEN 'VIEW'
    WHEN 'm' THEN 'MATERIALIZED VIEW' WHEN 'f' THEN 'FOREIGN TABLE'
    ELSE 'TABLE' END,
  n.nspname, c.relname, 'contacto_app')
FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE c.relowner = (SELECT oid FROM pg_roles WHERE rolname = :'bootstrap_user')
  AND c.relkind IN ('r', 'p', 'v', 'm', 'f')
  AND n.nspname NOT IN ('pg_catalog', 'information_schema')
\gexec
SELECT format('ALTER SEQUENCE %I.%I OWNER TO %I', n.nspname, c.relname, 'contacto_app')
FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE c.relkind = 'S' AND c.relowner = (SELECT oid FROM pg_roles WHERE rolname = :'bootstrap_user')
  AND n.nspname NOT IN ('pg_catalog', 'information_schema')
\gexec
ALTER SCHEMA public OWNER TO contacto_app;
GRANT ALL PRIVILEGES ON SCHEMA public TO contacto_app;
SQL
