package mx.hotelcolibri;
import org.springframework.data.jpa.repository.JpaRepository;
public interface Huespedes extends JpaRepository<Huesped,Long>{boolean existsByEmail(String email);}
