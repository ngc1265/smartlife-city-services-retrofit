package ar.edu.utn.frba.ddsi.smartlife.controller;

import ar.edu.utn.frba.ddsi.smartlife.client.GeorefApi;
import ar.edu.utn.frba.ddsi.smartlife.client.OpenMeteoApi;
import ar.edu.utn.frba.ddsi.smartlife.dto.CityServiceDTO.*;
import ar.edu.utn.frba.ddsi.smartlife.dto.GeorefDTO.*;
import ar.edu.utn.frba.ddsi.smartlife.dto.OpenMeteoDTO.*;
import ar.edu.utn.frba.ddsi.smartlife.service.CityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * Controller REST — mismos endpoints que la versión RestTemplate.
 *
 * La diferencia está en cómo se invocan los clientes:
 *   RestTemplate: georefClient.listarProvincias()  → método propio
 *   Retrofit:     georefApi.listarProvincias(...).execute().body()
 */
@RestController
@RequestMapping("/city-services")
@RequiredArgsConstructor
public class CityController {

    private final CityService cityService;
    private final GeorefApi georefApi;
    private final OpenMeteoApi openMeteoApi;

    // ════════════════════════════════════════
    // GEOREF: Provincias y Municipios
    // ════════════════════════════════════════

    @GetMapping("/provincias")
    public ResponseEntity<ProvinciasResponse> listarProvincias() throws IOException {
        return ResponseEntity.ok(
                georefApi.listarProvincias("id,nombre,centroide").execute().body()
        );
    }

    @GetMapping("/provincias/{provinciaId}/municipios")
    public ResponseEntity<MunicipiosResponse> listarMunicipios(
            @PathVariable String provinciaId) throws IOException {
        return ResponseEntity.ok(
                georefApi.listarMunicipios(provinciaId,
                        "id,nombre,centroide,provincia.nombre", 100).execute().body()
        );
    }

    @GetMapping("/ubicacion")
    public ResponseEntity<UbicacionResponse> geolocalizacion(
            @RequestParam double lat, @RequestParam double lon) throws IOException {
        return ResponseEntity.ok(
                georefApi.obtenerUbicacion(lat, lon).execute().body()
        );
    }

    // ════════════════════════════════════════
    // OPEN-METEO: Clima
    // ════════════════════════════════════════

    @GetMapping("/clima")
    public ResponseEntity<ForecastResponse> consultarClima(
            @RequestParam double lat, @RequestParam double lon) throws IOException {
        return ResponseEntity.ok(
                openMeteoApi.obtenerClima(lat, lon,
                        "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code",
                        "weather_code,temperature_2m_max,temperature_2m_min",
                        3, "auto").execute().body()
        );
    }

    // ════════════════════════════════════════
    // ORQUESTACIÓN: Registro de Hogar
    // ════════════════════════════════════════

    @PostMapping("/hogares/registrar")
    public ResponseEntity<RegistroHogarResponse> registrarHogar(
            @Valid @RequestBody RegistroHogarRequest request) {
        return ResponseEntity.ok(cityService.registrarHogar(request));
    }
}
