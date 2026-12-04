package mx.hotelcolibri.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import mx.hotelcolibri.domain.Huesped;

public interface Huespedes
        extends JpaRepository<Huesped, Long> {

    boolean existsByEmail(String email);
}