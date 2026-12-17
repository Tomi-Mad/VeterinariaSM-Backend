package cl.sanmarcos.notificaciones.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Aviso para un dueño. La columna "clave" (única) identifica el hecho que originó el aviso
 * (p. ej. CITA:12:2026-12-17), de modo que generar los recordatorios dos veces no duplica nada.
 */
@Entity
@Table(name = "notificaciones",
        uniqueConstraints = @UniqueConstraint(name = "uk_notificacion_clave", columnNames = "clave"),
        indexes = @Index(name = "idx_notificacion_dueno", columnList = "duenoId, leida"))
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long duenoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoNotificacion tipo;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 500)
    private String mensaje;

    /** Id de la cita o de la vacuna que originó el aviso. */
    private Long referenciaId;

    @Column(nullable = false, length = 120)
    private String clave;

    @Column(nullable = false)
    private boolean leida = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime creadaEn = LocalDateTime.now();

    public Notificacion() {}

    public Notificacion(Long duenoId, TipoNotificacion tipo, String titulo, String mensaje, Long referenciaId, String clave) {
        this.duenoId = duenoId;
        this.tipo = tipo;
        this.titulo = titulo;
        this.mensaje = mensaje;
        this.referenciaId = referenciaId;
        this.clave = clave;
    }

    public Long getId() { return id; }
    public Long getDuenoId() { return duenoId; }
    public TipoNotificacion getTipo() { return tipo; }
    public String getTitulo() { return titulo; }
    public String getMensaje() { return mensaje; }
    public Long getReferenciaId() { return referenciaId; }
    public String getClave() { return clave; }
    public boolean isLeida() { return leida; }
    public void setLeida(boolean leida) { this.leida = leida; }
    public LocalDateTime getCreadaEn() { return creadaEn; }
}
