package ar.edu.utn.frba.ddsi.smartlife.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTOs propios del City Service (no mapeados a APIs externas).
 */
public class CityServiceDTO {

    // ════════════════════════════════════════
    // REQUEST: lo que recibe nuestro endpoint
    // ════════════════════════════════════════

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegistroHogarRequest {
        @NotBlank(message = "El DNI es obligatorio")
        private String dni;

        @NotBlank(message = "El género es obligatorio (M/F)")
        private String genero;

        @NotBlank(message = "La provincia es obligatoria")
        private String provincia;

        @NotBlank(message = "El municipio es obligatorio")
        private String municipio;
    }

    // ════════════════════════════════════════
    // RESPONSE: lo que devuelve nuestro endpoint
    // ════════════════════════════════════════

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegistroHogarResponse {
        private String estado; // APROBADO, RECHAZADO, ERROR
        private String mensaje;
        private DatosCiudadano ciudadano;
        private DatosUbicacion ubicacion;
        private DatosClima clima;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DatosCiudadano {
        private String nombreCompleto;
        private String dni;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DatosUbicacion {
        private String provincia;
        private String municipio;
        private double latitud;
        private double longitud;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DatosClima {
        private double temperatura;
        private int humedad;
        private double viento;
        private String descripcion;
    }
}
