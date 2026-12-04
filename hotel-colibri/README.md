# Hotel Colibrí — Proyecto final SOA

Proyecto reorganizado a partir del ZIP del Avance 2. **Se requiere ejecutar pruebas de integración en el equipo de entrega; este paquete no ha sido compilado aquí con Maven ni probado con MySQL.**

## Requisitos
- Windows con Python 3.11, Java 21, Maven 3.9+, MySQL 8+ y Postman.
- Puertos 8001, 8002 y 8080 libres.
- Credenciales MySQL mediante variables de entorno; no incluirlas en Git.

## Estructura
- `soap/`: proveedores `divisas_service.py` (8001), `pagos_service.py` (8002) y pruebas de divisas.
- `api/`: API REST Spring Boot 3.4, JPA/MySQL, interfaces SOAP generadas con `wsimport` desde WSDL locales.
- `api/src/main/java/mx/hotelcolibri/domain`: entidades y enumeraciones.
- `.../repository`: acceso JPA.
- `.../soap`: clientes SOAP generados por Maven + adaptadores.
- `.../web`: endpoints REST y manejo de errores.
- `docs/`: colección Postman y documentación; `docs/avance1` conserva historial.

## Arranque en CMD (tres terminales)
Desde la raíz:
```bat
py -3.11 -m venv .venv
.venv\Scripts\activate
python -m pip install -r soap\requirements.txt
python soap\divisas_service.py
```
En otra terminal, misma raíz:
```bat
.venv\Scripts\activate
python soap\pagos_service.py
```
Crear una base en MySQL:
```sql
CREATE DATABASE IF NOT EXISTS hotel_colibri CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
En una tercera terminal (modifica la contraseña de ejemplo por la tuya):
```bat
set DB_USER=root
set DB_PASSWORD=TU_CONTRASENA
cd api
mvn clean generate-sources
mvn spring-boot:run
```
Si `mvn` no se reconoce, instala Maven y comprueba `mvn -version` antes de seguir. No necesitas agregar manualmente las clases generadas por `wsimport`.

## Pruebas
- `http://localhost:8001/?wsdl` (divisas)
- `http://localhost:8002/?wsdl` (pagos)
- `http://localhost:8080/api/v1/habitaciones` (habitaciones)
- `http://localhost:8080/swagger-ui/index.html` (OpenAPI)
- Importa `docs/hotel-colibri.postman_collection.json` en Postman.
- Ejecuta la colección **en orden y sobre base vacía** (no en paralelo), sin ejecutar dos veces los casos de creación.
- En el caso 18 detén **únicamente** `divisas_service.py` con Ctrl+C; espera el error 503 de la API.
- Las referencias `{{reservaId}}`, etc. se guardan automáticamente mediante scripts de Postman.
- Las fechas se fijaron en enero/febrero 2027: cámbialas si ya están en el pasado.
- Guardar capturas auténticas en `docs/evidencias/`.

## Aspectos que requieren validación
- `api/src/main/resources/wsdl/*.wsdl` provienen del ZIP entregado y deben cotejarse con `?wsdl` de cada servidor; nombres, tipos y namespaces deben ser compatibles para la generación.
- El servicio de pagos almacena datos en **memoria**; reiniciarlo pierde los pagos. Si MySQL guarda una reserva confirmada y se reinicia Pagos, la conciliación deja de ser posible sin un mecanismo adicional.
- No se ha ejecutado Maven, MySQL ni Postman en este entorno. No afirmar que los 18 casos pasaron hasta ver los resultados.
- Para evitar estados inconsistentes, el método de pago intenta reembolso compensatorio ante errores de `saveAndFlush`, pero no cubre todos los escenarios de fallos de commit o red.

## Uso de IA
Se empleó ChatGPT para revisar el enunciado, organizar carpetas, proponer código y preparar documentación y solicitudes de Postman. El equipo debe revisar el contenido y explicar las decisiones.

## Integrantes
Completar los tres nombres antes de entregar.

## Demostración con menú interactivo de SOAP (adicional)

En una terminal inicia el proveedor de divisas: `python soap\divisas_service.py`.
En **otra** terminal, desde la raíz del proyecto y con `.venv` activado, ejecuta:

```bat
python soap\cliente_interactivo.py
```

El menú permite (1) listar monedas, (2) consultar tipos de cambio, (3) convertir cantidades con entradas elegidas por el usuario, (4) probar Faults y (5) salir. Es un **cliente de consola** adicional al `cliente_pruebas.py` automático: no sustituye los 18 casos REST en Postman ni comunica directamente con MySQL.
