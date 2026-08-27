# TP6-GonzalezI - Sistema de Videojuegos

Proyecto Java 17 con Maven, JDBC, MySQL y arquitectura MVC.

## Preparación

1. Instalar Java 17, Maven y MySQL.
2. Ejecutar `database.sql` en MySQL.
3. Editar `src/main/resources/db.properties` con el usuario y la contraseña de MySQL.
4. Desde la carpeta del proyecto ejecutar:

```bash
mvn clean test
mvn exec:java
```

## Funcionalidades

- CRUD de videojuegos.
- Listado de disponibles y de los que necesitan reposición.
- CRUD completo de ventas; al actualizar o eliminar también se ajusta el stock.
- Descuentos de 0%, 5%, 10% y 15% según la cantidad.
- Validación de fecha, cantidad, suspensión y stock.
- Registro de venta y descuento de stock dentro de una transacción.
- Reporte de ventas del mes actual.

En la base, `suspendido=1` representa un videojuego disponible y `suspendido=0` uno no disponible, tal como indica la consigna.
