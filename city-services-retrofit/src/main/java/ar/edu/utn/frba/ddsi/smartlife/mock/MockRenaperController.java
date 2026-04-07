package ar.edu.utn.frba.ddsi.smartlife.mock;

import ar.edu.utn.frba.ddsi.smartlife.dto.RenaperDTO.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Mock del RENAPER — simula la API de validación de identidad.
 * DNIs de prueba: 30123456 (M), 27654321 (F), 35111222 (M), 99999999 (inválido)
 */
@Slf4j
@RestController
@RequestMapping("/mock-renaper")
public class MockRenaperController {

    private static final Map<String, ValidacionResponse> CIUDADANOS = Map.of(
            "30123456-M", crearCiudadano(true, "Juan", "Pérez", "30123456", "M", "1983-05-15"),
            "27654321-F", crearCiudadano(true, "María", "González", "27654321", "F", "1979-11-20"),
            "35111222-M", crearCiudadano(true, "Carlos", "López", "35111222", "M", "1990-03-08")
    );

    @PostMapping("/validar")
    public ResponseEntity<ValidacionResponse> validar(@RequestBody ValidacionRequest request) {
        log.info("🏛️ [MOCK-RENAPER] Validando DNI={} género={}", request.getDni(), request.getGenero());

        String key = request.getDni() + "-" + request.getGenero();
        ValidacionResponse resp = CIUDADANOS.get(key);

        if (resp != null) {
            log.info("🏛️ [MOCK-RENAPER] ✅ Ciudadano encontrado: {} {}", resp.getNombre(), resp.getApellido());
            return ResponseEntity.ok(resp);
        }

        ValidacionResponse rechazado = new ValidacionResponse();
        rechazado.setValido(false);
        rechazado.setMensaje("Ciudadano no encontrado o datos incorrectos");
        rechazado.setDni(request.getDni());
        log.warn("🏛️ [MOCK-RENAPER] ❌ DNI {} no encontrado", request.getDni());
        return ResponseEntity.ok(rechazado);
    }

    private static ValidacionResponse crearCiudadano(
            boolean valido, String nombre, String apellido,
            String dni, String genero, String fechaNac) {
        ValidacionResponse r = new ValidacionResponse();
        r.setValido(valido);
        r.setNombre(nombre);
        r.setApellido(apellido);
        r.setDni(dni);
        r.setGenero(genero);
        r.setFechaNacimiento(fechaNac);
        r.setMensaje("Identidad verificada");
        return r;
    }
}
