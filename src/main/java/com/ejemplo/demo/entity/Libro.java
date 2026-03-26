package com.ejemplo.demo.entity;

import jakarta.persistence.*;

/**
 * =============================================
 *  MANY TO ONE - Lado "Many" (el hijo / dueño de la FK)
 * =============================================
 *
 *  Muchos Libros pertenecen a un Autor.
 *  ESTA entidad es la DUEÑA de la relacion porque tiene la FK (autor_id).
 *  Hibernate mira ESTE lado para hacer INSERT/UPDATE de la FK.
 */
@Entity
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;

    @ManyToOne(fetch = FetchType.LAZY)   // LAZY: no carga al Autor hasta que lo uses
    @JoinColumn(name = "autor_id")       // Nombre de la columna FK en la tabla LIBRO
    private Autor autor;

    public Libro() {}

    public Libro(String titulo) {
        this.titulo = titulo;
    }

    // --- Getters/Setters ---
    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public Autor getAutor() { return autor; }
    public void setAutor(Autor autor) { this.autor = autor; }

    @Override
    public String toString() {
        return "Libro{id=" + id + ", titulo='" + titulo + "'}";
    }
}
