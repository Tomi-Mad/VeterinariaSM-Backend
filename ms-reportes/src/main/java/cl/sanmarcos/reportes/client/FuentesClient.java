package cl.sanmarcos.reportes.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.Map;

/**
 * Consulta los reportes que ya calculan los otros microservicios (cada uno es dueño de sus datos).
 * ms-reportes no tiene acceso a sus bases: solo los combina. Siempre reenvía el JWT del usuario.
 * Lanza RuntimeException si el servicio no responde; el llamador decide cómo degradar.
 */
@Component
public class FuentesClient {

    private static final ParameterizedTypeReference<Map<String, Object>> MAPA = new ParameterizedTypeReference<>() {};

    private final RestClient pacientes;
    private final RestClient citas;
    private final RestClient atenciones;

    public FuentesClient(@Value("${app.pacientes.url}") String urlPacientes,
                         @Value("${app.citas.url}") String urlCitas,
                         @Value("${app.atenciones.url}") String urlAtenciones) {
        this.pacientes = crear(urlPacientes);
        this.citas = crear(urlCitas);
        this.atenciones = crear(urlAtenciones);
    }

    private static RestClient crear(String baseUrl) {
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(3000);
        f.setReadTimeout(8000);
        return RestClient.builder().baseUrl(baseUrl).requestFactory(f).build();
    }

    public Map<String, Object> pacientes(LocalDate desde, LocalDate hasta, String token) {
        return pedir(pacientes, "/api/reportes/resumen", desde, hasta, token);
    }

    public Map<String, Object> citas(LocalDate desde, LocalDate hasta, String token) {
        return pedir(citas, "/api/citas/reporte", desde, hasta, token);
    }

    public Map<String, Object> atenciones(LocalDate desde, LocalDate hasta, String token) {
        return pedir(atenciones, "/api/atenciones/reporte", desde, hasta, token);
    }

    private Map<String, Object> pedir(RestClient rest, String path, LocalDate desde, LocalDate hasta, String token) {
        return rest.get()
                .uri(b -> b.path(path).queryParam("desde", desde).queryParam("hasta", hasta).build())
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(MAPA);
    }
}
