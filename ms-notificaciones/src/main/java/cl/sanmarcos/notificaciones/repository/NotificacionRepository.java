package cl.sanmarcos.notificaciones.repository;

import cl.sanmarcos.notificaciones.model.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    boolean existsByClave(String clave);

    List<Notificacion> findAllByOrderByCreadaEnDesc();

    List<Notificacion> findByDuenoIdOrderByCreadaEnDesc(Long duenoId);

    long countByDuenoIdAndLeidaFalse(Long duenoId);

    @Modifying
    @Query("update Notificacion n set n.leida = true where n.duenoId = :duenoId and n.leida = false")
    int marcarTodasLeidas(Long duenoId);
}
