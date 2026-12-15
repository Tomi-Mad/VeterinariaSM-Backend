package cl.sanmarcos.reportes.repository;

import cl.sanmarcos.reportes.model.ReporteGenerado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReporteRepository extends JpaRepository<ReporteGenerado, Long> {
}