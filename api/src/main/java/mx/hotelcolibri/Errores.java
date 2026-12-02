package mx.hotelcolibri;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.dao.DataIntegrityViolationException;
@RestControllerAdvice public class Errores {
 @ExceptionHandler(DataIntegrityViolationException.class) public ProblemDetail conflicto(){return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,"Los datos entran en conflicto con un registro existente.");}
}
