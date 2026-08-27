CREATE DATABASE IF NOT EXISTS tp6_videojuegos;
USE tp6_videojuegos;

CREATE TABLE IF NOT EXISTS videojuegos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    genero VARCHAR(60) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    unidades_disponibles INT NOT NULL DEFAULT 0,
    nivel_reposicion INT NOT NULL DEFAULT 0,
    suspendido INT NOT NULL DEFAULT 1,
    CONSTRAINT chk_precio CHECK (precio > 0),
    CONSTRAINT chk_stock CHECK (unidades_disponibles >= 0),
    CONSTRAINT chk_suspendido CHECK (suspendido IN (0, 1))
);

CREATE TABLE IF NOT EXISTS ventas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATE NOT NULL,
    videojuego_id INT NOT NULL,
    cantidad INT NOT NULL,
    descuento DECIMAL(5,2) NOT NULL,
    total DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_venta_videojuego FOREIGN KEY (videojuego_id) REFERENCES videojuegos(id),
    CONSTRAINT chk_cantidad CHECK (cantidad > 0)
);

INSERT INTO videojuegos (nombre, genero, precio, unidades_disponibles, nivel_reposicion, suspendido)
SELECT 'Minecraft', 'Sandbox', 29.99, 15, 5, 1
WHERE NOT EXISTS (SELECT 1 FROM videojuegos WHERE nombre = 'Minecraft');
