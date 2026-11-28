🏨 Hotel Colibrí - Arquitectura Orientada a Servicios (SOA)
Proyecto académico desarrollado para la materia de Arquitectura Orientada a Servicios (SOA) de la Universidad Cristóbal Colón.

📋 Descripción
Hotel Colibrí es un sistema de gestión hotelera basado en una arquitectura orientada a servicios que permite administrar:

Habitaciones
Huéspedes
Reservas
Pagos y facturación
Conversión de divisas
La solución utiliza una API REST como punto único de acceso para los clientes, integrando servicios SOAP especializados para operaciones de negocio. 【1-c5a633】

🏗️ Arquitectura del Sistema
EMBEDDEDIMAGE

Componentes
API REST
Implementada con Java 21 y Spring Boot.
Expone los recursos del sistema hotelero.
Oculta los detalles de implementación de los servicios SOAP.
Servicio SOAP de Divisas
Consulta tipos de cambio.
Conversión entre monedas.
Servicio implementado en Python 3.11.
Puerto: 8001.
Servicio SOAP de Pagos y Facturación
Autorización de pagos.
Reembolsos.
Emisión de facturas.
Puerto previsto: 8002.
Base de Datos MySQL
Almacenamiento de habitaciones.
Gestión de huéspedes.
Gestión de reservas.
【1-c5a633】

📦 Inventario de Servicios
Servicio	Tipo	Responsabilidad
Divisas	SOAP	Conversión y cotización de monedas
Pagos y Facturación	SOAP	Cobros, reembolsos y facturas
API Hotel	REST	Gestión de reservas, huéspedes y habitaciones
Persistencia	MySQL	Almacenamiento de datos
【1-c5a633】

💱 Servicio SOAP de Divisas
Actualmente es el único servicio implementado.

Operaciones
listarMonedas()
Devuelve las monedas soportadas:

MXN
USD
EUR
CAD
obtenerTipoCambio(origen, destino)
Obtiene el tipo de cambio entre dos monedas.

convertir(monto, origen, destino)
Convierte una cantidad entre monedas utilizando la fórmula:

monto × tasa(origen) ÷ tasa(destino)
Tasas de cambio utilizadas
Moneda	Valor
MXN	1.00
USD	18.00
EUR	21.00
CAD	13.00
Estas tasas son ficticias y se utilizan únicamente con fines académicos.

【1-c5a633】

🌐 Recursos REST Propuestos
Habitaciones
GET /api/v1/habitaciones
POST /api/v1/habitaciones
GET /api/v1/habitaciones/{id}
PUT /api/v1/habitaciones/{id}
PATCH /api/v1/habitaciones/{id}/estado
GET /api/v1/habitaciones/disponibles
Huéspedes
GET /api/v1/huespedes
POST /api/v1/huespedes
GET /api/v1/huespedes/{id}
PUT /api/v1/huespedes/{id}
Reservas
POST /api/v1/reservas
GET /api/v1/reservas
GET /api/v1/reservas/{id}
POST /api/v1/reservas/{id}/pago
POST /api/v1/reservas/{id}/factura
POST /api/v1/reservas/{id}/cancelacion
POST /api/v1/reservas/{id}/check-in
POST /api/v1/reservas/{id}/check-out
Divisas
GET /api/v1/divisas
GET /api/v1/reservas/{id}/cotizacion?moneda=USD
【1-c5a633】

📊 Modelo de Datos
Habitación
Número
Tipo
Capacidad
Precio por noche
Estado
Huésped
Nombre
Correo electrónico
Teléfono
Reserva
Huésped
Habitación
Fecha de entrada
Fecha de salida
Estado
Pago
Factura
Estados de Reserva
PENDIENTE
CONFIRMADA
EN_CURSO
FINALIZADA
CANCELADA
【1-c5a633】

✅ Reglas de Negocio
La fecha de salida debe ser posterior a la fecha de entrada.
Una habitación no puede tener reservas traslapadas.
La capacidad de la habitación debe ser suficiente.
El precio se calcula únicamente en el servidor.
No se permiten reservas en habitaciones inactivas.
Los pagos pueden realizarse en diferentes monedas.
Las facturas sólo pueden emitirse sobre pagos válidos.
Una cancelación de una reserva pagada genera un reembolso.
【1-c5a633】

🎯 Principios SOA Aplicados
Contrato estandarizado
Bajo acoplamiento
Abstracción
Autonomía
Reutilización
Ausencia de estado
Descubribilidad
Composición de servicios
【1-c5a633】

🚀 Estado Actual del Proyecto
Avance 1
✅ Diseño de arquitectura

✅ Inventario de servicios

✅ Contratos SOAP definidos

✅ Recursos REST diseñados

✅ Servicio SOAP de Divisas implementado

Próximos pasos
Implementar servicio SOAP de Pagos
Desarrollar API REST con Spring Boot
Integrar MySQL
Implementar lógica de reservas
Documentar con OpenAPI/Swagger
Realizar pruebas de integración
【1-c5a633】

👥 Equipo
José Francisco Rodríguez Solís
Saul Hernández Arres
José de Jesús Junior Barba Cano
Universidad Cristóbal Colón
Ingeniería en Sistemas Computacionales
Arquitectura Orientada a Servicios (SOA)
