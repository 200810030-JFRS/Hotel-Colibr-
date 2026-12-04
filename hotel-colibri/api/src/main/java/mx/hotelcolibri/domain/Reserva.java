package mx.hotelcolibri.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(
        optional = false,
        fetch = FetchType.EAGER
    )
    public Habitacion habitacion;

    @ManyToOne(
        optional = false,
        fetch = FetchType.EAGER
    )
    public Huesped huesped;

    public LocalDate entrada;

    public LocalDate salida;

    public int numeroHuespedes;

    @Enumerated(EnumType.STRING)
    public Estado estado = Estado.PENDIENTE;

    @Column(precision = 14, scale = 2)
    public BigDecimal totalMXN;

    public String folioPago;

    public String monedaPagada;

    public String folioFactura;

    @Column(precision = 14, scale = 2)
    public BigDecimal montoPagado;
}