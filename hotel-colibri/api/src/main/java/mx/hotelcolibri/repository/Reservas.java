package mx.hotelcolibri.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import mx.hotelcolibri.domain.*;

import jakarta.persistence.LockModeType;

import java.time.LocalDate;
import java.util.Optional;

public interface Reservas
        extends JpaRepository<Reserva, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reserva r WHERE r.id = :id")
    Optional<Reserva> bloquear(
            @Param("id") Long id
    );

    @Query("""
        SELECT COUNT(r)
        FROM Reserva r
        WHERE r.habitacion.id = :id
        AND r.estado <> mx.hotelcolibri.domain.Estado.CANCELADA
        AND r.entrada < :salida
        AND r.salida > :entrada
        """)
    long traslapes(
            @Param("id") Long id,
            @Param("entrada") LocalDate entrada,
            @Param("salida") LocalDate salida
    );
}