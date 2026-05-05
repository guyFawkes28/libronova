# LibroNova

Sistema Java SE (17+) para gestión de libros, usuarios, socios y préstamos con interfaz simple `JOptionPane`, arquitectura por capas, JDBC, validaciones, exportación CSV y pruebas JUnit 5.

## Requisitos previos
- Java 17+
- Maven 3.9+
- PostgreSQL

## Estructura
- `controller`: orquesta operaciones y logs tipo HTTP.
- `service`: reglas de negocio y transacciones.
- `dao`: contratos de persistencia.
- `dao.jdbc`: implementación JDBC (SELECT/INSERT/UPDATE).
- `model`: entidades de dominio.
- `config`: propiedades y conexión DB.
- `util`: logger y helpers de tabla.

## Configuración (Docker + PostgreSQL local)
1. Levantar base local:
```bash
docker compose up -d
```
2. El esquema se crea automáticamente desde:
- `docker/init/01_schema.sql`
3. `config.properties` ya viene apuntando a local:
- `db.url=jdbc:postgresql://localhost:5432/libronova`
- `db.user=libronova`
- `db.password=libronova123`

## Ejecución
1. Compilar:
```bash
mvn clean compile
```
2. Ejecutar:
```bash
mvn exec:java -Dexec.mainClass=com.libronova.AppMain
```

## Ejecución rápida (paso a paso)
```bash
cd /home/cohorte6/Desktop/libronova
docker compose up -d
mvn clean test
mvn exec:java -Dexec.mainClass=com.libronova.AppMain
```

## Usuarios por defecto y roles
- `admin_nuevo` / `admin2026` → `ADMIN`
- `asistente1` / `1234` → `ASISTENTE`

## Funcionalidades principales
### Gestión de Libros
- Registrar libro.
- Editar libro.
- Activar/Inactivar libro.
- Listar catálogo completo.
- Filtrar por autor y por categoría.
- Validar ISBN único y stock no negativo.

### Gestión de Usuarios y Autenticación
- Login por credenciales con rol (`ADMIN` / `ASISTENTE`).
- CRUD de usuarios (crear, listar, editar, eliminar).
- Decorador en `create` para defaults: `role=ASISTENTE`, `estado=ACTIVO`, `createdAt=now()`.

### Gestión de Socios
- CRUD de socios (crear, listar, editar, eliminar).
- Default de creación: `estado=ACTIVO`, `createdAt=now()`.

### Préstamos + Transacciones JDBC
- Préstamo: valida socio activo y stock disponible, inserta préstamo y descuenta stock en transacción.
- Devolución: calcula multa, actualiza préstamo y repone stock en transacción.
- Rollback ante error.

### Archivos, Configuración y Logs
- Lectura de parámetros desde `config.properties`.
- Exportación CSV: `libros_export.csv`, `prestamos_vencidos.csv`, `socios.csv`.
- Registro de actividad y errores en `app.log`.

## Pruebas
```bash
mvn test
```
Incluye:
- Validación ISBN único.
- Validación stock no negativo.
- Cálculo de multas.

## Exportaciones
- `libros_export.csv`
- `prestamos_vencidos.csv` 
- `socios.csv`

## Logs
- `app.log` para actividad y errores.



## Datos del Coder
- Nombre: Camilo Mitnick
- Clan: Hamilton
- Correo: ranubis76@gmail.com
- Documento: 1001250555
