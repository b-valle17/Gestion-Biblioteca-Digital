package com.gbd.svc_miembros.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "miembros")
public class Miembro {

    @Id
    @Column(name = "id", nullable = false, unique = true)
    private String id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(name = "nombre", nullable = false)
    private String nombre;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe tener un formato válido")
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @NotBlank(message = "El tipo de miembro es obligatorio")
    @Pattern(regexp = "ESTUDIANTE|DOCENTE|EXTERNO",
             message = "tipoMiembro debe ser ESTUDIANTE, DOCENTE o EXTERNO")
    @Column(name = "tipo_miembro", nullable = false)
    private String tipoMiembro;

    @Column(name = "fecha_registro", nullable = false)
    private String fechaRegistro;

    @Column(name = "prestamos_activos", nullable = false)
    private Integer prestamosActivos;
}
