package com.example.mortypracticas.controller;

import com.example.mortypracticas.model.Pelicula;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
public class PeliculaController {

    private final List<Pelicula> peliculas = new ArrayList<>();

    public PeliculaController() {
        cargarPeliculas();
    }

    @GetMapping("/peliculas")
    public String listar(Model model) {
        model.addAttribute("peliculas", peliculas);
        return "peliculas";
    }

    @GetMapping("/pelicula/{id}")
    public String detalle(@PathVariable int id, Model model) {
        if (id < 0 || id >= peliculas.size()) {
            return "redirect:/peliculas";
        }
        model.addAttribute("pelicula", peliculas.get(id));
        model.addAttribute("posicion", id);
        return "pelicula";
    }

    @GetMapping("/inicializar")
    public String inicializar(Model model) {
        cargarPeliculas();
        model.addAttribute("peliculas", peliculas);
        model.addAttribute("totalPeliculas", peliculas.size());
        model.addAttribute("mensaje", "Lista de películas inicializada.");
        return "inicializar";
    }

    private void cargarPeliculas() {
        peliculas.clear();
        peliculas.add(new Pelicula(
                "The Matrix", "Ciencia ficción", 8.7,
                "https://www.imdb.com/title/tt0133093/",
                "https://image.tmdb.org/t/p/w500/f89U3ADr1oiB1s9GkdPOEpXUk5H.jpg",
                LocalDate.of(1999, 3, 31)));
        peliculas.add(new Pelicula(
                "Interstellar", "Ciencia ficción", 8.7,
                "https://www.imdb.com/title/tt0816692/",
                "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg",
                LocalDate.of(2014, 11, 7)));
        peliculas.add(new Pelicula(
                "El Padrino", "Drama", 9.2,
                "https://www.imdb.com/title/tt0068646/",
                "https://image.tmdb.org/t/p/w500/3bhkrj58Vtu7enYsRolD1fZdja1.jpg",
                LocalDate.of(1972, 3, 24)));
    }
}
