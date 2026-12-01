# HotelSys – Hotel Brisas de Tela

Aplicación de escritorio Java 17 + Swing MDI + SQLite/JDBC + Jackson/HttpClient.

## Requisitos
- JDK 17
- Apache Maven 3.9+
- Conexión a Internet solo para actualizar el tipo de cambio y publicar el resumen REST.

## Ejecutar
1. Abrir esta carpeta como proyecto Maven en NetBeans.
2. Ejecutar `mvn clean test`.
3. Ejecutar `mvn exec:java`.
4. La base `hotelsys.db` se crea en el directorio de ejecución. El esquema y datos iniciales están en `database/hotelsys.sql`.

## Funcionalidades
Habitaciones, huéspedes, reservaciones, entrada/salida/cancelación, consumos y cobro, consultas, tipo de cambio USD/HNL y publicación JSONPlaceholder.
 
