package mx.hotelcolibri;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
public interface Reservas extends JpaRepository<Reserva,Long>{
 @Query("select count(r) from Reserva r where r.habitacion.id=:id and r.estado<>mx.hotelcolibri.Estado.CANCELADA and r.entrada<:salida and r.salida>:entrada") long traslapes(@Param("id") Long id,@Param("entrada") LocalDate entrada,@Param("salida") LocalDate salida);
}
