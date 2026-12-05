-- Cafetería · Proyecto Final de Aplicaciones Web
-- ATENCIÓN: este script borra y vuelve a crear la base "cafeteria".
DROP DATABASE IF EXISTS cafeteria;
CREATE DATABASE cafeteria CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cafeteria;

CREATE TABLE usuarios (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    nombre              VARCHAR(100) NOT NULL,
    email               VARCHAR(100) NOT NULL UNIQUE,
    password            CHAR(32)     NOT NULL,                 -- MD5 en hexadecimal
    rol                 ENUM('ADMIN', 'CLIENTE') NOT NULL DEFAULT 'CLIENTE',
    telefono            CHAR(10)     NULL,
    fecha_nacimiento    DATE         NULL,
    preferencia_entrega ENUM('local', 'mesa') NULL,
    bebida_favorita     VARCHAR(60)  NULL,
    comentarios         VARCHAR(255) NULL
) ENGINE = InnoDB;

CREATE TABLE categorias (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(60)  NOT NULL UNIQUE,
    descripcion VARCHAR(255) NULL
) ENGINE = InnoDB;

CREATE TABLE productos (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100)  NOT NULL,
    descripcion  VARCHAR(255)  NULL,
    precio       DECIMAL(8, 2) NOT NULL CHECK (precio >= 0),
    imagen       VARCHAR(60)   NULL,                           -- nombre del archivo en la carpeta de subidas
    id_categoria INT           NOT NULL,
    disponible   BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria) REFERENCES categorias (id)
) ENGINE = InnoDB;

CREATE TABLE pedidos (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT            NOT NULL,
    fecha      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado     ENUM('PENDIENTE', 'PREPARANDO', 'LISTO', 'ENTREGADO', 'CANCELADO') NOT NULL DEFAULT 'PENDIENTE',
    total      DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_pedido_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios (id)
) ENGINE = InnoDB;

CREATE TABLE detalles_pedido (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido   INT            NOT NULL,
    id_producto INT            NOT NULL,
    cantidad    INT            NOT NULL CHECK (cantidad > 0),
    subtotal    DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_detalle_pedido   FOREIGN KEY (id_pedido)   REFERENCES pedidos (id) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto) REFERENCES productos (id)
) ENGINE = InnoDB;

-- Datos de prueba
-- Administrador: admin@cafeteria.mx / admin123      Cliente: cliente@cafeteria.mx / cliente123
INSERT INTO usuarios (nombre, email, password, rol, telefono, preferencia_entrega, bebida_favorita) VALUES
    ('Administrador', 'admin@cafeteria.mx',   MD5('admin123'),   'ADMIN',   NULL,         NULL,    NULL),
    ('Ana',           'cliente@cafeteria.mx', MD5('cliente123'), 'CLIENTE', '5512345678', 'local', 'Capuchino');

INSERT INTO categorias (nombre, descripcion) VALUES
    ('Bebidas calientes', 'Café y té servidos calientes'),
    ('Bebidas frías',     'Café frío, limonadas y frappés'),
    ('Postres',           'Pasteles, galletas y panes dulces');

INSERT INTO productos (nombre, descripcion, precio, id_categoria, disponible) VALUES
    ('Americano',          'Café negro de grano molido.',     35.00, 1, TRUE),
    ('Capuchino',          'Espresso con leche espumada.',    48.00, 1, TRUE),
    ('Té chai',            'Té negro con especias y leche.',  45.00, 1, TRUE),
    ('Frappé de moka',     'Café frío con chocolate.',        62.00, 2, TRUE),
    ('Limonada mineral',   'Limón natural con agua mineral.', 40.00, 2, TRUE),
    ('Rebanada de pastel', 'Chocolate o zanahoria.',          55.00, 3, TRUE),
    ('Galleta de avena',   'Con pasas y canela.',             25.00, 3, TRUE),
    ('Cheesecake',         'Temporada agotada.',              65.00, 3, FALSE);

INSERT INTO pedidos (id_usuario, estado, total) VALUES
    (2, 'PENDIENTE', 131.00),
    (2, 'ENTREGADO',  62.00),
    (2, 'CANCELADO',  40.00);
INSERT INTO detalles_pedido (id_pedido, id_producto, cantidad, subtotal) VALUES
    (1, 2, 2, 96.00),
    (1, 1, 1, 35.00),
    (2, 4, 1, 62.00),
    (3, 5, 1, 40.00);
