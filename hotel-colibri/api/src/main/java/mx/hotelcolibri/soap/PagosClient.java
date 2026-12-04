package mx.hotelcolibri.soap;

import java.math.BigDecimal;

import javax.xml.namespace.QName;

import jakarta.xml.ws.*;
import jakarta.xml.ws.soap.SOAPFaultException;

import mx.hotelcolibri.soap.pagos.PagosPortType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PagosClient {

    @Value("${hotel.pagos.url}")
    private String url;

    private PagosPortType puerto() {

        String ns = "http://hotelcolibri.mx/pagos";

        var servicio = Service.create(
            getClass().getResource("/wsdl/pagos.wsdl"),
            new QName(ns, "Pagos")
        );

        var puerto = servicio.getPort(
            new QName(ns, "PagosPort"),
            PagosPortType.class
        );

        var contexto =
            ((BindingProvider) puerto).getRequestContext();

        contexto.put(
            BindingProvider.ENDPOINT_ADDRESS_PROPERTY,
            url
        );

        contexto.put(
            "com.sun.xml.ws.connect.timeout",
            3000
        );

        contexto.put(
            "com.sun.xml.ws.request.timeout",
            5000
        );

        return puerto;
    }

    private <T> T llamar(
            java.util.function.Supplier<T> funcion
    ) {

        try {
            return funcion.get();

        } catch (SOAPFaultException error) {

            String codigo =
                error.getFault().getFaultCode();

            HttpStatus estado;

            if (
                codigo.endsWith("MonedaNoSoportada")
                || codigo.endsWith("MontoInvalido")
                || codigo.endsWith("RfcInvalido")
            ) {

                estado = HttpStatus.BAD_REQUEST;

            } else if (
                codigo.endsWith("TokenInvalido")
                || codigo.endsWith("PagoRechazado")
                || codigo.endsWith("PagoNoFacturable")
            ) {

                estado = HttpStatus.UNPROCESSABLE_ENTITY;

            } else if (
                codigo.endsWith("PagoDuplicado")
                || codigo.endsWith("FacturaDuplicada")
                || codigo.endsWith("PagoYaReembolsado")
            ) {

                estado = HttpStatus.CONFLICT;

            } else if (
                codigo.endsWith("PagoInexistente")
            ) {

                estado = HttpStatus.NOT_FOUND;

            } else {

                estado = HttpStatus.BAD_GATEWAY;
            }

            throw new ResponseStatusException(
                estado,
                error.getFault().getFaultString()
            );

        } catch (WebServiceException error) {

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Servicio de pagos no disponible"
            );
        }
    }

    public String autorizar(
            String referencia,
            BigDecimal monto,
            String moneda,
            String token
    ) {

        return llamar(
            () -> puerto().autorizarPago(
                referencia,
                monto,
                moneda,
                token
            )
        );
    }

    public String consultar(String folio) {

        return llamar(
            () -> puerto().consultarPago(folio)
        );
    }

    public boolean reembolsar(String folio) {

        return llamar(
            () -> puerto().reembolsarPago(folio)
        );
    }

    public String facturar(
            String folio,
            String rfc,
            String razonSocial
    ) {

        return llamar(
            () -> puerto().emitirFactura(
                folio,
                rfc,
                razonSocial
            )
        );
    }
}