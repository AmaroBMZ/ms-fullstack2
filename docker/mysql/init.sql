CREATE DATABASE IF NOT EXISTS productos_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS usuarios_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS ordenes_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS contacto_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT ALL PRIVILEGES ON productos_db.* TO 'app'@'%';
GRANT ALL PRIVILEGES ON usuarios_db.* TO 'app'@'%';
GRANT ALL PRIVILEGES ON ordenes_db.* TO 'app'@'%';
GRANT ALL PRIVILEGES ON contacto_db.* TO 'app'@'%';
