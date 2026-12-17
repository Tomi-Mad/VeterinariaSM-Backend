package cl.sanmarcos.notificaciones.client;

import cl.sanmarcos.notificaciones.exception.ApiException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;

@Component
public class CitasClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CitaInfo(Long id, Long mascotaId, String mascotaNombre, Long duenoId,
                           LocalDate fecha, String hora, String motivo, String estado) {}

    private final RestClient rest;

    public CitasClient(@Value("${app.citas.url}") String baseUrl) {
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(3000);
        f.setReadTimeout(8000);
        this.rest = RestClient.builder().baseUrl(baseUrl).requestFactory(f).build();
    }

    /** Citas CONFIRMADAS de una fecha (el personal ve todas las de la clínica). */
    public List<CitaInfo> confirmadasDelDia(LocalDate fecha, String token) {
        try {
            List<CitaInfo> r = rest.get()
                    .uri("/api/citas?estado=CONFIRMADA&fecha={f}", fecha.toString())
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<CitaInfo>>() {});
            return r == null ? List.of() : r;
        } catch (RestClientException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo consultar el servicio de citas");
        }
    }
}
