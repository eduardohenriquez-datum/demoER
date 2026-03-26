package com.ejemplo.demo.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * =============================================
 *  MANY TO MANY - Lado dueño (tiene @JoinTable)
 * =============================================
 *
 *  Un Estudiante puede estar en muchos Cursos.
 *  @JoinTable define la tabla intermedia que JPA crea automaticamente.
 */
@Entity
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})  // NUNCA CascadeType.ALL aqui
    @JoinTable(
        name = "estudiante_curso",                             // Nombre de la tabla intermedia
        joinColumns = @JoinColumn(name = "estudiante_id"),     // FK hacia Estudiante
        inverseJoinColumns = @JoinColumn(name = "curso_id")    // FK hacia Curso
    )
    private Set<Curso> cursos = new HashSet<>();  // Set, no List (evita bug de Hibernate)

    public Estudiante() {}

    public Estudiante(String nombre) {
        this.nombre = nombre;
    }

    // --- Metodos helper: mantener ambos lados sincronizados ---
    public void inscribirse(Curso curso) {
        cursos.add(curso);
        curso.getEstudiantes().add(this);
    }

    public void desinscribirse(Curso curso) {
        cursos.remove(curso);
        curso.getEstudiantes().remove(this);
    }

    // --- Getters ---
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Set<Curso> getCursos() { return cursos; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Estudiante that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Estudiante{id=" + id + ", nombre='" + nombre + "'}";
    }
}
