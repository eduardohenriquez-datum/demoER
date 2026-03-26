package com.ejemplo.demo.runner;

import com.ejemplo.demo.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Este runner se ejecuta automaticamente al iniciar la app.
 * Muestra paso a paso como funcionan las relaciones en la BD.
 *
 * Observa la consola: veras las queries SQL que Hibernate genera.
 */
@Component
public class DemoRunner implements CommandLineRunner {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void run(String... args) {

        System.out.println("\n");
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║           DEMO DE RELACIONES JPA / HIBERNATE                ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");

        demoOneToMany();
        demoManyToMany();
        demoManyToManyConEntidadIntermedia();

        System.out.println("\n");
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║  FIN - Revisa las queries SQL arriba para ver que hizo JPA  ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println("\n");
    }

    // =========================================================================
    //  1. ONE TO MANY / MANY TO ONE (Bidireccional)
    // =========================================================================
    private void demoOneToMany() {
        System.out.println("\n");
        System.out.println("==============================================================");
        System.out.println("  1. ONE TO MANY:  Autor (1) ----> (*) Libro");
        System.out.println("==============================================================");

        // --- CREAR ---
        System.out.println("\n--- Creando un Autor con 2 Libros ---");
        System.out.println("NOTA: Solo hacemos persist del Autor.");
        System.out.println("      Gracias a cascade=ALL, los Libros se guardan solos.\n");

        Autor autor = new Autor("Gabriel Garcia Marquez");
        autor.agregarLibro(new Libro("Cien anos de soledad"));
        autor.agregarLibro(new Libro("El amor en los tiempos del colera"));

        em.persist(autor);  // Solo persist del padre -> cascade guarda los hijos
        em.flush();         // Fuerza las queries para verlas en consola

        System.out.println("\n>> Resultado: " + autor);
        System.out.println(">> Libros:");
        autor.getLibros().forEach(l ->
            System.out.println("   - " + l.getTitulo() + " (autor_id = " + l.getAutor().getId() + ")")
        );

        // --- LEER desde la BD ---
        System.out.println("\n--- Leyendo desde la BD con JPQL ---");
        em.clear();  // Limpia la cache para forzar lectura real desde BD

        Autor autorDeBD = em.find(Autor.class, autor.getId());
        System.out.println(">> Autor encontrado: " + autorDeBD.getNombre());
        System.out.println(">> Sus libros (se cargan al acceder gracias a LAZY):");
        autorDeBD.getLibros().forEach(l ->
            System.out.println("   - " + l)
        );

        // --- ELIMINAR un hijo (orphanRemoval) ---
        System.out.println("\n--- Removiendo un libro de la lista (orphanRemoval=true) ---");
        System.out.println("    Solo lo quitamos de la lista Java, JPA lo borra de la BD.\n");

        Libro libroARemover = autorDeBD.getLibros().get(0);
        autorDeBD.removerLibro(libroARemover);
        em.flush();

        System.out.println(">> Libros restantes: " + autorDeBD.getLibros().size());
    }

    // =========================================================================
    //  2. MANY TO MANY (con @JoinTable automatica)
    // =========================================================================
    private void demoManyToMany() {
        System.out.println("\n\n");
        System.out.println("==============================================================");
        System.out.println("  2. MANY TO MANY:  Estudiante (*) <---> (*) Curso");
        System.out.println("     Tabla intermedia: ESTUDIANTE_CURSO (automatica)");
        System.out.println("==============================================================");

        // --- CREAR ---
        System.out.println("\n--- Creando 2 Estudiantes y 2 Cursos ---\n");

        Estudiante juan = new Estudiante("Juan");
        Estudiante maria = new Estudiante("Maria");

        Curso java = new Curso("Java Avanzado");
        Curso sql = new Curso("SQL y Bases de Datos");

        // Juan se inscribe en ambos cursos
        juan.inscribirse(java);
        juan.inscribirse(sql);

        // Maria solo en Java
        maria.inscribirse(java);

        em.persist(juan);   // cascade=PERSIST guarda tambien los cursos
        em.persist(maria);
        em.flush();

        System.out.println(">> Juan esta en: " + juan.getCursos().size() + " cursos");
        juan.getCursos().forEach(c -> System.out.println("   - " + c.getNombre()));

        System.out.println(">> Maria esta en: " + maria.getCursos().size() + " curso(s)");
        maria.getCursos().forEach(c -> System.out.println("   - " + c.getNombre()));

        System.out.println("\n>> Curso 'Java Avanzado' tiene: " + java.getEstudiantes().size() + " estudiantes");
        java.getEstudiantes().forEach(e -> System.out.println("   - " + e.getNombre()));

        // --- VERIFICAR tabla intermedia con query nativa ---
        System.out.println("\n--- Contenido de la tabla intermedia ESTUDIANTE_CURSO ---");
        @SuppressWarnings("unchecked")
        List<Object[]> filas = em.createNativeQuery(
            "SELECT estudiante_id, curso_id FROM estudiante_curso ORDER BY estudiante_id, curso_id"
        ).getResultList();

        System.out.println("   | estudiante_id | curso_id |");
        System.out.println("   |---------------|----------|");
        filas.forEach(fila ->
            System.out.println("   | " + fila[0] + "             | " + fila[1] + "        |")
        );

        // --- DESINSCRIBIR ---
        System.out.println("\n--- Juan se desinscribe de SQL ---\n");
        juan.desinscribirse(sql);
        em.flush();

        System.out.println(">> Juan ahora tiene: " + juan.getCursos().size() + " curso(s)");
    }

    // =========================================================================
    //  3. MANY TO MANY con entidad intermedia (datos extra)
    // =========================================================================
    private void demoManyToManyConEntidadIntermedia() {
        System.out.println("\n\n");
        System.out.println("==============================================================");
        System.out.println("  3. MANY TO MANY con entidad intermedia: Inscripcion");
        System.out.println("     Estudiante (1) -> (*) Inscripcion (*) <- (1) Curso");
        System.out.println("     La inscripcion tiene: fechaInscripcion, nota");
        System.out.println("==============================================================");

        System.out.println("\n--- Creando inscripciones con datos extra ---\n");

        // Reutilizamos estudiantes/cursos que ya estan en la BD
        Estudiante pedro = new Estudiante("Pedro");
        em.persist(pedro);

        Curso spring = new Curso("Spring Boot");
        Curso docker = new Curso("Docker");
        em.persist(spring);
        em.persist(docker);

        // Crear inscripciones con fecha y nota
        Inscripcion insc1 = new Inscripcion(pedro, spring, LocalDate.of(2026, 1, 15));
        insc1.setNota(9.5);

        Inscripcion insc2 = new Inscripcion(pedro, docker, LocalDate.of(2026, 2, 1));
        insc2.setNota(8.0);

        em.persist(insc1);
        em.persist(insc2);
        em.flush();

        System.out.println(">> Inscripciones creadas:");
        System.out.println("   - " + insc1);
        System.out.println("   - " + insc2);

        // --- CONSULTAR con JPQL ---
        System.out.println("\n--- Consultando inscripciones de Pedro con JPQL ---");
        em.clear();

        List<Inscripcion> inscripciones = em.createQuery(
            "SELECT i FROM Inscripcion i " +
            "JOIN FETCH i.estudiante " +
            "JOIN FETCH i.curso " +
            "WHERE i.estudiante.nombre = :nombre",
            Inscripcion.class
        ).setParameter("nombre", "Pedro").getResultList();

        System.out.println("\n>> Pedro esta inscrito en:");
        inscripciones.forEach(i ->
            System.out.println("   - " + i.getCurso().getNombre()
                + " | Fecha: " + i.getFechaInscripcion()
                + " | Nota: " + i.getNota())
        );

        System.out.println("\n>> VENTAJA: Podemos guardar datos EXTRA en la relacion");
        System.out.println("   (fecha, nota, estado, etc.) que con @ManyToMany puro no se puede.");
    }
}
