package ar.edu.utn.frba.ddsi.smartlife.client;

import ar.edu.utn.frba.ddsi.smartlife.dto.GeorefDTO.*;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * ╔══════════════════════════════════════════════════════════════════╗
 * ║  CLIENTE GEOREF — VERSIÓN RETROFIT (interfaz declarativa)       ║
 * ╠══════════════════════════════════════════════════════════════════╣
 * ║                                                                 ║
 * ║  COMPARACIÓN CON RestTemplate:                                  ║
 * ║                                                                 ║
 * ║  RestTemplate (imperativo):                                     ║
 * ║    String url = baseUrl + "/provincias?campos=id,nombre";       ║
 * ║    return restTemplate.getForObject(url, ProvinciasResponse);   ║
 * ║                                                                 ║
 * ║  Retrofit (declarativo):                                        ║
 * ║    @GET("provincias")                                           ║
 * ║    Call<ProvinciasResponse> listarProvincias(...);               ║
 * ║                                                                 ║
 * ║  → No armamos URLs manualmente.                                 ║
 * ║  → No invocamos restTemplate.getForObject().                    ║
 * ║  → Retrofit genera la implementación a partir de la interfaz.   ║
 * ║                                                                 ║
 * ║  Retrofit construye la URL así:                                 ║
 * ║    baseUrl + path del @GET + @Query params                      ║
 * ║    "https://apis.datos.gob.ar/georef/api/" + "provincias"       ║
 * ║       + "?campos=id,nombre,centroide"                           ║
 * ╚══════════════════════════════════════════════════════════════════╝
 */
public interface GeorefApi {

    /**
     * Lista las 24 provincias argentinas.
     * GET /provincias?campos=id,nombre,centroide
     */
    @GET("provincias")
    Call<ProvinciasResponse> listarProvincias(
            @Query("campos") String campos
    );

    /**
     * Lista municipios de una provincia, con paginación offset-based.
     * GET /municipios?provincia={id}&campos=...&inicio={offset}&max={limit}
     *
     * NOTA: Georef usa paginación offset (inicio/max), no page-based.
     */
    @GET("municipios")
    Call<MunicipiosResponse> listarMunicipios(
            @Query("provincia") String provinciaId,
            @Query("campos") String campos,
            @Query("max") int max
    );

    /**
     * Busca una provincia por nombre (normalización).
     * GET /provincias?nombre={nombre}
     *
     * Georef normaliza: "bs aires" → "Buenos Aires"
     */
    @GET("provincias")
    Call<ProvinciasResponse> buscarProvinciaPorNombre(
            @Query("nombre") String nombre
    );

    /**
     * Busca un municipio por nombre dentro de una provincia.
     * GET /municipios?nombre={nombre}&provincia={provinciaId}
     */
    @GET("municipios")
    Call<MunicipiosResponse> buscarMunicipio(
            @Query("nombre") String nombre,
            @Query("provincia") String provinciaId,
            @Query("campos") String campos
    );

    /**
     * Geolocalización inversa: coordenadas → provincia/depto/municipio.
     * GET /ubicacion?lat={lat}&lon={lon}
     */
    @GET("ubicacion")
    Call<UbicacionResponse> obtenerUbicacion(
            @Query("lat") double lat,
            @Query("lon") double lon
    );
}
