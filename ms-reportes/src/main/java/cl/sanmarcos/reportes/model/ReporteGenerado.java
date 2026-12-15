package cl.sanmarcos.reportes.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reportes_generados")
public class ReporteGenerado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String periodo;
    private Integer totalUsuarios;
    private Integer totalMascotas;
    private Integer totalCitas;
    private Integer citasPendientes;
    private Integer citasConfirmadas;
    private Integer citasAtendidas;
    private Integer citasCanceladas;
    private Integer totalAtenciones;
    private String observaciones;
    private LocalDateTime fechaGeneracion = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public Integer getTotalUsuarios() { return totalUsuarios; }
    public void setTotalUsuarios(Integer totalUsuarios) { this.totalUsuarios = totalUsuarios; }

    public Integer getTotalMascotas() { return totalMascotas; }
    public void setTotalMascotas(Integer totalMascotas) { this.totalMascotas = totalMascotas; }

    public Integer getTotalCitas() { return totalCitas; }
    public void setTotalCitas(Integer totalCitas) { this.totalCitas = totalCitas; }

    public Integer getCitasPendientes() { return citasPendientes; }
    public void setCitasPendientes(Integer citasPendientes) { this.citasPendientes = citasPendientes; }

    public Integer getCitasConfirmadas() { return citasConfirmadas; }
    public void setCitasConfirmadas(Integer citasConfirmadas) { this.citasConfirmadas = citasConfirmadas; }

    public Integer getCitasAtendidas() { return citasAtendidas; }
    public void setCitasAtendidas(Integer citasAtendidas) { this.citasAtendidas = citasAtendidas; }

    public Integer getCitasCanceladas() { return citasCanceladas; }
    public void setCitasCanceladas(Integer citasCanceladas) { this.citasCanceladas = citasCanceladas; }

    public Integer getTotalAtenciones() { return totalAtenciones; }
    public void setTotalAtenciones(Integer totalAtenciones) { this.totalAtenciones = totalAtenciones; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public LocalDateTime getFechaGeneracion() { return fechaGeneracion; }
    public void setFechaGeneracion(LocalDateTime fechaGeneracion) { this.fechaGeneracion = fechaGeneracion; }
}