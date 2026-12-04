# Hotel Colibrí — Avance 1 (diseño y divisas)

Proyecto de Arquitectura Orientada a Servicios, primer avance del 27 de noviembre de 2026.

## Contenido
- `soap/divisas_service.py`: servicio SOAP 1.1 que publica tres operaciones.
- `soap/cliente_pruebas.py`: pruebas del WSDL, cambios, conversiones y Faults.
- `docs/arquitectura_y_diseno_borrador.pdf` / `.docx`: documento de diseño, editable en Word.
- `docs/evidencias/`: guardar capturas de la ejecución y del WSDL.
- `api/`: reservado para el avance 2; no es una API terminada.

## Requisitos
Python 3.11. No es necesario instalar Java ni MySQL para ejecutar el servicio SOAP en este avance.

## Arranque (CMD de Windows)
```bat
cd soap
py -3.11 -m venv venv
venv\Scripts\activate
python -m pip install -r requirements.txt
python divisas_service.py
```
En una segunda ventana CMD:
```bat
cd soap
venv\Scripts\activate
python cliente_pruebas.py
```
WSDL: http://localhost:8001/?wsdl

Si ya existe un entorno virtual activo, puedes reutilizarlo, siempre que sea Python 3.11 y tenga las dependencias.
Si el puerto 8001 está ocupado, detén el servidor anterior con Ctrl+C antes de arrancar el nuevo.

## Evidencias reales pendientes de adjuntar
1. Captura del WSDL donde aparezcan `listarMonedas`, `obtenerTipoCambio` y `convertir`.
2. Captura de la consola del servidor.
3. Captura de los resultados del cliente de pruebas.
4. Si se solicita, ejemplos de peticiones XML en Postman.

## Estado
El código y los documentos se entregan listos para ejecutar y revisar, pero las pruebas de entorno local aún deben realizarse en la computadora del equipo; no se incluyen capturas inventadas.

## Próximo avance
SOAP de pagos y facturación, API REST Spring Boot, MySQL, habitaciones, reservas y cotización.

## Integrantes
[Completar con los tres integrantes del equipo]

## Uso de IA
Se utilizó ChatGPT como apoyo para interpretar el enunciado, preparar una propuesta de arquitectura, generar borradores y revisar código. Los integrantes deben validar, ejecutar y explicar el trabajo.

# Avance 2 — 1 de diciembre de 2026
El documento anterior se conserva como borrador histórico. Se añadió SOAP Pagos y API REST con habitaciones, huéspedes, reservas y cotización. Las transiciones de pago/facturación en REST quedan para la entrega final. Los WSDL locales son contratos preparados para wsimport; comprobarlos contra los WSDL publicados en ejecución.

## Arranque Windows (CMD)
Requisitos: Python 3.11, JDK 21, Maven 3.9, MySQL 8 y Postman. En MySQL ejecutar `CREATE DATABASE IF NOT EXISTS hotel_colibri CHARACTER SET utf8mb4;`.
Desde la raíz, primera consola:
```bat
py -3.11 -m venv .venv
.venv\Scripts\activate
pip install -r soap\requirements.txt
python soap\divisas_service.py
```
Segunda consola desde raíz:
```bat
.venv\Scripts\activate
python soap\pagos_service.py
```
Tercera consola desde raíz:
```bat
set DB_USER=root
set DB_PASSWORD=TU_CONTRASENA
cd api
mvn clean spring-boot:run
```
WSDL: http://localhost:8001/?wsdl y http://localhost:8002/?wsdl. Swagger: http://localhost:8080/swagger-ui/index.html. API: http://localhost:8080/api/v1/habitaciones.
Importar `docs/hotel-colibri-avance2.postman_collection.json` en Postman y ejecutar en orden sobre una base nueva. No ejecutar los casos de traslape antes de crear la reserva. Las fechas de ejemplo son enero de 2027; cambiar si quedaron en el pasado. Para repetir la secuencia usar otra fecha libre o una base de pruebas nueva.

## Estado de validación
No se pudo compilar ni ejecutar la integración en el entorno de generación (sin Maven, MySQL ni Python 3.11). No se incluyen evidencias inventadas. Ejecutar localmente y capturar resultados. El entorno virtual de Windows se excluyó deliberadamente.
ChatGPT se utilizó también para implementar el avance 2 y preparar las pruebas; los integrantes deben revisar y demostrar el código.
