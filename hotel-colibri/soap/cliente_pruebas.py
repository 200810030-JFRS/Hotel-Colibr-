"""Pruebas del contrato SOAP de divisas del avance 1."""
from zeep import Client
from zeep.exceptions import Fault

cliente = Client("http://localhost:8001/?wsdl")
pruebas = [
    ("Listar monedas", lambda: cliente.service.listarMonedas()),
    ("Tipo de cambio MXN a USD", lambda: cliente.service.obtenerTipoCambio("MXN", "USD")),
    ("Tipo de cambio USD a MXN", lambda: cliente.service.obtenerTipoCambio("USD", "MXN")),
    ("Convertir 5400 MXN a USD", lambda: cliente.service.convertir(5400, "MXN", "USD")),
    ("Convertir 5400 MXN a EUR", lambda: cliente.service.convertir(5400, "MXN", "EUR")),
    ("Convertir 5400 MXN a CAD", lambda: cliente.service.convertir(5400, "MXN", "CAD")),
    ("Moneda inválida en tipo de cambio", lambda: cliente.service.obtenerTipoCambio("MXN", "JPY")),
    ("Moneda inválida en conversión", lambda: cliente.service.convertir(5400, "MXN", "JPY")),
    ("Monto cero", lambda: cliente.service.convertir(0, "MXN", "USD")),
    ("Monto negativo", lambda: cliente.service.convertir(-10, "MXN", "USD")),
]
for nombre, ejecutar in pruebas:
    try:
        print(f"{nombre}: {ejecutar()}")
    except Fault as error:
        print(f"{nombre}: SOAP Fault: {error}")
