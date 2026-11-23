# Apuntes de examen - Tema 2

Proyecto de referencia para adaptar durante el examen. Contiene ejemplos de las cuatro prácticas: Thymeleaf y listas en memoria (películas), fragments, formularios CRUD, DTOs, relaciones JPA, validación y búsqueda parcial.

## Ejecutar

Desde la raíz del repositorio:

```bash
./mvnw -f src/main/Tema_2/Apuntes_Examen/pom.xml spring-boot:run
```

También puedes entrar en `src/main/Tema_2/Apuntes_Examen` y ejecutar `./mvnw spring-boot:run`, o abrir el `pom.xml` en IntelliJ y ejecutar `ApuntesExamenApplication.java`. Abre `http://localhost:8080`. Si el puerto ya está ocupado, para la otra aplicación primero.

Usa H2 en memoria y carga unos datos de ejemplo al arrancar: no necesita servidor PostgreSQL. Los cambios en personajes y localizaciones se pierden al reiniciar. El proyecto está preparado como WAR ejecutable y tiene un `ServletInitializer` para despliegue tradicional.

## Qué buscar en el código

| Si el ejercicio pide... | Ejemplo |
|---|---|
| Modelo y listado en memoria | `model/Pelicula.java`, `controller/PeliculaController.java` |
| Ruta que muestra una plantilla | `@GetMapping` en los controladores |
| Pasar datos a Thymeleaf | `model.addAttribute(...)` |
| Tabla o repetición | `templates/peliculas.html`, `th:each` |
| Detalle con parámetro | `/pelicula/{id}`, `@PathVariable` |
| Condición | `th:if`, `th:unless`, `Pelicula.isClasica()` |
| Menú reutilizado | `templates/fragments/menu.html` y `th:replace` |
| Crear, editar y borrar | `CharacterController`, `CharacterService` |
| Validar un formulario | `dto/CharacterDTO.java`, `@Valid`, `BindingResult` |
| Elegir relaciones | campos `locationId`, `episodeIds` y los `<select>`/checkboxes del formulario |
| Buscar por varios campos | `CharacterSearchDTO`, formulario POST y `CharacterRepository.search` |

## Recetas rápidas para adaptar

### Añadir una propiedad a un formulario

1. Añade el campo y sus restricciones al DTO.
2. Añade el control con `th:field="*{campo}"` y el mensaje con `th:errors="*{campo}"`.
3. En `guardar`, copia el valor del DTO al modelo.
4. Si el formulario también edita, precarga el valor en `toDTO`.
5. Añade o adapta una prueba.

### Añadir una ruta

```java
@GetMapping("/ruta/{id}")
public String ver(@PathVariable Long id, Model model) {
    model.addAttribute("elemento", service.findById(id));
    return "carpeta/plantilla";
}
```

`return` es el nombre de la plantilla, no la URL.

### Validación y formulario

```java
@NotBlank(message = "Es obligatorio.")
private String name;

@PostMapping("/create")
public String create(@Valid @ModelAttribute("form") MiDTO dto,
                     BindingResult result, Model model) {
    if (result.hasErrors()) {
        cargarOpciones(model);
        return "entidad/form";
    }
    service.save(dto);
    return "redirect:/entidades";
}
```

`BindingResult` debe ir justo después del objeto anotado con `@Valid`. Si se devuelve el formulario con errores, vuelve a cargar sus listas de opciones.

## Recordatorios de examen

- En Thymeleaf: `${...}` lee el modelo; `th:text` muestra texto escapado; `th:href` y `th:src` generan URLs; `th:each` repite; `th:if` y `th:unless` necesitan un booleano.
- Para `th:field`, el nombre debe coincidir con una propiedad JavaBean del DTO (getter y setter).
- `@NotBlank` es para texto; `@NotNull` para un valor obligatorio; `@Positive` para IDs/números positivos; `@DecimalMin` y `@DecimalMax` para límites; `@NotEmpty` para exigir al menos un elemento.
- Si se enlaza un `Enum`, el valor del `<option>` debe coincidir con una de sus constantes.
- `@ManyToOne` va normalmente en el lado que guarda la clave foránea; `@OneToMany(mappedBy = "...")` es el lado inverso. En el formulario se envía el ID y el servicio busca la entidad real.
- Para búsqueda parcial, usa `LIKE` con `%texto%`; aplica cada filtro solo si tiene contenido. Dos filtros juntos normalmente se combinan con `AND`.
- Después de crear una ruta, comprueba los enlaces y prueba tanto el caso válido como el inválido.

## Comprobar antes de entregar

```bash
./mvnw -f src/main/Tema_2/Apuntes_Examen/pom.xml test
```

Comprueba también en el navegador la ruta principal, crear/editar/borrar, errores de validación, las dos relaciones y los casos con uno, ambos o ningún filtro de búsqueda.
