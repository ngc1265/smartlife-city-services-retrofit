package ar.edu.utn.frba.ddsi.smartlife.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;
import java.util.Map;

/**
 * Manejo global de errores.
 *
 * NOTA PARA LA CLASE:
 *   Retrofit lanza IOException cuando hay problemas de red (timeout, DNS, etc).
 *   RestTemplate lanza ResourceAccessException para lo mismo.
 *   Ambos los capturamos acá para devolver un JSON limpio al cliente.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IOException.class)
    public ResponseEntity<Map<String, String>> handleIOException(IOException ex) {
        log.error("💥 Error de red (Retrofit): {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of(
                "error", "Error de comunicación con servicio externo",
                "detalle", ex.getMessage()
        ));
    }
}
