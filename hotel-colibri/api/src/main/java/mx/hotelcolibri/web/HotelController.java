
package mx.hotelcolibri.web;

import mx.hotelcolibri.domain.*;
import mx.hotelcolibri.repository.*;
import mx.hotelcolibri.soap.*;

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

@RestController
@RequestMapping("/api/v1")
public class HotelController {

    private final Habitaciones habitaciones;
    private final Huespedes huespedes;
    private final Reservas reservas;
    private final DivisasClient divisas;
    private final PagosClient pagos;

    public HotelController(
            Habitaciones h,
            Huespedes p,
            Reservas r,
            DivisasClient d,
            PagosClient pg
    ) {
        habitaciones = h;
        huespedes = p;
        reservas = r;
        divisas = d;
        pagos = pg;
    }

    record HabitacionDatos(
        @NotBlank String numero,
        @NotNull Tipo tipo,
        @NotNull @Min(1) Integer capacidad,
        @NotNull @DecimalMin("0.01")
        @Digits(integer = 10, fraction = 2)
        BigDecimal precioNocheMXN
    ) {}

    record HuespedDatos(
        @NotBlank String nombre,
        @NotBlank @Email String email,
        @NotBlank String telefono
    ) {}

    record ReservaDatos(
        @NotNull Long habitacionId,
        @NotNull Long huespedId,
        @NotNull LocalDate entrada,
        @NotNull LocalDate salida,
        @NotNull @Min(1) Integer numeroHuespedes
    ) {}

    record Activa(@NotNull Boolean activa) {}

    record Pagar(
        @NotBlank String moneda,
        @NotBlank String tokenTarjeta
    ) {}

    record Facturar(
        @NotBlank String rfc,
        @NotBlank String razonSocial
    ) {}

    static ResponseStatusException error(
            HttpStatus estado,
            String mensaje
    ) {
        return new ResponseStatusException(estado, mensaje);
    }

    Habitacion habitacion(Long id) {
        return habitaciones.findById(id)
            .orElseThrow(() ->
                error(HttpStatus.NOT_FOUND, "Habitación inexistente")
            );
    }

    Huesped huesped(Long id) {
        return huespedes.findById(id)
            .orElseThrow(() ->
                error(HttpStatus.NOT_FOUND, "Huésped inexistente")
            );
    }

    Reserva reserva(Long id) {
        return reservas.findById(id)
            .orElseThrow(() ->
                error(HttpStatus.NOT_FOUND, "Reserva inexistente")
            );
    }

    static void fechas(LocalDate entrada, LocalDate salida) {
        if (
            entrada == null ||
            salida == null ||
            entrada.isBefore(LocalDate.now()) ||
            !salida.isAfter(entrada)
        ) {
            throw error(HttpStatus.BAD_REQUEST, "Fechas inválidas");
        }
    }

    static Map<String, Object> sem(String tipo) {
        var mapa = new LinkedHashMap<String, Object>();
        mapa.put("@context", "https://schema.org");
        mapa.put("@type", tipo);
        return mapa;
    }

    static Map<String, Object> vista(Habitacion h) {
        var mapa = sem("HotelRoom");

        mapa.put("id", h.id);
        mapa.put("identifier", h.numero);
        mapa.put("name", "Habitación " + h.numero + " · " + h.tipo);
        mapa.put("tipo", h.tipo);
        mapa.put("activa", h.activa);

        mapa.put("occupancy", Map.of(
            "@type", "QuantitativeValue",
            "maxValue", h.capacidad
        ));

        mapa.put("offers", Map.of(
            "@type", "Offer",
            "price", h.precioNocheMXN,
            "priceCurrency", "MXN"
        ));

        return mapa;
    }

    static Map<String, Object> vista(Huesped h) {
        var mapa = sem("Person");

        mapa.put("identifier", h.id);
        mapa.put("name", h.nombre);
        mapa.put("email", h.email);
        mapa.put("telephone", h.telefono);

        return mapa;
    }

    static Map<String, Object> vista(Reserva r) {
        var mapa = sem("LodgingReservation");

        mapa.put("id", r.id);
        mapa.put("reservationId", "RES-" + r.id);

        mapa.put(
            "reservationStatus",
            "https://schema.org/" + switch (r.estado) {
                case PENDIENTE -> "ReservationPending";
                case CANCELADA -> "ReservationCancelled";
                default -> "ReservationConfirmed";
            }
        );

        mapa.put("estadoHotel", r.estado);
        mapa.put("checkinTime", r.entrada);
        mapa.put("checkoutTime", r.salida);
        mapa.put("numAdults", r.numeroHuespedes);
        mapa.put("underName", vista(r.huesped));
        mapa.put("reservationFor", vista(r.habitacion));
        mapa.put("totalPrice", r.totalMXN);
        mapa.put("priceCurrency", "MXN");
        mapa.put("folioPago", r.folioPago);
        mapa.put("monedaPagada", r.monedaPagada);
        mapa.put("montoPagado", r.montoPagado);
        mapa.put("folioFactura", r.folioFactura);

        return mapa;
    }

    // HABITACIONES

    @GetMapping("/habitaciones")
    public List<Map<String, Object>> habitaciones() {
        return habitaciones.findAll()
            .stream()
            .map(HotelController::vista)
            .toList();
    }

    @GetMapping("/habitaciones/{id}")
    public Map<String, Object> habitacionDetalle(
            @PathVariable Long id
    ) {
        return vista(habitacion(id));
    }

    @PostMapping("/habitaciones")
    public ResponseEntity<?> crearHabitacion(
            @Valid @RequestBody HabitacionDatos datos
    ) {
        if (habitaciones.existsByNumero(datos.numero())) {
            throw error(HttpStatus.CONFLICT, "Número duplicado");
        }

        var h = habitaciones.save(
            new Habitacion(
                datos.numero(),
                datos.tipo(),
                datos.capacidad(),
                datos.precioNocheMXN()
            )
        );

        return ResponseEntity
            .created(URI.create("/api/v1/habitaciones/" + h.id))
            .body(vista(h));
    }

    @PutMapping("/habitaciones/{id}")
    @Transactional
    public Map<String, Object> actualizarHabitacion(
            @PathVariable Long id,
            @Valid @RequestBody HabitacionDatos datos
    ) {
        var h = habitacion(id);

        if (
            !h.numero.equals(datos.numero()) &&
            habitaciones.existsByNumero(datos.numero())
        ) {
            throw error(HttpStatus.CONFLICT, "Número duplicado");
        }

        h.numero = datos.numero();
        h.tipo = datos.tipo();
        h.capacidad = datos.capacidad();
        h.precioNocheMXN = datos.precioNocheMXN();

        return vista(h);
    }

    @PatchMapping("/habitaciones/{id}/estado")
    @Transactional
    public Map<String, Object> estadoHabitacion(
            @PathVariable Long id,
            @Valid @RequestBody Activa datos
    ) {
        var h = habitaciones.bloquear(id)
            .orElseThrow(() ->
                error(HttpStatus.NOT_FOUND, "Habitación inexistente")
            );

        h.activa = datos.activa();
        return vista(h);
    }

    @GetMapping("/habitaciones/disponibles")
    public List<Map<String, Object>> disponibles(
            @RequestParam LocalDate entrada,
            @RequestParam LocalDate salida,
            @RequestParam int huespedes
    ) {
        fechas(entrada, salida);

        if (huespedes < 1) {
            throw error(
                HttpStatus.BAD_REQUEST,
                "Número de huéspedes inválido"
            );
        }

        return habitaciones.findAll()
            .stream()
            .filter(h ->
                h.activa &&
                h.capacidad >= huespedes &&
                reservas.traslapes(
                    h.id, entrada, salida
                ) == 0
            )
            .map(HotelController::vista)
            .toList();
    }

    // HUESPEDES

    @GetMapping("/huespedes")
    public List<Map<String, Object>> huespedes() {
        return huespedes.findAll()
            .stream()
            .map(HotelController::vista)
            .toList();
    }

    @GetMapping("/huespedes/{id}")
    public Map<String, Object> huespedDetalle(
            @PathVariable Long id
    ) {
        return vista(huesped(id));
    }

    @PostMapping("/huespedes")
    public ResponseEntity<?> crearHuesped(
            @Valid @RequestBody HuespedDatos datos
    ) {
        if (huespedes.existsByEmail(datos.email())) {
            throw error(HttpStatus.CONFLICT, "Correo duplicado");
        }

        var h = new Huesped();

        h.nombre = datos.nombre();
        h.email = datos.email();
        h.telefono = datos.telefono();

        h = huespedes.save(h);

        return ResponseEntity
            .created(URI.create("/api/v1/huespedes/" + h.id))
            .body(vista(h));
    }

    @PutMapping("/huespedes/{id}")
    @Transactional
    public Map<String, Object> actualizarHuesped(
            @PathVariable Long id,
            @Valid @RequestBody HuespedDatos datos
    ) {
        var h = huesped(id);

        if (
            !h.email.equalsIgnoreCase(datos.email()) &&
            huespedes.existsByEmail(datos.email())
        ) {
            throw error(HttpStatus.CONFLICT, "Correo duplicado");
        }

        h.nombre = datos.nombre();
        h.email = datos.email();
        h.telefono = datos.telefono();

        return vista(h);
    }

    // RESERVAS

    @PostMapping("/reservas")
    @Transactional
    public ResponseEntity<?> crearReserva(
            @Valid @RequestBody ReservaDatos datos
    ) {
        fechas(datos.entrada(), datos.salida());

        var h = habitaciones.bloquear(datos.habitacionId())
            .orElseThrow(() ->
                error(HttpStatus.NOT_FOUND, "Habitación inexistente")
            );

        var p = huesped(datos.huespedId());

        if (
            !h.activa ||
            datos.numeroHuespedes() > h.capacidad
        ) {
            throw error(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Habitación inactiva o capacidad excedida"
            );
        }

        if (
            reservas.traslapes(
                h.id,
                datos.entrada(),
                datos.salida()
            ) > 0
        ) {
            throw error(
                HttpStatus.CONFLICT,
                "Habitación ocupada en esas fechas"
            );
        }

        var r = new Reserva();

        r.habitacion = h;
        r.huesped = p;
        r.entrada = datos.entrada();
        r.salida = datos.salida();
        r.numeroHuespedes = datos.numeroHuespedes();

        r.totalMXN = h.precioNocheMXN.multiply(
            BigDecimal.valueOf(
                ChronoUnit.DAYS.between(
                    r.entrada,
                    r.salida
                )
            )
        );

        r = reservas.save(r);

        return ResponseEntity
            .created(URI.create("/api/v1/reservas/" + r.id))
            .body(vista(r));
    }

    @GetMapping("/reservas/{id}")
    public Map<String, Object> reservaDetalle(
            @PathVariable Long id
    ) {
        return vista(reserva(id));
    }

    @GetMapping("/reservas")
    public List<Map<String, Object>> reservas(
            @RequestParam(required = false) Estado estado,
            @RequestParam(required = false) Long huespedId
    ) {
        return reservas.findAll()
            .stream()
            .filter(r ->
                (estado == null || r.estado == estado) &&
                (huespedId == null ||
                    r.huesped.id.equals(huespedId))
            )
            .map(HotelController::vista)
            .toList();
    }

    // DIVISAS Y COTIZACIONES

    @GetMapping("/divisas")
    public List<String> monedas() {
        return divisas.monedas();
    }

    @GetMapping("/reservas/{id}/cotizacion")
    public Map<String, Object> cotizacion(
            @PathVariable Long id,
            @RequestParam String moneda
    ) {
        var r = reserva(id);
        var mapa = sem("PriceSpecification");

        mapa.put("reservaId", r.id);
        mapa.put(
            "price",
            divisas.convertir(r.totalMXN, moneda)
        );
        mapa.put("priceCurrency", moneda);

        return mapa;
    }

    Reserva bloquearReserva(Long id) {
        return reservas.bloquear(id)
            .orElseThrow(() ->
                error(HttpStatus.NOT_FOUND, "Reserva inexistente")
            );
    }

    // PAGOS

    @PostMapping("/reservas/{id}/pago")
    @Transactional
    public Map<String, Object> pagar(
            @PathVariable Long id,
            @Valid @RequestBody Pagar datos
    ) {
        var r = bloquearReserva(id);

        if (r.estado != Estado.PENDIENTE) {
            throw error(
                HttpStatus.CONFLICT,
                "Solo se puede pagar una reserva PENDIENTE"
            );
        }

        String moneda = datos.moneda()
            .toUpperCase(Locale.ROOT);

        BigDecimal importe = moneda.equals("MXN")
            ? r.totalMXN
            : divisas.convertir(r.totalMXN, moneda);

        String folio = pagos.autorizar(
            "RES-" + r.id,
            importe,
            moneda,
            datos.tokenTarjeta()
        );

        try {
            r.folioPago = folio;
            r.montoPagado = importe;
            r.monedaPagada = moneda;
            r.estado = Estado.CONFIRMADA;

            reservas.saveAndFlush(r);

        } catch (RuntimeException e) {
            try {
                pagos.reembolsar(folio);
            } catch (RuntimeException ignored) {
            }

            throw error(
                HttpStatus.SERVICE_UNAVAILABLE,
                "No se pudo confirmar la reserva tras el cobro; revisar conciliación de pagos"
            );
        }

        return vista(r);
    }

    // FACTURACION

    @PostMapping("/reservas/{id}/factura")
    @Transactional
    public Map<String, Object> facturar(
            @PathVariable Long id,
            @Valid @RequestBody Facturar datos
    ) {
        var r = bloquearReserva(id);

        if (
            r.estado != Estado.CONFIRMADA &&
            r.estado != Estado.EN_CURSO &&
            r.estado != Estado.FINALIZADA
        ) {
            throw error(
                HttpStatus.CONFLICT,
                "Solo se factura una reserva pagada"
            );
        }

        if (r.folioPago == null) {
            throw error(
                HttpStatus.CONFLICT,
                "La reserva no tiene pago"
            );
        }

        if (r.folioFactura != null) {
            throw error(
                HttpStatus.CONFLICT,
                "La reserva ya está facturada"
            );
        }

        r.folioFactura = pagos.facturar(
            r.folioPago,
            datos.rfc(),
            datos.razonSocial()
        );

        reservas.saveAndFlush(r);

        return vista(r);
    }

    // CANCELACIONES

    @PostMapping("/reservas/{id}/cancelacion")
    @Transactional
    public Map<String, Object> cancelar(
            @PathVariable Long id
    ) {
        var r = bloquearReserva(id);

        if (r.estado == Estado.PENDIENTE) {
            r.estado = Estado.CANCELADA;
            return vista(r);
        }

        if (r.estado != Estado.CONFIRMADA) {
            throw error(
                HttpStatus.CONFLICT,
                "No se puede cancelar en este estado"
            );
        }

        pagos.reembolsar(r.folioPago);
        r.estado = Estado.CANCELADA;

        return vista(r);
    }

    // CHECK-IN

    @PostMapping("/reservas/{id}/check-in")
    @Transactional
    public Map<String, Object> checkin(
            @PathVariable Long id
    ) {
        var r = bloquearReserva(id);

        if (r.estado != Estado.CONFIRMADA) {
            throw error(
                HttpStatus.CONFLICT,
                "Check-in requiere reserva CONFIRMADA"
            );
        }

        r.estado = Estado.EN_CURSO;

        return vista(r);
    }

    // CHECK-OUT

    @PostMapping("/reservas/{id}/check-out")
    @Transactional
    public Map<String, Object> checkout(
            @PathVariable Long id
    ) {
        var r = bloquearReserva(id);

        if (r.estado != Estado.EN_CURSO) {
            throw error(
                HttpStatus.CONFLICT,
                "Check-out requiere reserva EN_CURSO"
            );
        }

        r.estado = Estado.FINALIZADA;

        return vista(r);
    }
}
