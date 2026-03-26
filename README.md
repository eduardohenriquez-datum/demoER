# Demo Relaciones JPA / Hibernate

Proyecto Spring Boot que demuestra en consola como funcionan las relaciones entre entidades JPA,
mostrando las queries SQL que Hibernate genera por detras.

## Requisitos

- **Java 17** o superior instalado ([descargar](https://adoptium.net/))
- Maven **NO** es necesario: el proyecto incluye Maven Wrapper (`mvnw`)

Para verificar que tienes Java:
```bash
java -version
```

## Como ejecutar

### Windows
```cmd
cd demo-relaciones-jpa
mvnw.cmd spring-boot:run
```

### Linux / Mac
```bash
cd demo-relaciones-jpa
./mvnw spring-boot:run
```

La primera vez descargara las dependencias (~30s). Luego la app arranca y ejecuta los 3 demos automaticamente en consola.

## Que vas a ver

La app usa una base de datos **H2 en memoria** (no necesitas instalar nada). Al ejecutar muestra:

### Demo 1 — OneToMany / ManyToOne (Autor → Libros)
```
Autor (1) ───→ (*) Libro
```
- Crea un Autor con 2 Libros usando solo `persist(autor)` — **cascade** guarda los hijos
- Lee desde BD: el SELECT de libros ocurre solo al acceder a `.getLibros()` — **LAZY** en accion
- Remueve un libro de la lista Java → Hibernate hace DELETE automatico — **orphanRemoval**

### Demo 2 — ManyToMany (Estudiante ↔ Curso)
```
Estudiante (*) ←──→ (*) Curso
         tabla: ESTUDIANTE_CURSO
```
- Crea estudiantes y cursos, los relaciona con metodos helper
- Muestra el contenido real de la **tabla intermedia** con query nativa
- Desinscribe un estudiante → DELETE en la tabla intermedia

### Demo 3 — ManyToMany con entidad intermedia (Inscripcion)
```
Estudiante (1) ──→ (*) Inscripcion (*) ←── (1) Curso
                       fecha, nota
```
- La tabla `inscripcion` guarda **datos extra** (fecha, nota) junto con las FK
- Consulta con JPQL usando `JOIN FETCH`
- Muestra cuando y por que usar este patron en vez de `@ManyToMany` puro

## Estructura del proyecto

```
demo-relaciones-jpa/
├── mvnw / mvnw.cmd              ← Maven Wrapper (no necesitas Maven instalado)
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/ejemplo/demo/
    │   ├── DemoRelacionesApp.java              ← Main
    │   ├── entity/
    │   │   ├── Autor.java                      ← @OneToMany  (padre)
    │   │   ├── Libro.java                      ← @ManyToOne  (hijo, dueño de la FK)
    │   │   ├── Estudiante.java                 ← @ManyToMany (dueño, @JoinTable)
    │   │   ├── Curso.java                      ← @ManyToMany (inverso, mappedBy)
    │   │   └── Inscripcion.java                ← Entidad intermedia con datos extra
    │   └── runner/
    │       └── DemoRunner.java                 ← Ejecuta los 3 demos al arrancar
    └── resources/
        └── application.properties              ← H2 en memoria + show-sql=true
```

## Anotaciones clave

| Anotacion        | Donde va                    | Que hace                                      |
|------------------|-----------------------------|-----------------------------------------------|
| `@ManyToOne`     | Entidad con la FK           | Define el lado "muchos" (dueño)               |
| `@OneToMany`     | Entidad con la coleccion    | Define el lado "uno"                          |
| `@ManyToMany`    | Ambas entidades (o una)     | Define relacion N:M                           |
| `@JoinColumn`    | Dueño de la relacion        | Nombra la columna FK                          |
| `@JoinTable`     | Dueño en ManyToMany         | Define la tabla intermedia                    |
| `mappedBy`       | Lado **inverso** (no dueño) | "La FK la maneja el otro lado"                |
| `cascade`        | Quien propaga operaciones   | Propaga persist/merge/remove a los hijos      |
| `orphanRemoval`  | En OneToMany                | Borra huerfanos de la BD al quitarlos de la lista |
| `fetch = LAZY`   | En cualquier relacion       | Carga bajo demanda (recomendado)              |

## Reglas de oro

1. El **dueño** de la relacion tiene `@JoinColumn` o `@JoinTable` — Hibernate revisa ese lado para INSERT/UPDATE de la FK
2. `mappedBy` siempre va en el lado **inverso**
3. Usar `FetchType.LAZY` en `@ManyToOne` (por defecto es EAGER)
4. Metodos helper en relaciones bidireccionales para sincronizar ambos lados
5. `Set` sobre `List` en ManyToMany para evitar queries ineficientes
6. Nunca `CascadeType.ALL` en ManyToMany — usar PERSIST y MERGE
7. Si la tabla intermedia tiene datos extra → entidad intermedia con dos `@ManyToOne`
