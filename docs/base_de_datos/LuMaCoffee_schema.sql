-- LuMa Coffee - Modelo de base de datos (SQLite: LuMaCoffee.db)
-- Proyecto final ISW211 Programación de Dispositivos Móviles (UPAEP)
-- Integrantes: Magali Ismerai Rodriguez Rodriguez - 3481988
--              Luis Domingo Solano Barrientos - 26270321
-- Fuente: app/src/main/java/com/luigi/lumacoffe/DBHelper.java

CREATE TABLE usuarios (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre   TEXT,
    correo   TEXT UNIQUE,
    password TEXT,
    puntos   INTEGER
);

CREATE TABLE productos (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre    TEXT,
    precio    REAL,
    categoria TEXT          -- 'bebida' o 'alimento'
);

CREATE TABLE carrito (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    producto TEXT,          -- descripción con personalización, ej. 'Latte (Grande, Avena, Frío)'
    precio   REAL,          -- precio final con extras
    cantidad INTEGER
);

CREATE TABLE compras (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id     INTEGER, -- referencia lógica a usuarios.id
    detalle        TEXT,
    total          REAL,
    puntos_ganados INTEGER,
    fecha          TEXT     -- formato dd/MM/yyyy HH:mm
);

-- Datos iniciales del menú
INSERT INTO productos (nombre, precio, categoria) VALUES
    ('Latte', 65.00, 'bebida'),
    ('Moka', 70.00, 'bebida'),
    ('Capuchino', 65.00, 'bebida'),
    ('Americano', 45.00, 'bebida'),
    ('Frappé Caramel', 80.00, 'bebida'),
    ('Croissant', 50.00, 'alimento'),
    ('Rol de Canela', 55.00, 'alimento');
