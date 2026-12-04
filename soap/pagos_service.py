"""Servicio SOAP de pagos simulados y facturación."""
import re
from wsgiref.simple_server import make_server
from spyne import Application, Boolean, Decimal, Fault, ServiceBase, Unicode, rpc
from spyne.protocol.soap import Soap11
from spyne.server.wsgi import WsgiApplication
from divisas_service import TASAS
Texto = Unicode(min_occurs=1, nillable=False)
Monto = Decimal(min_occurs=1, nillable=False)
pagos = {}
facturas = {}

def error(codigo, mensaje):
    raise Fault(faultcode='Client.' + codigo, faultstring=mensaje)

def buscar(folio):
    if folio not in pagos:
        error('PagoInexistente', 'El pago no existe.')
    return pagos[folio]

class PagosService(ServiceBase):
    @rpc(Texto, Monto, Texto, Texto, _returns=Unicode)
    def autorizarPago(ctx, referencia, monto, moneda, tokenTarjeta):
        if monto <= 0: error('MontoInvalido', 'Monto debe ser positivo.')
        if moneda not in TASAS: error('MonedaNoSoportada', 'Moneda no soportada.')
        if tokenTarjeta in ('tok_fondos_insuficientes', 'tok_rechazada'):
            error('PagoRechazado', 'Pago rechazado.')
        if tokenTarjeta != 'tok_aprobada': error('TokenInvalido', 'Token inválido.')
        if any(p['referencia'] == referencia and p['estado'] == 'APROBADO' for p in pagos.values()):
            error('PagoDuplicado', 'Referencia con pago aprobado.')
        folio = f'PAG-{len(pagos)+1:06d}'
        pagos[folio] = dict(referencia=referencia, monto=monto, moneda=moneda, estado='APROBADO')
        return folio

    @rpc(Texto, _returns=Unicode)
    def consultarPago(ctx, folioPago):
        return buscar(folioPago)['estado']

    @rpc(Texto, _returns=Boolean)
    def reembolsarPago(ctx, folioPago):
        p = buscar(folioPago)
        if p['estado'] == 'REEMBOLSADO': error('PagoYaReembolsado', 'Pago ya reembolsado.')
        p['estado'] = 'REEMBOLSADO'
        return True

    @rpc(Texto, Texto, Texto, _returns=Unicode)
    def emitirFactura(ctx, folioPago, rfc, razonSocial):
        if buscar(folioPago)['estado'] != 'APROBADO': error('PagoNoFacturable', 'Pago no facturable.')
        if not re.fullmatch(r'[A-ZÑ&]{3,4}[0-9]{6}[A-Z0-9]{3}', rfc): error('RfcInvalido', 'RFC inválido.')
        if folioPago in facturas: error('FacturaDuplicada', 'Pago ya facturado.')
        folio = f'FAC-{len(facturas)+1:06d}'
        facturas[folioPago] = dict(folio=folio, rfc=rfc, razonSocial=razonSocial)
        return folio

app = Application([PagosService], tns='http://hotelcolibri.mx/pagos', name='Pagos', in_protocol=Soap11(validator='lxml'), out_protocol=Soap11())
if __name__ == '__main__':
    print('WSDL: http://localhost:8002/?wsdl')
    make_server('127.0.0.1', 8002, WsgiApplication(app)).serve_forever()
