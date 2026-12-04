package mx.hotelcolibri;
import java.math.BigDecimal;
import java.util.List;
import javax.xml.namespace.QName;
import jakarta.xml.ws.*;
import jakarta.xml.ws.soap.SOAPFaultException;
import mx.hotelcolibri.soap.divisas.DivisasPortType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Component public class DivisasClient {
 @Value("${hotel.divisas.url}") private String url;
 private DivisasPortType puerto(){
  var ns="http://hotelcolibri.mx/divisas";
  var servicio=Service.create(getClass().getResource("/wsdl/divisas.wsdl"),new QName(ns,"Divisas"));
  var p=servicio.getPort(new QName(ns,"DivisasPort"),DivisasPortType.class);
  var c=((BindingProvider)p).getRequestContext(); c.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY,url); c.put("com.sun.xml.ws.connect.timeout",3000); c.put("com.sun.xml.ws.request.timeout",5000);return p;
 }
 private <T> T llamar(java.util.function.Supplier<T> f){try{return f.get();}catch(SOAPFaultException e){String codigo=e.getFault().getFaultCode();throw new ResponseStatusException(codigo.endsWith("MonedaNoSoportada")||codigo.endsWith("MontoInvalido")?HttpStatus.BAD_REQUEST:HttpStatus.BAD_GATEWAY,"Error en servicio de divisas: "+e.getFault().getFaultString());}catch(WebServiceException e){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Servicio de divisas no disponible");}}
 public List<String> monedas(){return llamar(()->puerto().listarMonedas().getString());}
 public BigDecimal convertir(BigDecimal monto,String moneda){return llamar(()->puerto().convertir(monto,"MXN",moneda));}
}
