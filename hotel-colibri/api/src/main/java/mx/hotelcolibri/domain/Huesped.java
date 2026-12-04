package mx.hotelcolibri.domain;

import jakarta.persistence.*;

@Entity
public class Huesped {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String nombre;

    @Column(nullable = false, unique = true)
    public String email;

    public String telefono;

    public Huesped() {
    }
}