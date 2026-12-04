package mx.hotelcolibri;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

import mx.hotelcolibri.domain.*;
import mx.hotelcolibri.repository.*;

@SpringBootApplication
public class HotelApplication {

    public static void main(String[] args) {

        SpringApplication.run(
            HotelApplication.class,
            args
        );
    }

    @Bean
    CommandLineRunner inicializar(
            Habitaciones repositorio
    ) {

        return args -> {

            Habitacion[] habitaciones = {

                new Habitacion(
                    "101",
                    Tipo.SENCILLA,
                    1,
                    new BigDecimal("1200.00")
                ),

                new Habitacion(
                    "102",
                    Tipo.DOBLE,
                    2,
                    new BigDecimal("1800.00")
                ),

                new Habitacion(
                    "201",
                    Tipo.SUITE,
                    4,
                    new BigDecimal("3500.00")
                )
            };

            for (Habitacion habitacion : habitaciones) {

                if (!repositorio.existsByNumero(
                        habitacion.numero
                )) {

                    repositorio.save(habitacion);
                }
            }
        };
    }
}