package ar.edu.utn.frba.ddsi.smartlife.service;

import ar.edu.utn.frba.ddsi.smartlife.client.GeorefApi;
import ar.edu.utn.frba.ddsi.smartlife.client.OpenMeteoApi;
import ar.edu.utn.frba.ddsi.smartlife.client.RenaperApi;
import ar.edu.utn.frba.ddsi.smartlife.dto.CityServiceDTO.*;
import ar.edu.utn.frba.ddsi.smartlife.dto.GeorefDTO.*;
import ar.edu.utn.frba.ddsi.smartlife.dto.OpenMeteoDTO;
import ar.edu.utn.frba.ddsi.smartlife.dto.OpenMeteoDTO.*;
import ar.edu.utn.frba.ddsi.smartlife.dto.RenaperDTO.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import retrofit2.Response;

import java.io.IOException;

/**
 * Orquestador del flujo de registro de hogar.
 * Patrón Facade: RENAPER → Georef → Open-Meteo (fail-fast).
 *
 * ╔══════════════════════════════════════════════════════════════════╗
 * ║  DIFERENCIA CLAVE CON RestTemplate:                             ║
 * ║                                                                 ║
 * ║  RestTemplate lanza excepciones HTTP (HttpClientErrorException) ║
 * ║  Retrofit devuelve Response<T> con .isSuccessful() y .body()    ║
 * ║                                                                 ║
 * ║  RestTemplate:                                                  ║
 * ║    try {                                                        ║
 * ║      response = restTemplate.getForObject(url, Clase.class);    ║
 * ║    } catch (HttpClientErrorException e) { ... }                 ║
 * ║                                                                 ║
 * ║  Retrofit:                                                      ║
 * ║    Response<Clase> response = api.metodo().execute();            ║
 * ║    if (!response.isSuccessful()) { ... }                        ║
 * ║    Clase body = response.body();                                ║
 * ║                                                                 ║
 * ║  → Retrofit NO lanza excepción por 4xx/5xx.                     ║
 * ║  → Es más explícito: siempre chequeás el resultado.             ║
 * ╚══════════════════════════════════════════════════════════════════╝
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CityService {

    private final GeorefApi georefApi;
    private final OpenMeteoApi openMeteoApi;
    private final RenaperApi renaperApi;

    /**
     * Registra un hogar orquestando 3 APIs en secuencia fail-fast.
     */
    public RegistroHogarResponse registrarHogar(RegistroHogarRequest request) {

        try {
            // ════════════════════════════════════════
            // PASO 1: Validar identidad (RENAPER)
            // ════════════════════════════════════════
            log.info("🔐 Paso 1: Validando identidad DNI={}", request.getDni());

            Response<ValidacionResponse> renaperResp = renaperApi
                    .validarIdentidad(new ValidacionRequest(request.getDni(), request.getGenero()))
                    .execute();  // ← .execute() = llamada SINCRÓNICA

            if (!renaperResp.isSuccessful() || renaperResp.body() == null) {
                return buildError("RECHAZADO", "Error al conectar con RENAPER");
            }

            ValidacionResponse ciudadano = renaperResp.body();
            if (!ciudadano.isValido()) {
                // FAIL-FAST: no seguimos con Georef ni Open-Meteo
                log.warn("❌ RENAPER rechazó al ciudadano: {}", ciudadano.getMensaje());
                return buildError("RECHAZADO", ciudadano.getMensaje());
            }
            log.info("✅ RENAPER OK: {} {}", ciudadano.getNombre(), ciudadano.getApellido());

            // ════════════════════════════════════════
            // PASO 2: Normalizar ubicación (Georef)
            // ════════════════════════════════════════
            log.info("📍 Paso 2: Normalizando ubicación '{} / {}'",
                    request.getProvincia(), request.getMunicipio());

            // 2a. Buscar provincia por nombre
            Response<ProvinciasResponse> provResp = georefApi
                    .buscarProvinciaPorNombre(request.getProvincia())
                    .execute();

            if (!provResp.isSuccessful() || provResp.body() == null
                    || provResp.body().getProvincias().isEmpty()) {
                return buildError("ERROR", "Provincia no encontrada: " + request.getProvincia());
            }

            Provincia provincia = provResp.body().getProvincias().get(0);

            // 2b. Buscar municipio dentro de esa provincia
            Response<MunicipiosResponse> muniResp = georefApi
                    .buscarMunicipio(request.getMunicipio(), provincia.getId(),
                            "id,nombre,centroide,provincia.nombre")
                    .execute();

            if (!muniResp.isSuccessful() || muniResp.body() == null
                    || muniResp.body().getMunicipios().isEmpty()) {
                return buildError("ERROR", "Municipio no encontrado: " + request.getMunicipio());
            }

            Municipio municipio = muniResp.body().getMunicipios().get(0);
            double lat = municipio.getCentroide().getLat();
            double lon = municipio.getCentroide().getLon();
            log.info("✅ Georef OK: {} ({}, {}) en {}",
                    municipio.getNombre(), lat, lon, provincia.getNombre());

            // ════════════════════════════════════════
            // PASO 3: Consultar clima (Open-Meteo)
            // ════════════════════════════════════════
            log.info("🌤️ Paso 3: Consultando clima en ({}, {})", lat, lon);

            Response<ForecastResponse> climaResp = openMeteoApi.obtenerClima(
                    lat, lon,
                    "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code",
                    "weather_code,temperature_2m_max,temperature_2m_min",
                    3, "auto"
            ).execute();

            DatosClima datosClima = null;
            if (climaResp.isSuccessful() && climaResp.body() != null) {
                CurrentWeather current = climaResp.body().getCurrent();
                datosClima = DatosClima.builder()
                        .temperatura(current.getTemperature())
                        .humedad(current.getHumidity())
                        .viento(current.getWindSpeed())
                        .descripcion(OpenMeteoDTO.traducirWeatherCode(current.getWeatherCode()))
                        .build();
                log.info("✅ Open-Meteo OK: {}°C, {}",
                        current.getTemperature(),
                        OpenMeteoDTO.traducirWeatherCode(current.getWeatherCode()));
            }

            // ════════════════════════════════════════
            // RESULTADO: Combinar datos de las 3 fuentes
            // ════════════════════════════════════════
            return RegistroHogarResponse.builder()
                    .estado("APROBADO")
                    .mensaje("Hogar registrado exitosamente")
                    .ciudadano(DatosCiudadano.builder()
                            .nombreCompleto(ciudadano.getNombre() + " " + ciudadano.getApellido())
                            .dni(ciudadano.getDni())
                            .build())
                    .ubicacion(DatosUbicacion.builder()
                            .provincia(provincia.getNombre())
                            .municipio(municipio.getNombre())
                            .latitud(lat)
                            .longitud(lon)
                            .build())
                    .clima(datosClima)
                    .build();

        } catch (IOException e) {
            log.error("💥 Error de red al orquestar: {}", e.getMessage());
            return buildError("ERROR", "Error de comunicación: " + e.getMessage());
        }
    }

    private RegistroHogarResponse buildError(String estado, String mensaje) {
        return RegistroHogarResponse.builder()
                .estado(estado)
                .mensaje(mensaje)
                .build();
    }
}
