# Tema 2

## Práctica 1: Plantillas básicas con Thymeleaf

Proyecto: `PlantillasBasicas`

```bash
./mvnw -f Tema_2/PlantillasBasicas/pom.xml spring-boot:run
```

## Prácticas 2, 3 y 4: Formularios, validación y búsqueda

Proyecto acumulativo: `MortyPracticas`. Incluye formularios CRUD, fragments, validación de personajes y localizaciones, edición de relaciones con episodios/personajes y búsqueda parcial por nombre y localización. Usa una base H2 en memoria con datos iniciales, por lo que funciona sin configurar PostgreSQL y los cambios se reinician al parar la aplicación.

```bash
./mvnw -f Tema_2/MortyPracticas/pom.xml spring-boot:run
```

En IntelliJ también se puede ejecutar `MortyPracticasApplication.java`. La aplicación abre en [http://localhost:8080](http://localhost:8080). Detén cualquier otra aplicación que esté usando ese puerto antes de iniciarla.
