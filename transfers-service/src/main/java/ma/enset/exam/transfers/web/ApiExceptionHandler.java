package ma.enset.exam.transfers.web;

import ma.enset.exam.transfers.exception.BeneficiaryServiceUnavailableException;
import ma.enset.exam.transfers.exception.BusinessException;
import ma.enset.exam.transfers.exception.IllegalTransferStateException;
import ma.enset.exam.transfers.exception.TransferNotFoundException;
import ma.enset.exam.transfers.exception.UnknownBeneficiaryException;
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

    @ExceptionHandler(UnknownBeneficiaryException.class)
    public ResponseEntity<Map<String, String>> unknown(UnknownBeneficiaryException exception) {
        return error(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(TransferNotFoundException.class)
    public ResponseEntity<Map<String, String>> missing(TransferNotFoundException exception) {
        return error(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(BeneficiaryServiceUnavailableException.class)
    public ResponseEntity<Map<String, String>> unavailable(BeneficiaryServiceUnavailableException exception) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage());
    }

    @ExceptionHandler(IllegalTransferStateException.class)
    public ResponseEntity<Map<String, String>> conflict(IllegalTransferStateException exception) {
        return error(HttpStatus.CONFLICT, exception.getMessage());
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
            if (current instanceof UnknownBeneficiaryException unknown) {
                return unknown(unknown);
            }
            if (current instanceof TransferNotFoundException missing) {
                return missing(missing);
            }
            if (current instanceof BeneficiaryServiceUnavailableException unavailable) {
                return unavailable(unavailable);
            }
            if (current instanceof IllegalTransferStateException conflict) {
                return conflict(conflict);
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
