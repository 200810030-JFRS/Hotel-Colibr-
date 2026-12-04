"""Menú interactivo de demostración del servicio SOAP de divisas.

Ejecutar en otra terminal después de iniciar divisas_service.py.
No reemplaza al cliente de pruebas automático ni a la API REST/Postman.
"""
from decimal import Decimal, InvalidOperation

from requests.exceptions import RequestException
from zeep import Client
from zeep.exceptions import Fault, TransportError, XMLSyntaxError

WSDL = "http://localhost:8001/?wsdl"


def conectar():
    try:
        return Client(WSDL)
    except (RequestException, OSError, TransportError, XMLSyntaxError) as error:
        print(f"\nNo se pudo conectar con el servicio SOAP: {error}")
        print("Inicia primero: python divisas_service.py (puerto 8001).\n")
        return None


def mostrar_menu():
    print("\n" + "=" * 55)
    print("             HOTEL COLIBRÍ - CLIENTE SOAP")
    print("=" * 55)
    print("1. Listar monedas disponibles")
    print("2. Consultar tipo de cambio")
    print("3. Convertir divisas")
    print("4. Probar errores del servicio")
    print("5. Salir")
    print("=" * 55)


def pedir_moneda(mensaje):
    return input(mensaje).strip().upper()


def realizar(operacion):
    try:
        return operacion()
    except Fault as error:
        print(f"SOAP Fault [{error.code}]: {error.message}")
    except (RequestException, OSError, TransportError, XMLSyntaxError) as error:
        print(f"No se pudo completar la petición SOAP: {error}")
    return None


def listar(cliente):
    resultado = realizar(lambda: cliente.service.listarMonedas())
    if resultado is not None:
        print("Monedas disponibles:", ", ".join(resultado))


def tipo_cambio(cliente):
    origen = pedir_moneda("Moneda de origen (MXN/USD/EUR/CAD): ")
    destino = pedir_moneda("Moneda de destino (MXN/USD/EUR/CAD): ")
    resultado = realizar(lambda: cliente.service.obtenerTipoCambio(origen, destino))
    if resultado is not None:
        print(f"1 {origen} = {Decimal(str(resultado)):.6f} {destino}")


def convertir(cliente):
    texto = input("Monto a convertir: ").strip().replace(",", ".")
    try:
        monto = Decimal(texto)
        if not monto.is_finite():
            raise InvalidOperation
    except (InvalidOperation, ValueError):
        print("Monto inválido: escribe un número decimal, por ejemplo 5400 o 125.50.")
        return
    origen = pedir_moneda("Moneda de origen (MXN/USD/EUR/CAD): ")
    destino = pedir_moneda("Moneda de destino (MXN/USD/EUR/CAD): ")
    resultado = realizar(lambda: cliente.service.convertir(monto, origen, destino))
    if resultado is not None:
        print(f"{monto} {origen} = {Decimal(str(resultado)):.2f} {destino}")


def probar_errores(cliente):
    casos = [
        ("Moneda inexistente en tipo de cambio", lambda: cliente.service.obtenerTipoCambio("MXN", "JPY")),
        ("Moneda inexistente en conversión", lambda: cliente.service.convertir(5400, "MXN", "JPY")),
        ("Monto igual a cero", lambda: cliente.service.convertir(0, "MXN", "USD")),
        ("Monto negativo", lambda: cliente.service.convertir(-10, "MXN", "USD")),
    ]
    for nombre, operacion in casos:
        print(f"\nPrueba: {nombre}")
        try:
            resultado = operacion()
            print(f"ATENCIÓN: Se esperaba un Fault, pero respondió: {resultado}")
        except Fault as error:
            print(f"Correcto: SOAP Fault [{error.code}]: {error.message}")
        except (RequestException, OSError, TransportError, XMLSyntaxError) as error:
            print(f"Error de conexión: {error}")


def main():
    cliente = conectar()
    if cliente is None:
        return
    while True:
        mostrar_menu()
        try:
            opcion = input("Selecciona una opción: ").strip()
            if opcion == "1":
                listar(cliente)
            elif opcion == "2":
                tipo_cambio(cliente)
            elif opcion == "3":
                convertir(cliente)
            elif opcion == "4":
                probar_errores(cliente)
            elif opcion == "5":
                print("Hasta luego. Saliendo del cliente SOAP.")
                break
            else:
                print("Opción no válida. Intenta nuevamente (1 a 5).")
        except (EOFError, KeyboardInterrupt):
            print("\nCliente SOAP finalizado.")
            break


if __name__ == "__main__":
    main()
