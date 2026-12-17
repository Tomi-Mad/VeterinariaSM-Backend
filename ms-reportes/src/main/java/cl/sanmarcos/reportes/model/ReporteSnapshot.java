package cl.sanmarcos.reportes.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Copia congelada de un reporte consolidado (el JSON completo queda en la BD propia de este servicio). */
@Entity
@Table(name = "reporte_snapshots")
public class ReporteSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false)
    private LocalDate desde;

    @Column(nullable = false)
    private LocalDate hasta;

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String contenidoJson;

    @Column(nullable = false, length = 150)
    private String creadoPor;

    @Column(nullable = false, updatable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    public ReporteSnapshot() {}

    public ReporteSnapshot(String titulo, LocalDate desde, LocalDate hasta, String contenidoJson, String creadoPor) {
        this.titulo = titulo;
        this.desde = desde;
        this.hasta = hasta;
        this.contenidoJson = contenidoJson;
        this.creadoPor = creadoPor;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public LocalDate getDesde() { return desde; }
    public LocalDate getHasta() { return hasta; }
    public String getContenidoJson() { return contenidoJson; }
    public String getCreadoPor() { return creadoPor; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}
