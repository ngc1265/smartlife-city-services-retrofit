package ar.edu.utn.frba.ddsi.smartlife.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * DTOs para la API de Georef Argentina.
 * https://apis.datos.gob.ar/georef/
 *
 * @JsonIgnoreProperties(ignoreUnknown = true)
 *   → La API devuelve muchos campos; solo mapeamos los que necesitamos.
 *     Sin esta anotación, Jackson lanzaría UnrecognizedPropertyException.
 */
public class GeorefDTO {

    // ════════════════════════════════════════
    // PROVINCIAS
    // ════════════════════════════════════════

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ProvinciasResponse {
        private List<Provincia> provincias;
        private int cantidad;
        private int total;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Provincia {
        private String id;
        private String nombre;
        private Centroide centroide;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Centroide {
        private double lat;
        private double lon;
    }

    // ════════════════════════════════════════
    // MUNICIPIOS
    // ════════════════════════════════════════

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MunicipiosResponse {
        private List<Municipio> municipios;
        private int cantidad;
        private int total;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Municipio {
        private String id;
        private String nombre;
        private Centroide centroide;
        private ProvinciaResumen provincia;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ProvinciaResumen {
        private String id;
        private String nombre;
    }

    // ════════════════════════════════════════
    // UBICACIÓN (geolocalización inversa)
    // ════════════════════════════════════════

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class UbicacionResponse {
        private Ubicacion ubicacion;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Ubicacion {
        private double lat;
        private double lon;
        private Provincia provincia;
        private Departamento departamento;
        private Municipio municipio;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Departamento {
        private String id;
        private String nombre;
    }
}
