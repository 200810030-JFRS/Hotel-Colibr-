package mx.hotelcolibri;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import java.math.BigDecimal;
@SpringBootApplication
public class HotelApplication {
 public static void main(String[] args){SpringApplication.run(HotelApplication.class,args);}
 @Bean CommandLineRunner inicializar(Habitaciones repo){return args->{ for(var h: new Habitacion[]{new Habitacion("101",Tipo.SENCILLA,1,new BigDecimal("1200")),new Habitacion("102",Tipo.DOBLE,2,new BigDecimal("1800")),new Habitacion("201",Tipo.SUITE,4,new BigDecimal("3500"))}) if(!repo.existsByNumero(h.numero))repo.save(h);};}
}
