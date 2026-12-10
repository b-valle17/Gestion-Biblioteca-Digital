package com.gbd.svc_prestamos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "prestamos")
public class Prestamo {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    private String id;

    @NotBlank(message = "El ISBN del libro es obligatorio")
    @Column(name = "isbn", nullable = false)
    private String isbn;

    @NotBlank(message = "El ID del miembro es obligatorio")
    @Column(name = "miembro_id", nullable = false)
    private String miembroId;

    @Column(name = "fecha_prestamo", nullable = false)
    private String fechaPrestamo;

    @Column(name = "fecha_devolucion_estimada", nullable = false)
    private String fechaDevolucionEstimada;

    @Column(name = "fecha_devolucion_real")
    private String fechaDevolucionReal;

    @Column(name = "estado", nullable = false)
    private String estado;

    public Prestamo() {
    }

    public Prestamo(String id, String isbn, String miembroId,
                    String fechaPrestamo, String fechaDevolucionEstimada,
                    String fechaDevolucionReal, String estado) {
        this.id = id;
        this.isbn = isbn;
        this.miembroId = miembroId;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucionEstimada = fechaDevolucionEstimada;
        this.fechaDevolucionReal = fechaDevolucionReal;
        this.estado = estado;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getMiembroId() {
        return miembroId;
    }

    public void setMiembroId(String miembroId) {
        this.miembroId = miembroId;
    }

    public String getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(String fechaPrestamo) {
        this.fechaPrestamo = fechaPrestamo;
    }

    public String getFechaDevolucionEstimada() {
        return fechaDevolucionEstimada;
    }

    public void setFechaDevolucionEstimada(String fechaDevolucionEstimada) {
        this.fechaDevolucionEstimada = fechaDevolucionEstimada;
    }

    public String getFechaDevolucionReal() {
        return fechaDevolucionReal;
    }

    public void setFechaDevolucionReal(String fechaDevolucionReal) {
        this.fechaDevolucionReal = fechaDevolucionReal;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
