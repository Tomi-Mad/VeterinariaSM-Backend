package cl.sanmarcos.atenciones.repository;

import cl.sanmarcos.atenciones.model.Atencion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AtencionRepository extends JpaRepository<Atencion, Long> {

    /** Historial completo, de la más reciente a la más antigua. */
    List<Atencion> findAllByOrderByFechaDescCreadoEnDesc();

    /** Historial de un dueño (solo sus mascotas). */
    List<Atencion> findByDuenoIdOrderByFechaDescCreadoEnDesc(Long duenoId);

    /** Para no registrar dos veces la atención de la misma cita. */
    boolean existsByCitaId(Long citaId);

    /** Rango de fechas para el reporte. */
    List<Atencion> findByFechaBetween(LocalDate desde, LocalDate hasta);
}
