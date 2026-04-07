package ar.edu.utn.frba.ddsi.smartlife.client;

import ar.edu.utn.frba.ddsi.smartlife.dto.OpenMeteoDTO.*;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Cliente Open-Meteo — versión Retrofit.
 *
 * COMPARACIÓN:
 *   RestTemplate → armás la URL con UriComponentsBuilder, muchos .queryParam()
 *   Retrofit     → cada @Query es un parámetro del método, la URL se arma sola
 */
public interface OpenMeteoApi {

    /**
     * Consulta clima actual + pronóstico de N días.
     *
     * GET /forecast?latitude={lat}&longitude={lon}
     *     &current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code
     *     &daily=weather_code,temperature_2m_max,temperature_2m_min
     *     &forecast_days={days}&timezone=auto
     *
     * NOTA PARA LA CLASE:
     *   Los @Query con valores fijos los pasamos como defaults desde el Service.
     *   Retrofit no soporta valores default en la interfaz.
     */
    @GET("forecast")
    Call<ForecastResponse> obtenerClima(
            @Query("latitude") double latitude,
            @Query("longitude") double longitude,
            @Query("current") String currentParams,
            @Query("daily") String dailyParams,
            @Query("forecast_days") int forecastDays,
            @Query("timezone") String timezone
    );
}
