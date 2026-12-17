package cl.sanmarcos.atenciones.client;

import cl.sanmarcos.atenciones.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * Comunicación entre microservicios: ms-atenciones le pregunta a ms-citas por la cita y, al registrar la atención,
 * la marca como ATENDIDA. Reenvía el JWT del usuario, así ms-citas aplica sus propias reglas de acceso.
 * Se usa el cliente HTTP de Java (no HttpURLConnection) porque este último no soporta el método PATCH.
 */
@Component
public class CitasClient {

    /** Subconjunto de la respuesta de ms-citas que necesitamos. */
    public record CitaInfo(Long id, Long mascotaId, String mascotaNombre, Long duenoId, String estado) {}

    private final RestClient rest;

    public CitasClient(@Value("${app.citas.url}") String baseUrl) {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.rest = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public CitaInfo obtenerCita(Long citaId, String token) {
        try {
            CitaInfo info = rest.get()
                    .uri("/api/citas/{id}", citaId)
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .body(CitaInfo.class);
            if (info == null) {
                throw new ApiException(HttpStatus.BAD_GATEWAY, "Respuesta vacía del servicio de citas");
            }
            return info;
        } catch (HttpClientErrorException e) {
            throw traducir(e);
        } catch (ResourceAccessException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "El servicio de citas no está disponible");
        }
    }

    public void marcarAtendida(Long citaId, String token) {
        try {
            rest.patch()
                    .uri("/api/citas/{id}/atender", citaId)
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw traducir(e);
        } catch (ResourceAccessException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "El servicio de citas no está disponible");
        }
    }

    private ApiException traducir(HttpClientErrorException e) {
        int status = e.getStatusCode().value();
        if (status == 404) return new ApiException(HttpStatus.NOT_FOUND, "La cita indicada no existe");
        if (status == 403) return new ApiException(HttpStatus.FORBIDDEN, "No tienes acceso a esta cita");
        if (status == 401) return new ApiException(HttpStatus.UNAUTHORIZED, "Sesión inválida o expirada");
        if (status == 409) return new ApiException(HttpStatus.CONFLICT, "La cita no está en un estado que permita registrar la atención");
        return new ApiException(HttpStatus.BAD_GATEWAY, "Error al consultar el servicio de citas");
    }
}
