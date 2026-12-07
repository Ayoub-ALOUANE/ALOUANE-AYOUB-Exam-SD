package ma.enset.exam.beneficiaries.web;

import ma.enset.exam.beneficiaries.exception.BeneficiaryNotFoundException;
import ma.enset.exam.beneficiaries.exception.BusinessException;
import ma.enset.exam.beneficiaries.exception.DuplicateRibException;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.queryhandling.QueryExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.concurrent.CompletionException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(DuplicateRibException.class)
    public ResponseEntity<Map<String, String>> duplicate(DuplicateRibException exception) {
        return error(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(BeneficiaryNotFoundException.class)
    public ResponseEntity<Map<String, String>> missing(BeneficiaryNotFoundException exception) {
        return error(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, String>> business(BusinessException exception) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> invalid(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + " est obligatoire")
                .orElse("Requête invalide");
        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler({CommandExecutionException.class, QueryExecutionException.class, CompletionException.class})
    public ResponseEntity<Map<String, String>> axon(RuntimeException exception) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof DuplicateRibException duplicate) {
                return duplicate(duplicate);
            }
            if (current instanceof BeneficiaryNotFoundException missing) {
                return missing(missing);
            }
            if (current instanceof BusinessException business) {
                return business(business);
            }
            current = current.getCause();
        }
        return error(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }
}
