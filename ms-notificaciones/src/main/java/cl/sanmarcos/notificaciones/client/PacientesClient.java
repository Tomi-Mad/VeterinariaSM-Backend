package cl.sanmarcos.notificaciones.client;

import cl.sanmarcos.notificaciones.exception.ApiException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.util.List;

@Component
public class PacientesClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record VacunaInfo(Long id, Long mascotaId, String mascotaNombre, String nombre, LocalDate fechaProximaDosis) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MascotaInfo(Long id, String nombre, Long duenoId) {}

    private final RestClient rest;

    public PacientesClient(@Value("${app.pacientes.url}") String baseUrl) {
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(3000);
        f.setReadTimeout(8000);
        this.rest = RestClient.builder().baseUrl(baseUrl).requestFactory(f).build();
    }

    public List<VacunaInfo> vacunasPorVencer(int dias, String token) {
        try {
            List<VacunaInfo> r = rest.get()
                    .uri("/api/vacunas/por-vencer?dias={d}", dias)
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<VacunaInfo>>() {});
            return r == null ? List.of() : r;
        } catch (RestClientException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo consultar el servicio de pacientes");
        }
    }

    /** La vacuna no trae al dueño; se obtiene desde la mascota. */
    public MascotaInfo obtenerMascota(Long id, String token) {
        try {
            return rest.get()
                    .uri("/api/mascotas/{id}", id)
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .body(MascotaInfo.class);
        } catch (RestClientException e) {
            return null;
        }
    }
}
