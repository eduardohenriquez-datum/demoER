package com.ejemplo.demo.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * =============================================
 *  ONE TO MANY - Lado "One" (el padre)
 * =============================================
 *
 *  Un Autor tiene muchos Libros.
 *  mappedBy = "autor" significa:
 *    "Yo NO tengo la FK. La FK esta en la tabla LIBRO,
 *     en el campo que Libro llama 'autor'."
 */
@Entity
public class Autor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @OneToMany(
        mappedBy = "autor",              // El campo en Libro que tiene la FK
        cascade = CascadeType.ALL,       // Persist/Merge/Remove se propagan a los libros
        orphanRemoval = true             // Si remuevo un libro de la lista, se borra de la BD
    )
    private List<Libro> libros = new ArrayList<>();

    public Autor() {}

    public Autor(String nombre) {
        this.nombre = nombre;
    }

    // --- Metodo helper: mantiene ambos lados sincronizados ---
    public void agregarLibro(Libro libro) {
        libros.add(libro);
        libro.setAutor(this);  // IMPORTANTE: setear el otro lado tambien
    }

    public void removerLibro(Libro libro) {
        libros.remove(libro);
        libro.setAutor(null);
    }

    // --- Getters ---
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public List<Libro> getLibros() { return libros; }

    @Override
    public String toString() {
        return "Autor{id=" + id + ", nombre='" + nombre + "', libros=" + libros.size() + "}";
    }
}
