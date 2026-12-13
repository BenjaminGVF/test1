-- =========================================================
-- Dulce Encargo - Pastelería a pedido
-- Script de creación de la base de datos (MySQL 8)
-- =========================================================

CREATE DATABASE IF NOT EXISTS dulce_encargo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dulce_encargo;

-- Se borra primero "pedido" porque depende de "cliente" (clave foránea)
DROP TABLE IF EXISTS pedido;
DROP TABLE IF EXISTS cliente;

-- ---------------------------------------------------------
-- Tabla cliente (entidad relacionada)
-- ---------------------------------------------------------
CREATE TABLE cliente (
    rut       VARCHAR(10) NOT NULL,   -- sin puntos, ej: 12345678-5
    nombre    VARCHAR(80) NOT NULL,
    telefono  VARCHAR(12) NOT NULL,   -- ej: +56912345678
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    -- En LIKE: % = cualquier cantidad de caracteres, _ = exactamente un carácter.
    -- El RUT termina en guion + un carácter (el dígito verificador).
    CONSTRAINT chk_cliente_rut CHECK (rut LIKE '%-_'),
    -- +569 seguido de exactamente 8 caracteres (8 guiones bajos).
    CONSTRAINT chk_cliente_telefono CHECK (telefono LIKE '+569________')
);

-- ---------------------------------------------------------
-- Tabla pedido (elemento principal)
-- Los tres tipos se guardan en la misma tabla. Las columnas
-- propias de cada tipo quedan en NULL cuando no corresponden.
-- ---------------------------------------------------------
CREATE TABLE pedido (
    codigo        CHAR(8)      NOT NULL,   -- ej: PED-0001
    tipo          VARCHAR(20)  NOT NULL,
    descripcion   VARCHAR(100) NOT NULL,
    sabor         VARCHAR(20)  NOT NULL,
    tipo_entrega  VARCHAR(25)  NOT NULL,
    estado        VARCHAR(20)  NOT NULL DEFAULT 'Recibido',
    rut_cliente   VARCHAR(10)  NOT NULL,

    -- Datos propios de Torta
    porciones     INT          NULL,
    cobertura     VARCHAR(10)  NULL,

    -- Datos propios de Cupcakes
    unidades                  INT     NULL,
    decoracion_personalizada  BOOLEAN NULL,

    -- Datos propios de Galletas Decoradas
    docenas       INT          NULL,
    empaque       VARCHAR(20)  NULL,

    CONSTRAINT pk_pedido PRIMARY KEY (codigo),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),

    -- Formato del identificador (C5): PED- seguido de exactamente 4 caracteres.
    -- Que esos 4 sean dígitos lo revisa Java antes de guardar.
    CONSTRAINT chk_pedido_codigo CHECK (codigo LIKE 'PED-____'),

    -- Listas cerradas (C6 y C7)
    CONSTRAINT chk_pedido_tipo    CHECK (tipo IN ('Torta', 'Cupcakes', 'Galletas Decoradas')),
    CONSTRAINT chk_pedido_sabor   CHECK (sabor IN ('Chocolate', 'Vainilla', 'Frutilla', 'Manjar')),
    CONSTRAINT chk_pedido_entrega CHECK (tipo_entrega IN ('Retiro en local', 'Despacho a domicilio')),
    CONSTRAINT chk_pedido_estado  CHECK (estado IN ('Recibido', 'En preparación', 'Listo', 'Entregado')),
    CONSTRAINT chk_pedido_cobertura CHECK (cobertura IN ('Crema', 'Fondant')),
    CONSTRAINT chk_pedido_empaque   CHECK (empaque IN ('Bolsa', 'Caja de regalo')),

    -- Rangos (C7). Un valor NULL no rompe un CHECK.
    CONSTRAINT chk_pedido_porciones CHECK (porciones BETWEEN 10 AND 60),
    CONSTRAINT chk_pedido_unidades  CHECK (unidades BETWEEN 6 AND 48),
    CONSTRAINT chk_pedido_docenas   CHECK (docenas BETWEEN 1 AND 10),

    -- Cada tipo debe tener completos sus datos propios
    CONSTRAINT chk_pedido_datos_tipo CHECK (
        (tipo = 'Torta' AND porciones IS NOT NULL AND cobertura IS NOT NULL)
        OR (tipo = 'Cupcakes' AND unidades IS NOT NULL AND decoracion_personalizada IS NOT NULL)
        OR (tipo = 'Galletas Decoradas' AND docenas IS NOT NULL AND empaque IS NOT NULL)
    )
);

-- ---------------------------------------------------------
-- Datos de prueba (ficticios)
-- Respetan R2: máximo 3 pedidos por cliente
-- ---------------------------------------------------------
INSERT INTO cliente (rut, nombre, telefono) VALUES
('12345678-5', 'Camila Rojas', '+56911112222'),
('15432876-9', 'Diego Fuentes', '+56922223333'),
('9876543-3', 'Valentina Soto', '+56933334444'),
('76111222-8', 'Eventos Alerce SpA', '+56944445555');

INSERT INTO pedido (codigo, tipo, descripcion, sabor, tipo_entrega, estado, rut_cliente,
                    porciones, cobertura, unidades, decoracion_personalizada, docenas, empaque) VALUES
('PED-0001', 'Torta', 'Torta cumpleaños 30 años', 'Chocolate', 'Retiro en local', 'Recibido', '12345678-5',
 20, 'Crema', NULL, NULL, NULL, NULL),
('PED-0002', 'Cupcakes', 'Cupcakes baby shower', 'Vainilla', 'Despacho a domicilio', 'En preparación', '12345678-5',
 NULL, NULL, 12, TRUE, NULL, NULL),
('PED-0003', 'Galletas Decoradas', 'Galletas para matrimonio', 'Manjar', 'Despacho a domicilio', 'Listo', '15432876-9',
 NULL, NULL, NULL, NULL, 4, 'Caja de regalo'),
('PED-0004', 'Torta', 'Torta aniversario empresa', 'Frutilla', 'Despacho a domicilio', 'Recibido', '76111222-8',
 40, 'Fondant', NULL, NULL, NULL, NULL),
('PED-0005', 'Cupcakes', 'Cupcakes día del trabajador', 'Chocolate', 'Retiro en local', 'Entregado', '76111222-8',
 NULL, NULL, 24, FALSE, NULL, NULL),
('PED-0006', 'Galletas Decoradas', 'Galletas cumpleaños infantil', 'Vainilla', 'Retiro en local', 'Recibido', '9876543-3',
 NULL, NULL, NULL, NULL, 2, 'Bolsa');
