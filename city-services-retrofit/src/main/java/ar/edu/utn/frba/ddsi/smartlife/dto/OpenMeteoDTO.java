package ar.edu.utn.frba.ddsi.smartlife.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * DTOs para la API de Open-Meteo.
 * https://api.open-meteo.com/v1/forecast
 */
public class OpenMeteoDTO {

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ForecastResponse {
        private double latitude;
        private double longitude;
        private String timezone;

        @JsonProperty("current")
        private CurrentWeather current;

        @JsonProperty("daily")
        private DailyForecast daily;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CurrentWeather {
        private String time;

        @JsonProperty("temperature_2m")
        private double temperature;

        @JsonProperty("relative_humidity_2m")
        private int humidity;

        @JsonProperty("wind_speed_10m")
        private double windSpeed;

        @JsonProperty("weather_code")
        private int weatherCode;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DailyForecast {
        private List<String> time;

        @JsonProperty("weather_code")
        private List<Integer> weatherCode;

        @JsonProperty("temperature_2m_max")
        private List<Double> temperatureMax;

        @JsonProperty("temperature_2m_min")
        private List<Double> temperatureMin;
    }

    // ════════════════════════════════════════
    // Traducción de Weather Codes WMO
    // ════════════════════════════════════════

    public static String traducirWeatherCode(int code) {
        return switch (code) {
            case 0 -> "Despejado";
            case 1, 2, 3 -> "Parcialmente nublado";
            case 45, 48 -> "Niebla";
            case 51, 53, 55 -> "Llovizna";
            case 61, 63, 65 -> "Lluvia";
            case 66, 67 -> "Lluvia helada";
            case 71, 73, 75 -> "Nieve";
            case 77 -> "Granizo";
            case 80, 81, 82 -> "Chaparrones";
            case 85, 86 -> "Nevadas";
            case 95 -> "Tormenta eléctrica";
            case 96, 99 -> "Tormenta con granizo";
            default -> "Código desconocido (" + code + ")";
        };
    }
}
