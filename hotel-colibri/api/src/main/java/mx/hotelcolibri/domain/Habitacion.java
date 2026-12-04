package mx.hotelcolibri.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Habitacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true)
    public String numero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public Tipo tipo;

    public int capacidad;

    @Column(nullable = false, precision = 12, scale = 2)
    public BigDecimal precioNocheMXN;

    public boolean activa = true;

    public Habitacion() {
    }

    public Habitacion(
            String numero,
            Tipo tipo,
            int capacidad,
            BigDecimal precioNocheMXN
    ) {
        this.numero = numero;
        this.tipo = tipo;
        this.capacidad = capacidad;
        this.precioNocheMXN = precioNocheMXN;
    }
}