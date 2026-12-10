package com.gbd.svc_catalogo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @NotBlank(message = "El ISBN es obligatorio")
    @Column(name = "isbn", nullable = false, unique = true)
    private String isbn;

    @NotBlank(message = "El título es obligatorio")
    @Column(name = "titulo", nullable = false)
    private String titulo;

    @NotBlank(message = "El autor es obligatorio")
    @Column(name = "autor", nullable = false)
    private String autor;

    @NotBlank(message = "El género es obligatorio")
    @Column(name = "genero", nullable = false)
    private String genero;

    @NotNull(message = "El año de publicación es obligatorio")
    @Column(name = "anio_publicacion", nullable = false)
    private Integer anioPublicacion;

    @Column(name = "disponible", nullable = false)
    private Boolean disponible;

    @NotNull(message = "La cantidad total de copias es obligatoria")
    @Min(value = 0, message = "Las copias totales no pueden ser negativas")
    @Column(name = "copias_totales", nullable = false)
    private Integer copiasTotales;

    @Min(value = 0, message = "Las copias disponibles no pueden ser negativas")
    @Column(name = "copias_disponibles", nullable = false)
    private Integer copiasDisponibles;

    public Libro() {
    }

    public Libro(String isbn, String titulo, String autor, String genero,
                 Integer anioPublicacion, Boolean disponible,
                 Integer copiasTotales, Integer copiasDisponibles) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.genero = genero;
        this.anioPublicacion = anioPublicacion;
        this.disponible = disponible;
        this.copiasTotales = copiasTotales;
        this.copiasDisponibles = copiasDisponibles;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(Integer anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public Boolean getDisponible() {
        return disponible;
    }

    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }

    public Integer getCopiasTotales() {
        return copiasTotales;
    }

    public void setCopiasTotales(Integer copiasTotales) {
        this.copiasTotales = copiasTotales;
    }

    public Integer getCopiasDisponibles() {
        return copiasDisponibles;
    }

    public void setCopiasDisponibles(Integer copiasDisponibles) {
        this.copiasDisponibles = copiasDisponibles;
    }
}
