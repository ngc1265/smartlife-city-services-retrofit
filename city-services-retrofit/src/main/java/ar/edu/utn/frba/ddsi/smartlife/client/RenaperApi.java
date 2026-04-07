package ar.edu.utn.frba.ddsi.smartlife.client;

import ar.edu.utn.frba.ddsi.smartlife.dto.RenaperDTO.*;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * Cliente RENAPER (mock) — versión Retrofit.
 *
 * COMPARACIÓN:
 *   RestTemplate → restTemplate.postForObject(url, request, Response.class)
 *   Retrofit     → @POST + @Body, Retrofit serializa/deserializa automáticamente
 *
 * NOTA: @Body envía el objeto como JSON en el cuerpo del request.
 *       Retrofit usa el converter (Jackson) configurado en RetrofitConfig.
 */
public interface RenaperApi {

    /**
     * Valida identidad de un ciudadano.
     * POST /validar  { "dni": "...", "genero": "M" }
     */
    @POST("validar")
    Call<ValidacionResponse> validarIdentidad(@Body ValidacionRequest request);
}
