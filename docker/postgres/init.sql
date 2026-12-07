-- Crea las cuatro bases lógicas antes de que arranquen los microservicios.
SELECT 'CREATE DATABASE usuarios_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'usuarios_db')\gexec
SELECT 'CREATE DATABASE productos_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'productos_db')\gexec
SELECT 'CREATE DATABASE ordenes_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'ordenes_db')\gexec
SELECT 'CREATE DATABASE contacto_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'contacto_db')\gexec
