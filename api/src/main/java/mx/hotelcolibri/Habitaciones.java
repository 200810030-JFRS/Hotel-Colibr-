package mx.hotelcolibri;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import java.util.Optional;
public interface Habitaciones extends JpaRepository<Habitacion,Long>{
 boolean existsByNumero(String numero);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select h from Habitacion h where h.id=:id") Optional<Habitacion> bloquear(@org.springframework.data.repository.query.Param("id") Long id);
}
