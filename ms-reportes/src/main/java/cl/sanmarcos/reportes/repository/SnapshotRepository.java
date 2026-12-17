package cl.sanmarcos.reportes.repository;

import cl.sanmarcos.reportes.model.ReporteSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SnapshotRepository extends JpaRepository<ReporteSnapshot, Long> {
    List<ReporteSnapshot> findAllByOrderByCreadoEnDesc();
}
