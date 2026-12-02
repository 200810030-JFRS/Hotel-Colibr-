"""Servicio SOAP de divisas, Hotel Colibrí, proyecto final SOA."""
from decimal import Decimal, ROUND_HALF_UP
from wsgiref.simple_server import make_server

from spyne import Application, Array, Decimal as SoapDecimal, Fault, ServiceBase, Unicode, rpc
from spyne.protocol.soap import Soap11
from spyne.server.wsgi import WsgiApplication

TASAS = {
    "MXN": Decimal("1.00"),
    "USD": Decimal("18.00"),
    "EUR": Decimal("21.00"),
    "CAD": Decimal("13.00"),
}

Monto = SoapDecimal(min_occurs=1, nillable=False)
Moneda = Unicode(min_occurs=1, nillable=False)


class DivisasService(ServiceBase):
    @rpc(_returns=Array(Unicode))
    def listarMonedas(ctx):
        return list(TASAS.keys())

    @rpc(Moneda, Moneda, _returns=SoapDecimal)
    def obtenerTipoCambio(ctx, origen, destino):
        if origen not in TASAS or destino not in TASAS:
            raise Fault(
                faultcode="Client.MonedaNoSoportada",
                faultstring="La moneda no está soportada. Use MXN, USD, EUR o CAD.",
            )
        return (TASAS[origen] / TASAS[destino]).quantize(
            Decimal("0.000001"), rounding=ROUND_HALF_UP
        )

    @rpc(Monto, Moneda, Moneda, _returns=SoapDecimal)
    def convertir(ctx, monto, origen, destino):
        if origen not in TASAS or destino not in TASAS:
            raise Fault(
                faultcode="Client.MonedaNoSoportada",
                faultstring="La moneda no está soportada. Use MXN, USD, EUR o CAD.",
            )
        if monto <= 0:
            raise Fault(
                faultcode="Client.MontoInvalido",
                faultstring="El monto debe ser mayor que cero.",
            )
        return (monto * TASAS[origen] / TASAS[destino]).quantize(
            Decimal("0.01"), rounding=ROUND_HALF_UP
        )


app = Application(
    [DivisasService],
    tns="http://hotelcolibri.mx/divisas",
    name="Divisas",
    in_protocol=Soap11(validator="lxml"),
    out_protocol=Soap11(),
)

if __name__ == "__main__":
    print("Servicio SOAP en http://localhost:8001/")
    print("WSDL en http://localhost:8001/?wsdl")
    make_server("127.0.0.1", 8001, WsgiApplication(app)).serve_forever()
