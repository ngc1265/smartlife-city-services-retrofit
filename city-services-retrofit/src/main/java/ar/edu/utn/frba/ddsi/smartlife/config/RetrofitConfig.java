package ar.edu.utn.frba.ddsi.smartlife.config;

import ar.edu.utn.frba.ddsi.smartlife.client.GeorefApi;
import ar.edu.utn.frba.ddsi.smartlife.client.OpenMeteoApi;
import ar.edu.utn.frba.ddsi.smartlife.client.RenaperApi;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

import java.util.concurrent.TimeUnit;

/**
 * ╔══════════════════════════════════════════════════════════════════╗
 * ║  CONFIGURACIÓN RETROFIT — Equivale a RestClientConfig          ║
 * ╠══════════════════════════════════════════════════════════════════╣
 * ║                                                                 ║
 * ║  Con RestTemplate:                                              ║
 * ║    @Bean RestTemplate restTemplate() { ... }                    ║
 * ║    → Un solo bean, todos los clients lo inyectan                ║
 * ║                                                                 ║
 * ║  Con Retrofit:                                                  ║
 * ║    Un Retrofit por cada API (distinta baseUrl)                  ║
 * ║    retrofit.create(GeorefApi.class) genera la implementación    ║
 * ║    → Cada interfaz se convierte en un bean inyectable           ║
 * ║                                                                 ║
 * ║  OkHttpClient es el "motor HTTP" debajo de Retrofit.            ║
 * ║  Equivale a configurar timeouts en RestTemplate.                ║
 * ╚══════════════════════════════════════════════════════════════════╝
 */
@Configuration
public class RetrofitConfig {

    @Value("${api.georef.base-url}")
    private String georefBaseUrl;

    @Value("${api.openmeteo.base-url}")
    private String openMeteoBaseUrl;

    @Value("${api.renaper.base-url}")
    private String renaperBaseUrl;

    /**
     * OkHttpClient compartido: configura timeouts y logging.
     *
     * El HttpLoggingInterceptor muestra en consola cada request/response,
     * igual que los log.info() que poníamos manualmente con RestTemplate.
     *
     * Niveles de logging:
     *   NONE    → nada
     *   BASIC   → método + URL + status code
     *   HEADERS → BASIC + headers
     *   BODY    → HEADERS + body completo (¡cuidado en producción!)
     */
    @Bean
    public OkHttpClient okHttpClient() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BASIC);

        return new OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build();
    }

    // ════════════════════════════════════════
    // Un bean por cada API externa
    // ════════════════════════════════════════

    /**
     * Cliente Georef: Retrofit toma la interfaz GeorefApi y genera
     * una clase que implementa todos los métodos automáticamente.
     *
     * Internamente hace lo mismo que nuestro GeorefClient con RestTemplate,
     * pero nosotros no escribimos ni una línea de código HTTP.
     */
    @Bean
    public GeorefApi georefApi(OkHttpClient client) {
        return buildRetrofit(georefBaseUrl, client).create(GeorefApi.class);
    }

    @Bean
    public OpenMeteoApi openMeteoApi(OkHttpClient client) {
        return buildRetrofit(openMeteoBaseUrl, client).create(OpenMeteoApi.class);
    }

    @Bean
    public RenaperApi renaperApi(OkHttpClient client) {
        return buildRetrofit(renaperBaseUrl, client).create(RenaperApi.class);
    }

    // ════════════════════════════════════════
    // Helper
    // ════════════════════════════════════════

    private Retrofit buildRetrofit(String baseUrl, OkHttpClient client) {
        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(JacksonConverterFactory.create(new ObjectMapper()))
                .build();
    }
}
