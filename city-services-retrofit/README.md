# SmartLife City Services — Versión Retrofit

Versión alternativa del City Service que reemplaza **RestTemplate** por **Retrofit** (Square).

## Comparación rápida

| Aspecto | RestTemplate | Retrofit |
|---------|-------------|----------|
| **Estilo** | Imperativo (armás URLs, invocás métodos) | Declarativo (definís interfaces, Retrofit implementa) |
| **Definir un GET** | `restTemplate.getForObject(url, Clase.class)` | `@GET("path") Call<Clase> metodo(@Query...)` |
| **Definir un POST** | `restTemplate.postForObject(url, body, Clase.class)` | `@POST("path") Call<Clase> metodo(@Body ...)` |
| **Construir URLs** | Manual con `UriComponentsBuilder` | Automático: `baseUrl + @GET path + @Query params` |
| **Manejo de errores HTTP** | Lanza excepciones (`HttpClientErrorException`) | Devuelve `Response<T>` con `.isSuccessful()` |
| **Errores de red** | Lanza `ResourceAccessException` | Lanza `IOException` |
| **Logging** | Manual con `log.info()` en cada cliente | Automático con `HttpLoggingInterceptor` |
| **Beans necesarios** | 1 `RestTemplate` + N clases `@Component` clientes | N beans de interfaces (1 por API) |
| **Dependencias** | Ya viene con Spring Web | Agregar `retrofit2` + `converter-jackson` + `okhttp3` |
| **Motor HTTP** | `HttpURLConnection` (JDK) | OkHttp (más moderno, connection pooling) |
| **Async nativo** | No (necesitás `AsyncRestTemplate` deprecated) | Sí: `.enqueue()` en lugar de `.execute()` |

## Estructura del proyecto

```
src/main/java/.../smartlife/
├── client/                        ← INTERFACES Retrofit (antes eran clases)
│   ├── GeorefApi.java             ← @GET / @Query → reemplaza GeorefClient
│   ├── OpenMeteoApi.java          ← @GET / @Query → reemplaza OpenMeteoClient
│   └── RenaperApi.java            ← @POST / @Body → reemplaza RenaperClient
├── config/
│   ├── RetrofitConfig.java        ← Crea los beans (antes: RestClientConfig)
│   └── GlobalExceptionHandler.java
├── dto/                           ← Iguales a la versión RestTemplate
├── service/
│   └── CityService.java          ← Orquestador (usa .execute().body())
├── controller/
│   └── CityController.java       ← Mismos endpoints
└── mock/
    └── MockRenaperController.java ← Igual
```

## Cómo correr

```bash
./mvnw spring-boot:run
```

Probar con Postman (misma colección que la versión RestTemplate):

```
GET  http://localhost:8080/city-services/provincias
GET  http://localhost:8080/city-services/clima?lat=-34.61&lon=-58.38
POST http://localhost:8080/city-services/hogares/registrar
     Body: { "dni": "30123456", "genero": "M", "provincia": "buenos aires", "municipio": "lanús" }
```

## Puntos clave para discutir en clase

1. **¿Cuándo usar cada uno?** RestTemplate es más simple para demos rápidas. Retrofit brilla cuando tenés muchos endpoints y querés interfaces limpias.
2. **Retrofit no es de Spring.** Viene del mundo Android (Square). Podés usarlo en cualquier proyecto Java, no solo Spring.
3. **OkHttp vs HttpURLConnection.** Retrofit usa OkHttp por debajo, que tiene connection pooling, compresión GZIP automática, y mejor manejo de HTTP/2.
4. **`.execute()` vs `.enqueue()`.** En esta demo usamos `.execute()` (sincrónico). `.enqueue()` es asincrónico con callbacks — útil para no bloquear threads.
