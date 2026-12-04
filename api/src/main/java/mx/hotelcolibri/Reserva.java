package mx.hotelcolibri;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity public class Reserva {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Habitacion habitacion;
 @ManyToOne(optional=false) public Huesped huesped;
 public LocalDate entrada,salida;
 public int numeroHuespedes;
 @Enumerated(EnumType.STRING) public Estado estado=Estado.PENDIENTE;
 @Column(precision=14,scale=2) public BigDecimal totalMXN;
 public String folioPago,monedaPagada,folioFactura;
 @Column(precision=14,scale=2) public BigDecimal montoPagado;
}
