package com.ejemplo.demo.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * =============================================
 *  MANY TO MANY - Lado inverso (tiene mappedBy)
 * =============================================
 *
 *  Un Curso tiene muchos Estudiantes.
 *  mappedBy = "cursos" significa:
 *    "La tabla intermedia la maneja Estudiante, en su campo 'cursos'."
 */
@Entity
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @ManyToMany(mappedBy = "cursos")  // Lado inverso: Estudiante es el dueño
    private Set<Estudiante> estudiantes = new HashSet<>();

    public Curso() {}

    public Curso(String nombre) {
        this.nombre = nombre;
    }

    // --- Getters ---
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Set<Estudiante> getEstudiantes() { return estudiantes; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Curso that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Curso{id=" + id + ", nombre='" + nombre + "'}";
    }
}
