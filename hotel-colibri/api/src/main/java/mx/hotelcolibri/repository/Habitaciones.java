package mx.hotelcolibri.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import mx.hotelcolibri.domain.*;

import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface Habitaciones
        extends JpaRepository<Habitacion, Long> {

    boolean existsByNumero(String numero);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM Habitacion h WHERE h.id = :id")
    Optional<Habitacion> bloquear(
            @Param("id") Long id
    );
}