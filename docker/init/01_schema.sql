DROP TABLE IF EXISTS prestamos CASCADE;
DROP TABLE IF EXISTS socios CASCADE;
DROP TABLE IF EXISTS usuarios CASCADE;
DROP TABLE IF EXISTS libros CASCADE;

CREATE TABLE libros (
    id SERIAL PRIMARY KEY,
    isbn VARCHAR(20) UNIQUE NOT NULL,
    titulo VARCHAR(255) NOT NULL,
    autor VARCHAR(255) NOT NULL,
    categoria VARCHAR(100),
    ejemplares_totales INT NOT NULL CHECK (ejemplares_totales > 0),
    ejemplares_disponibles INT NOT NULL CHECK (ejemplares_disponibles >= 0),
    precio_referencia NUMERIC(10,2),
    is_activo BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (ejemplares_disponibles <= ejemplares_totales)
);

CREATE TABLE usuarios (
    id SERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'ASISTENTE')),
    estado VARCHAR(20) DEFAULT 'ACTIVO' CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE socios (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    documento VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(255),
    telefono VARCHAR(50),
    estado VARCHAR(20) DEFAULT 'ACTIVO' CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE prestamos (
    id SERIAL PRIMARY KEY,
    libro_id INT NOT NULL,
    socio_id INT NOT NULL,
    fecha_prestamo DATE NOT NULL DEFAULT CURRENT_DATE,
    fecha_limite DATE NOT NULL,
    fecha_devolucion DATE,
    multa NUMERIC(10,2) DEFAULT 0,
    estado VARCHAR(20) NOT NULL CHECK (estado IN ('PRESTADO', 'DEVUELTO', 'VENCIDO')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_libro FOREIGN KEY (libro_id) REFERENCES libros(id) ON DELETE CASCADE,
    CONSTRAINT fk_socio FOREIGN KEY (socio_id) REFERENCES socios(id) ON DELETE CASCADE
);

CREATE INDEX idx_libros_categoria ON libros(categoria);
CREATE INDEX idx_libros_autor ON libros(autor);
CREATE INDEX idx_prestamos_estado ON prestamos(estado);
CREATE INDEX idx_prestamos_fecha_limite ON prestamos(fecha_limite);

INSERT INTO usuarios (username, password, role)
VALUES
('admin', 'admin123', 'ADMIN'),
('asistente1', '1234', 'ASISTENTE');

CREATE OR REPLACE FUNCTION calcular_multa(fecha_limite DATE, fecha_dev DATE)
RETURNS NUMERIC AS $$
DECLARE
    dias_retraso INT;
    multa_por_dia NUMERIC := 1500;
BEGIN
    IF fecha_dev IS NULL OR fecha_dev <= fecha_limite THEN
        RETURN 0;
    END IF;
    dias_retraso := fecha_dev - fecha_limite;
    RETURN dias_retraso * multa_por_dia;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION trigger_calcular_multa()
RETURNS TRIGGER AS $$
BEGIN
    NEW.multa := calcular_multa(NEW.fecha_limite, NEW.fecha_devolucion);
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_calcular_multa
BEFORE UPDATE ON prestamos
FOR EACH ROW
WHEN (NEW.fecha_devolucion IS NOT NULL)
EXECUTE FUNCTION trigger_calcular_multa();
