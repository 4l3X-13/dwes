package daw2.dwes.morty1.data;

import daw2.dwes.morty1.model.Character;
import daw2.dwes.morty1.model.Episode;
import daw2.dwes.morty1.model.Gender;
import daw2.dwes.morty1.model.Location;
import daw2.dwes.morty1.repository.CharacterRepository;
import daw2.dwes.morty1.repository.EpisodeRepository;
import daw2.dwes.morty1.repository.LocationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class SampleDataInitializer implements CommandLineRunner {

    private final CharacterRepository characters;
    private final EpisodeRepository episodes;
    private final LocationRepository locations;

    public SampleDataInitializer(CharacterRepository characters, EpisodeRepository episodes,
                                 LocationRepository locations) {
        this.characters = characters;
        this.episodes = episodes;
        this.locations = locations;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (characters.count() > 0 || episodes.count() > 0 || locations.count() > 0) {
            return;
        }

        Location earth = locations.save(new Location(null, "Earth (C-137)", "Planet", "Dimension C-137"));
        Location citadel = locations.save(new Location(null, "Citadel of Ricks", "Space station", "Unknown"));

        Character rick = character("Rick Sanchez", "Alive", "Human", Gender.Male, earth, 65.0f, 1.85f, 1);
        Character morty = character("Morty Smith", "Alive", "Human", Gender.Male, earth, 55.0f, 1.50f, 2);
        Character summer = character("Summer Smith", "Alive", "Human", Gender.Female, earth, 50.0f, 1.65f, 3);
        Character birdperson = character("Birdperson", "Alive", "Bird-Person", Gender.Male, citadel, 80.0f, 1.90f, 47);
        characters.saveAll(List.of(rick, morty, summer, birdperson));

        Episode pilot = new Episode(null, "Pilot", LocalDate.of(2013, 12, 2), "S01E01");
        Episode lawnmowerDog = new Episode(null, "Lawnmower Dog", LocalDate.of(2013, 12, 9), "S01E02");
        episodes.saveAll(List.of(pilot, lawnmowerDog));

        rick.getEpisodes().addAll(List.of(pilot, lawnmowerDog));
        morty.getEpisodes().addAll(List.of(pilot, lawnmowerDog));
        summer.getEpisodes().add(pilot);
        characters.saveAll(List.of(rick, morty, summer));
    }

    private Character character(String name, String status, String species, Gender gender,
                                Location location, Float weight, Float height, int avatarId) {
        Character character = new Character();
        character.setName(name);
        character.setStatus(status);
        character.setSpecies(species);
        character.setGender(gender);
        character.setLocation(location);
        character.setWeight(weight);
        character.setHeight(height);
        character.setImage("https://rickandmortyapi.com/api/character/avatar/" + avatarId + ".jpeg");
        return character;
    }
}
