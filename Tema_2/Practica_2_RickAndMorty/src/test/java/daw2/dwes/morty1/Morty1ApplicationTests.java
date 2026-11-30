package daw2.dwes.morty1;

import daw2.dwes.morty1.model.Character;
import daw2.dwes.morty1.model.Episode;
import daw2.dwes.morty1.model.Location;
import daw2.dwes.morty1.repository.CharacterRepository;
import daw2.dwes.morty1.repository.EpisodeRepository;
import daw2.dwes.morty1.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class Morty1ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CharacterRepository characters;

    @Autowired
    private EpisodeRepository episodes;

    @Autowired
    private LocationRepository locations;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void rendersMainPages() throws Exception {
        assertThat(characters.findAll())
                .allSatisfy(character -> assertThat(character.getImage()).startsWith("https://"));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Rick y Morty")));
        mockMvc.perform(get("/characters"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/characters/1/image")))
                .andExpect(content().string(containsString("/images/character-placeholder.svg")));
        mockMvc.perform(get("/characters/create")).andExpect(status().isOk());
        mockMvc.perform(get("/characters/edit/1")).andExpect(status().isOk());
        mockMvc.perform(get("/characters/1")).andExpect(status().isOk());
        mockMvc.perform(get("/characters/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/characters/1/image")));
        mockMvc.perform(get("/episodes")).andExpect(status().isOk());
        mockMvc.perform(get("/episodes/create")).andExpect(status().isOk());
        mockMvc.perform(get("/episodes/edit/1")).andExpect(status().isOk());
        mockMvc.perform(get("/episodes/1")).andExpect(status().isOk());
        mockMvc.perform(get("/locations")).andExpect(status().isOk());
        mockMvc.perform(get("/locations/create")).andExpect(status().isOk());
        mockMvc.perform(get("/locations/edit/1")).andExpect(status().isOk());
        mockMvc.perform(get("/locations/1")).andExpect(status().isOk());
        mockMvc.perform(get("/css/app.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(".btn-primary")));
    }

    @Test
    void createsEditsAndDeletesEpisodeAndKeepsRelationshipsConsistent() throws Exception {
        mockMvc.perform(post("/episodes/create")
                        .param("name", "Test episode")
                        .param("airDate", "2024-01-15")
                        .param("episodeCode", "S99E01"))
                .andExpect(status().is3xxRedirection());

        Episode episode = episodes.findAll().stream()
                .filter(item -> item.getName().equals("Test episode"))
                .findFirst()
                .orElseThrow();
        Character character = characters.findById(1L).orElseThrow();
        episode.getCharacters().add(character);
        character.getEpisodes().add(episode);
        characters.save(character);

        mockMvc.perform(post("/episodes/edit/{id}", episode.getId())
                        .param("name", "Edited episode")
                        .param("airDate", "2024-02-20")
                        .param("episodeCode", "S99E02"))
                .andExpect(status().is3xxRedirection());
        entityManager.flush();
        entityManager.clear();
        Episode editedEpisode = episodes.findById(episode.getId()).orElseThrow();
        assertThat(editedEpisode.getName()).isEqualTo("Edited episode");
        assertThat(editedEpisode.getAirDate()).isEqualTo(LocalDate.of(2024, 2, 20));
        assertThat(characters.findById(character.getId()).orElseThrow().getEpisodes())
                .extracting(Episode::getId).contains(episode.getId());

        mockMvc.perform(get("/episodes/delete/{id}", episode.getId()))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(post("/episodes/delete/{id}", episode.getId()))
                .andExpect(status().is3xxRedirection());
        assertThat(episodes.findById(episode.getId())).isEmpty();
        assertThat(characters.findById(character.getId()).orElseThrow().getEpisodes())
                .extracting(Episode::getId).doesNotContain(episode.getId());
    }

    @Test
    void editsLocationWithoutBreakingCharacterRelationship() throws Exception {
        Location location = locations.findAll().get(0);
        Character character = location.getCharacters().get(0);

        mockMvc.perform(post("/locations/edit/{id}", location.getId())
                        .param("name", "Edited Earth")
                        .param("type", "Planet")
                        .param("dimension", "Dimension Test")
                        .param("characterIds", character.getId().toString()))
                .andExpect(status().is3xxRedirection());

        entityManager.flush();
        entityManager.clear();
        Location persistedLocation = locations.findWithCharactersById(location.getId()).orElseThrow();
        assertThat(persistedLocation.getName()).isEqualTo("Edited Earth");
        assertThat(characters.findById(character.getId()).orElseThrow().getLocation().getId())
                .isEqualTo(location.getId());
        assertThat(persistedLocation.getCharacters()).extracting(Character::getId).contains(character.getId());

        mockMvc.perform(get("/locations/edit/{id}", location.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Edited Earth")));
    }

    @Test
    void createsAndDeletesLocationsWhilePreservingCharacterRelationships() throws Exception {
        mockMvc.perform(post("/locations/create")
                        .param("name", "Test location")
                        .param("type", "Planet")
                        .param("dimension", "Test dimension"))
                .andExpect(status().is3xxRedirection());

        Location createdLocation = locations.findAll().stream()
                .filter(location -> location.getName().equals("Test location"))
                .findFirst()
                .orElseThrow();
        mockMvc.perform(post("/locations/delete/{id}", createdLocation.getId()))
                .andExpect(status().is3xxRedirection());
        assertThat(locations.findById(createdLocation.getId())).isEmpty();

        Location occupiedLocation = locations.findAll().get(0);
        Long occupiedLocationId = occupiedLocation.getId();
        assertThat(occupiedLocation.getCharacters()).isNotEmpty();
        mockMvc.perform(post("/locations/delete/{id}", occupiedLocationId))
                .andExpect(status().is3xxRedirection());

        entityManager.flush();
        entityManager.clear();
        assertThat(locations.findById(occupiedLocationId)).isEmpty();
        assertThat(characters.findAll())
                .filteredOn(character -> character.getLocation() != null)
                .allSatisfy(character -> assertThat(character.getLocation().getId()).isNotEqualTo(occupiedLocationId));
    }

    @Test
    void createsEditsAndDeletesCharacter() throws Exception {
        mockMvc.perform(post("/characters/create")
                        .param("name", "Test Character")
                        .param("status", "Alive")
                        .param("species", "Test species")
                        .param("type", "Test type")
                        .param("gender", "Unknown")
                        .param("locationId", locations.findFirstByOrderByIdAsc().orElseThrow().getId().toString())
                        .param("episodeIds", episodes.findAll().get(0).getId().toString())
                        .param("weight", "65")
                        .param("height", "1.8"))
                .andExpect(status().is3xxRedirection());

        Character character = characters.findAll().stream()
                .filter(item -> item.getName().equals("Test Character"))
                .findFirst()
                .orElseThrow();
        assertThat(character.getLocation()).isNotNull();
        assertThat(character.getImage()).isNull();
        assertThat(character.getLocation().getCharacters()).contains(character);
        Long characterId = character.getId();
        entityManager.flush();
        entityManager.clear();
        assertThat(characters.findById(characterId)).isPresent();

        mockMvc.perform(post("/characters/edit/{id}", characterId)
                        .param("name", "Edited Character")
                        .param("status", "Alive")
                        .param("species", "Test species")
                        .param("type", "Test type")
                        .param("gender", "Female")
                        .param("locationId", locations.findFirstByOrderByIdAsc().orElseThrow().getId().toString())
                        .param("episodeIds", episodes.findAll().get(1).getId().toString())
                        .param("weight", "66")
                        .param("height", "1.81"))
                .andExpect(status().is3xxRedirection());
        Character editedCharacter = characters.findById(characterId).orElseThrow();
        assertThat(editedCharacter.getName()).isEqualTo("Edited Character");
        assertThat(editedCharacter.getEpisodes()).extracting(Episode::getId)
                .containsExactly(episodes.findAll().get(1).getId());

        mockMvc.perform(get("/characters/delete/{id}", characterId))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(post("/characters/delete/{id}", characterId))
                .andExpect(status().is3xxRedirection());
        assertThat(characters.findById(characterId)).isEmpty();
    }

    @Test
    void returnsFormWithErrorsForInvalidCharacter() throws Exception {
        long characterCount = characters.count();

        mockMvc.perform(post("/characters/create")
                        .param("name", " ")
                        .param("status", "Alive")
                        .param("species", "Human")
                        .param("type", "Person")
                        .param("gender", "Unknown")
                        .param("locationId", locations.findFirstByOrderByIdAsc().orElseThrow().getId().toString())
                        .param("episodeIds", episodes.findAll().get(0).getId().toString())
                        .param("weight", "-1")
                        .param("height", "1.7"))
                .andExpect(status().isOk())
                .andExpect(view().name("characters/form"))
                .andExpect(content().string(containsString("El nombre es obligatorio.")))
                .andExpect(content().string(containsString("El peso debe ser mayor que 0.")));

        assertThat(characters.count()).isEqualTo(characterCount);
    }

    @Test
    void searchesCharactersByPartialNameAndLocationPrefix() throws Exception {
        mockMvc.perform(post("/characters")
                        .param("name", "rick")
                        .param("locationName", "earth"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Rick Sanchez")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Birdperson"))));

        mockMvc.perform(post("/characters")
                        .param("name", "")
                        .param("locationName", "Cit"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Birdperson")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Rick Sanchez"))));
    }

    @Test
    void characterFormCanChangeLocationAndEpisodeRelations() throws Exception {
        Character character = characters.findById(1L).orElseThrow();
        Location newLocation = locations.findAll().get(1);
        Episode newEpisode = episodes.findAll().get(1);

        mockMvc.perform(post("/characters/edit/{id}", character.getId())
                        .param("name", character.getName())
                        .param("status", "Alive")
                        .param("species", "Human")
                        .param("type", "Person")
                        .param("gender", "Male")
                        .param("locationId", newLocation.getId().toString())
                        .param("episodeIds", newEpisode.getId().toString())
                        .param("weight", "65")
                        .param("height", "1.85"))
                .andExpect(status().is3xxRedirection());

        entityManager.flush();
        entityManager.clear();
        Character updated = characters.findWithDetailsById(character.getId()).orElseThrow();
        assertThat(updated.getLocation().getId()).isEqualTo(newLocation.getId());
        assertThat(updated.getEpisodes()).extracting(Episode::getId).containsExactly(newEpisode.getId());
    }

    @Test
    void locationFormCanAssignMultipleCharacters() throws Exception {
        Location location = locations.findAll().get(1);
        Character rick = characters.findById(1L).orElseThrow();
        Character morty = characters.findById(2L).orElseThrow();

        mockMvc.perform(post("/locations/edit/{id}", location.getId())
                        .param("name", location.getName())
                        .param("type", location.getType())
                        .param("dimension", location.getDimension())
                        .param("characterIds", rick.getId().toString(), morty.getId().toString()))
                .andExpect(status().is3xxRedirection());

        entityManager.flush();
        entityManager.clear();
        assertThat(characters.findById(rick.getId()).orElseThrow().getLocation().getId()).isEqualTo(location.getId());
        assertThat(characters.findById(morty.getId()).orElseThrow().getLocation().getId()).isEqualTo(location.getId());
    }

    @Test
    void returnsNotFoundForUnknownRecords() throws Exception {
        mockMvc.perform(get("/characters/9999")).andExpect(status().isNotFound());
        mockMvc.perform(get("/episodes/9999")).andExpect(status().isNotFound());
        mockMvc.perform(get("/locations/9999")).andExpect(status().isNotFound());
    }
}
