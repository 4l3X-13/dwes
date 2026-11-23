package com.example.mortypracticas;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApuntesExamenApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loadsHomeAndSharedFragments() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Prácticas de formularios")))
                .andExpect(content().string(containsString("/css/estilos.css")))
                .andExpect(content().string(containsString("href=\"/characters\"")))
                .andExpect(content().string(containsString("href=\"/peliculas\"")));
    }

    @Test
    void showsTheMovieListAndClassicAndModernDetails() throws Exception {
        mockMvc.perform(get("/peliculas"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("The Matrix")))
                .andExpect(content().string(containsString("Interstellar")))
                .andExpect(content().string(containsString("https://www.imdb.com/title/tt0133093/")));

        mockMvc.perform(get("/pelicula/0"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Esta película es un clásico")));

        mockMvc.perform(get("/pelicula/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Esta película es moderna")));

        mockMvc.perform(get("/inicializar"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lista de películas inicializada.")));
    }

    @Test
    void listsAndSearchesCharactersByPartialNameAndLocation() throws Exception {
        mockMvc.perform(get("/characters"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Rick Sanchez")))
                .andExpect(content().string(containsString("Morty Smith")));

        mockMvc.perform(post("/characters")
                        .param("name", "mort")
                        .param("locationName", "earth"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Morty Smith")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Rick Sanchez"))));
    }

    @Test
    void showsValidationErrorsOnCharacterForm() throws Exception {
        mockMvc.perform(post("/characters/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("characters/form"))
                .andExpect(content().string(containsString("El nombre es obligatorio.")))
                .andExpect(content().string(containsString("Selecciona al menos un episodio.")));
    }

    @Test
    void rendersTheListsDetailsAndEditForms() throws Exception {
        mockMvc.perform(get("/characters/edit/1")).andExpect(status().isOk());
        mockMvc.perform(get("/locations")).andExpect(status().isOk());
        mockMvc.perform(get("/locations/create")).andExpect(status().isOk());
        mockMvc.perform(get("/locations/edit/1")).andExpect(status().isOk());
        mockMvc.perform(get("/locations/1")).andExpect(status().isOk());
        mockMvc.perform(get("/episodes")).andExpect(status().isOk());
        mockMvc.perform(get("/episodes/1")).andExpect(status().isOk());
    }

    @Test
    void rejectsNumbersOutsideTheAllowedRange() throws Exception {
        mockMvc.perform(post("/characters/create")
                        .param("name", "Invalid Weight")
                        .param("status", "Alive")
                        .param("species", "Human")
                        .param("type", "Test")
                        .param("gender", "Female")
                        .param("weight", "1000000")
                        .param("height", "1.6")
                        .param("locationId", "1")
                        .param("episodeIds", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("characters/form"))
                .andExpect(content().string(containsString("El peso debe ser menor que 1000000.")));
    }

    @Test
    void createsCharacterWithLocationAndEpisodes() throws Exception {
        mockMvc.perform(post("/characters/create")
                        .param("name", "Test Character")
                        .param("status", "Alive")
                        .param("species", "Human")
                        .param("type", "Test")
                        .param("gender", "Female")
                        .param("weight", "55")
                        .param("height", "1.6")
                        .param("locationId", "1")
                        .param("episodeIds", "1", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/characters"));

        mockMvc.perform(get("/characters"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Test Character")));
    }

    @Test
    void createsLocationAndAssignsCharacters() throws Exception {
        mockMvc.perform(post("/locations/create")
                        .param("name", "Test Dimension")
                        .param("type", "Planet")
                        .param("dimension", "Test Universe")
                        .param("characterIds", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/locations"));

        mockMvc.perform(get("/locations"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Test Dimension")));
    }

    @Test
    void updatesCharacterAndLocation() throws Exception {
        mockMvc.perform(post("/characters/edit/1")
                        .param("name", "Rick Sanchez")
                        .param("status", "Alive")
                        .param("species", "Human")
                        .param("type", "Scientist")
                        .param("gender", "Male")
                        .param("weight", "70.5")
                        .param("height", "1.72")
                        .param("locationId", "1")
                        .param("episodeIds", "1", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/characters"));

        mockMvc.perform(post("/locations/edit/1")
                        .param("name", "Earth (C-137)")
                        .param("type", "Planet")
                        .param("dimension", "Dimension C-137")
                        .param("characterIds", "1", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/locations"));
    }

    @Test
    void deletesCharactersAndLocations() throws Exception {
        mockMvc.perform(get("/characters/delete/3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/characters"));
        mockMvc.perform(get("/characters"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Birdperson"))));

        mockMvc.perform(get("/locations/delete/2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/locations"));
        mockMvc.perform(get("/locations"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Citadel of Ricks"))));
    }
}
