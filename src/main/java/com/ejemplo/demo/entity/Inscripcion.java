package com.ejemplo.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * =============================================
 *  MANY TO MANY con datos extra -> Entidad intermedia
 * =============================================
 *
 *  Cuando la relacion ManyToMany necesita atributos propios
 *  (fecha, nota, estado, etc.), se convierte en una ENTIDAD
 *  que tiene dos @ManyToOne.
 *
 *  Estudiante (1) ---> (*) Inscripcion (*) <--- (1) Curso
 *
 *  La tabla INSCRIPCION tiene: estudiante_id, curso_id, fecha, nota
 */
@Entity
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estudiante_id")
    private Estudiante estudiante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id")
    private Curso curso;

    // --- Datos extra de la relacion ---
    private LocalDate fechaInscripcion;
    private Double nota;

    public Inscripcion() {}

    public Inscripcion(Estudiante estudiante, Curso curso, LocalDate fechaInscripcion) {
        this.estudiante = estudiante;
        this.curso = curso;
        this.fechaInscripcion = fechaInscripcion;
    }

    // --- Getters/Setters ---
    public Long getId() { return id; }
    public Estudiante getEstudiante() { return estudiante; }
    public Curso getCurso() { return curso; }
    public LocalDate getFechaInscripcion() { return fechaInscripcion; }
    public Double getNota() { return nota; }
    public void setNota(Double nota) { this.nota = nota; }

    @Override
    public String toString() {
        return "Inscripcion{estudiante=" + estudiante.getNombre()
             + ", curso=" + curso.getNombre()
             + ", fecha=" + fechaInscripcion
             + ", nota=" + nota + "}";
    }
}
