package ar.edu.utn.frba.ddsi.smartlife.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTOs para el servicio RENAPER (mock).
 */
public class RenaperDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidacionRequest {
        private String dni;
        private String genero; // "M" o "F"
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ValidacionResponse {
        private boolean valido;
        private String nombre;
        private String apellido;
        private String dni;
        private String genero;
        private String fechaNacimiento;
        private String mensaje;
    }
}
