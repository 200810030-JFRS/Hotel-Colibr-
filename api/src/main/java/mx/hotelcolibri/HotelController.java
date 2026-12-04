package mx.hotelcolibri;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/v1")
public class HotelController {
 private final Habitaciones habitaciones; private final Huespedes huespedes; private final Reservas reservas; private final DivisasClient divisas;
 public HotelController(Habitaciones h,Huespedes p,Reservas r,DivisasClient d){habitaciones=h;huespedes=p;reservas=r;divisas=d;}
 record HabitacionDatos(@NotBlank String numero,@NotNull Tipo tipo,@Min(1) int capacidad,@NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2) BigDecimal precioNocheMXN){}
 record HuespedDatos(@NotBlank String nombre,@NotBlank @Email String email,@NotBlank String telefono){}
 record ReservaDatos(@NotNull Long habitacionId,@NotNull Long huespedId,@NotNull LocalDate entrada,@NotNull LocalDate salida,@Min(1) int numeroHuespedes){}
 record Activa(@NotNull Boolean activa){}
 static ResponseStatusException error(HttpStatus s,String m){return new ResponseStatusException(s,m);}
 Habitacion habitacion(Long id){return habitaciones.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Habitación inexistente"));}
 Huesped huesped(Long id){return huespedes.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Huésped inexistente"));}
 Reserva reserva(Long id){return reservas.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Reserva inexistente"));}
 static void fechas(LocalDate e,LocalDate s){if(e==null||s==null||e.isBefore(LocalDate.now())||!s.isAfter(e))throw error(HttpStatus.BAD_REQUEST,"Fechas inválidas");}
 static Map<String,Object> sem(String tipo){var m=new LinkedHashMap<String,Object>();m.put("@context","https://schema.org");m.put("@type",tipo);return m;}
 static Map<String,Object> vista(Habitacion h){var m=sem("HotelRoom");m.put("id",h.id);m.put("identifier",h.numero);m.put("name","Habitación "+h.numero+" · "+h.tipo);m.put("tipo",h.tipo);m.put("activa",h.activa);m.put("occupancy",Map.of("@type","QuantitativeValue","maxValue",h.capacidad));m.put("offers",Map.of("@type","Offer","price",h.precioNocheMXN,"priceCurrency","MXN"));return m;}
 static Map<String,Object> vista(Huesped h){var m=sem("Person");m.put("identifier",h.id);m.put("name",h.nombre);m.put("email",h.email);m.put("telephone",h.telefono);return m;}
 static Map<String,Object> vista(Reserva r){var m=sem("LodgingReservation");m.put("id",r.id);m.put("reservationId","RES-"+r.id);m.put("reservationStatus","https://schema.org/"+switch(r.estado){case PENDIENTE->"ReservationPending";case CANCELADA->"ReservationCancelled";default->"ReservationConfirmed";});m.put("estadoHotel",r.estado);m.put("checkinTime",r.entrada);m.put("checkoutTime",r.salida);m.put("numAdults",r.numeroHuespedes);m.put("underName",vista(r.huesped));m.put("reservationFor",vista(r.habitacion));m.put("totalPrice",r.totalMXN);m.put("priceCurrency","MXN");return m;}
 @GetMapping("/habitaciones") public List<Map<String,Object>> habitaciones(){return habitaciones.findAll().stream().map(HotelController::vista).toList();}
 @GetMapping("/habitaciones/{id}") public Map<String,Object> habitacionDetalle(@PathVariable Long id){return vista(habitacion(id));}
 @PostMapping("/habitaciones") public ResponseEntity<?> crearHabitacion(@Valid @RequestBody HabitacionDatos d){if(habitaciones.existsByNumero(d.numero()))throw error(HttpStatus.CONFLICT,"Número duplicado");var h=habitaciones.save(new Habitacion(d.numero(),d.tipo(),d.capacidad(),d.precioNocheMXN()));return ResponseEntity.created(URI.create("/api/v1/habitaciones/"+h.id)).body(vista(h));}
 @PutMapping("/habitaciones/{id}") @Transactional public Map<String,Object> actualizarHabitacion(@PathVariable Long id,@Valid @RequestBody HabitacionDatos d){var h=habitacion(id);if(!h.numero.equals(d.numero())&&habitaciones.existsByNumero(d.numero()))throw error(HttpStatus.CONFLICT,"Número duplicado");h.numero=d.numero();h.tipo=d.tipo();h.capacidad=d.capacidad();h.precioNocheMXN=d.precioNocheMXN();return vista(h);}
 @PatchMapping("/habitaciones/{id}/estado") @Transactional public Map<String,Object> estadoHabitacion(@PathVariable Long id,@Valid @RequestBody Activa d){var h=habitaciones.bloquear(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Habitación inexistente"));h.activa=d.activa();return vista(h);}
 @GetMapping("/habitaciones/disponibles") public List<Map<String,Object>> disponibles(@RequestParam LocalDate entrada,@RequestParam LocalDate salida,@RequestParam int huespedes){fechas(entrada,salida);if(huespedes<1)throw error(HttpStatus.BAD_REQUEST,"Número de huéspedes inválido");return habitaciones.findAll().stream().filter(h->h.activa&&h.capacidad>=huespedes&&reservas.traslapes(h.id,entrada,salida)==0).map(HotelController::vista).toList();}
 @GetMapping("/huespedes") public List<Map<String,Object>> huespedes(){return huespedes.findAll().stream().map(HotelController::vista).toList();}
 @GetMapping("/huespedes/{id}") public Map<String,Object> huespedDetalle(@PathVariable Long id){return vista(huesped(id));}
 @PostMapping("/huespedes") public ResponseEntity<?> crearHuesped(@Valid @RequestBody HuespedDatos d){if(huespedes.existsByEmail(d.email()))throw error(HttpStatus.CONFLICT,"Correo duplicado");var h=new Huesped();h.nombre=d.nombre();h.email=d.email();h.telefono=d.telefono();h=huespedes.save(h);return ResponseEntity.created(URI.create("/api/v1/huespedes/"+h.id)).body(vista(h));}
 @PutMapping("/huespedes/{id}") @Transactional public Map<String,Object> actualizarHuesped(@PathVariable Long id,@Valid @RequestBody HuespedDatos d){var h=huesped(id);if(!h.email.equalsIgnoreCase(d.email())&&huespedes.existsByEmail(d.email()))throw error(HttpStatus.CONFLICT,"Correo duplicado");h.nombre=d.nombre();h.email=d.email();h.telefono=d.telefono();return vista(h);}
 @PostMapping("/reservas") @Transactional public ResponseEntity<?> crearReserva(@Valid @RequestBody ReservaDatos d){fechas(d.entrada(),d.salida());var h=habitaciones.bloquear(d.habitacionId()).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Habitación inexistente"));var p=huesped(d.huespedId());if(!h.activa||d.numeroHuespedes()>h.capacidad)throw error(HttpStatus.UNPROCESSABLE_ENTITY,"Habitación inactiva o capacidad excedida");if(reservas.traslapes(h.id,d.entrada(),d.salida())>0)throw error(HttpStatus.CONFLICT,"Habitación ocupada en esas fechas");var r=new Reserva();r.habitacion=h;r.huesped=p;r.entrada=d.entrada();r.salida=d.salida();r.numeroHuespedes=d.numeroHuespedes();r.totalMXN=h.precioNocheMXN.multiply(BigDecimal.valueOf(ChronoUnit.DAYS.between(r.entrada,r.salida)));r=reservas.save(r);return ResponseEntity.created(URI.create("/api/v1/reservas/"+r.id)).body(vista(r));}
 @GetMapping("/reservas/{id}") public Map<String,Object> reservaDetalle(@PathVariable Long id){return vista(reserva(id));}
 @GetMapping("/reservas") public List<Map<String,Object>> reservas(@RequestParam(required=false) Estado estado,@RequestParam(required=false) Long huespedId){return reservas.findAll().stream().filter(r->(estado==null||r.estado==estado)&&(huespedId==null||r.huesped.id.equals(huespedId))).map(HotelController::vista).toList();}
 @GetMapping("/divisas") public List<String> monedas(){return divisas.monedas();}
 @GetMapping("/reservas/{id}/cotizacion") public Map<String,Object> cotizacion(@PathVariable Long id,@RequestParam String moneda){var r=reserva(id);var m=sem("PriceSpecification");m.put("reservaId",r.id);m.put("price",divisas.convertir(r.totalMXN,moneda));m.put("priceCurrency",moneda);return m;}
}
