package cl.sanmarcos.atenciones.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Una atención es el servicio que la clínica efectivamente prestó a una mascota: qué se hizo, quién lo hizo y cuándo.
 * El detalle clínico (diagnóstico, vacunas, recetas, exámenes) vive en ms-pacientes; aquí queda el registro del servicio
 * prestado, que alimenta los reportes de la clínica. Si el servicio venía de una cita, se guarda su id (citaId).
 */
@Entity
@Table(name = "atenciones",
        uniqueConstraints = @UniqueConstraint(name = "uk_atencion_cita", columnNames = "citaId"),
        indexes = {
                @Index(name = "idx_atencion_dueno", columnList = "duenoId"),
                @Index(name = "idx_atencion_fecha", columnList = "fecha")
        })
public class Atencion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Cita de origen (ms-citas). Nulo si el paciente llegó sin cita. Una cita solo puede tener una atención. */
    private Long citaId;

    @Column(nullable = false)
    private Long mascotaId;

    @Column(nullable = false, length = 80)
    private String mascotaNombre;

    @Column(nullable = false)
    private Long duenoId;

    @Column(nullable = false)
    private Long veterinarioId;

    @Column(nullable = false, length = 120)
    private String veterinarioEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoAtencion tipo;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    /** Solo para CONTROL_PESO. */
    @Column(precision = 5, scale = 2)
    private BigDecimal pesoKg;

    @Column(nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @PrePersist
    protected void alCrear() {
        this.creadoEn = LocalDateTime.now();
        if (this.fecha == null) {
            this.fecha = LocalDate.now();
        }
    }

    public Long getId() { return id; }
    public Long getCitaId() { return citaId; }
    public void setCitaId(Long citaId) { this.citaId = citaId; }
    public Long getMascotaId() { return mascotaId; }
    public void setMascotaId(Long mascotaId) { this.mascotaId = mascotaId; }
    public String getMascotaNombre() { return mascotaNombre; }
    public void setMascotaNombre(String mascotaNombre) { this.mascotaNombre = mascotaNombre; }
    public Long getDuenoId() { return duenoId; }
    public void setDuenoId(Long duenoId) { this.duenoId = duenoId; }
    public Long getVeterinarioId() { return veterinarioId; }
    public void setVeterinarioId(Long veterinarioId) { this.veterinarioId = veterinarioId; }
    public String getVeterinarioEmail() { return veterinarioEmail; }
    public void setVeterinarioEmail(String veterinarioEmail) { this.veterinarioEmail = veterinarioEmail; }
    public TipoAtencion getTipo() { return tipo; }
    public void setTipo(TipoAtencion tipo) { this.tipo = tipo; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public BigDecimal getPesoKg() { return pesoKg; }
    public void setPesoKg(BigDecimal pesoKg) { this.pesoKg = pesoKg; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}
