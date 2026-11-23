package com.example.mortypracticas.config;

import com.example.mortypracticas.model.Character;
import com.example.mortypracticas.model.Episode;
import com.example.mortypracticas.model.Gender;
import com.example.mortypracticas.model.Location;
import com.example.mortypracticas.repository.CharacterRepository;
import com.example.mortypracticas.repository.EpisodeRepository;
import com.example.mortypracticas.repository.LocationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CharacterRepository characterRepository;
    private final LocationRepository locationRepository;
    private final EpisodeRepository episodeRepository;

    public DataInitializer(CharacterRepository characterRepository,
                           LocationRepository locationRepository,
                           EpisodeRepository episodeRepository) {
        this.characterRepository = characterRepository;
        this.locationRepository = locationRepository;
        this.episodeRepository = episodeRepository;
    }

    @Override
    public void run(String... args) {
        if (characterRepository.count() > 0) {
            return;
        }

        Location earth = new Location();
        earth.setName("Earth (C-137)");
        earth.setType("Planet");
        earth.setDimension("Dimension C-137");
        locationRepository.save(earth);

        Location citadel = new Location();
        citadel.setName("Citadel of Ricks");
        citadel.setType("Space station");
        citadel.setDimension("Unknown");
        locationRepository.save(citadel);

        Episode pilot = new Episode();
        pilot.setName("Pilot");
        pilot.setAirDate(LocalDate.of(2013, 12, 2));
        pilot.setEpisodeCode("S01E01");
        episodeRepository.save(pilot);

        Episode dog = new Episode();
        dog.setName("Lawnmower Dog");
        dog.setAirDate(LocalDate.of(2013, 12, 9));
        dog.setEpisodeCode("S01E02");
        episodeRepository.save(dog);

        Episode anatomy = new Episode();
        anatomy.setName("Anatomy Park");
        anatomy.setAirDate(LocalDate.of(2013, 12, 16));
        anatomy.setEpisodeCode("S01E03");
        episodeRepository.save(anatomy);

        saveCharacter("Rick Sanchez", "Alive", "Human", "Main character",
                Gender.Male, 70.5f, 1.72f, earth, List.of(pilot, dog, anatomy), 1);
        saveCharacter("Morty Smith", "Alive", "Human", "Main character",
                Gender.Male, 60.0f, 1.62f, earth, List.of(pilot, dog), 2);
        saveCharacter("Birdperson", "Alive", "Bird-Person", "Resistance fighter",
                Gender.Male, 80.0f, 1.90f, citadel, List.of(anatomy), 47);
    }

    private void saveCharacter(String name, String status, String species, String type,
                               Gender gender, float weight, float height, Location location,
                               List<Episode> episodes, int imageId) {
        Character character = new Character();
        character.setName(name);
        character.setStatus(status);
        character.setSpecies(species);
        character.setType(type);
        character.setGender(gender);
        character.setWeight(weight);
        character.setHeight(height);
        character.setImage("https://rickandmortyapi.com/api/character/avatar/" + imageId + ".jpeg");
        character.setLocation(location);
        character.setEpisodes(episodes);
        characterRepository.save(character);
    }
}
