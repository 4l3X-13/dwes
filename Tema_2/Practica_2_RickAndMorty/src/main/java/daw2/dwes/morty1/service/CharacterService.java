package daw2.dwes.morty1.service;

import daw2.dwes.morty1.dto.CharacterDTO;
import daw2.dwes.morty1.dto.CharacterSearchDTO;
import daw2.dwes.morty1.model.Character;
import daw2.dwes.morty1.model.Episode;
import daw2.dwes.morty1.model.Gender;
import daw2.dwes.morty1.model.Location;
import daw2.dwes.morty1.repository.CharacterRepository;
import daw2.dwes.morty1.repository.EpisodeRepository;
import daw2.dwes.morty1.repository.LocationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class CharacterService {

    private final CharacterRepository characters;
    private final LocationRepository locations;
    private final EpisodeRepository episodes;

    public CharacterService(CharacterRepository characters, LocationRepository locations, EpisodeRepository episodes) {
        this.characters = characters;
        this.locations = locations;
        this.episodes = episodes;
    }

    @Transactional(readOnly = true)
    public List<Character> findAll() {
        return characters.findAll();
    }

    @Transactional(readOnly = true)
    public List<Character> search(CharacterSearchDTO search) {
        String name = search.getName() == null ? "" : search.getName().trim();
        String locationName = search.getLocationName() == null ? "" : search.getLocationName().trim();
        return characters.search(name, locationName);
    }

    @Transactional(readOnly = true)
    public Character findById(Long id) {
        return characters.findWithDetailsById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public CharacterDTO findFormById(Long id) {
        Character character = findById(id);
        CharacterDTO form = new CharacterDTO();
        form.setId(character.getId());
        form.setName(character.getName());
        form.setStatus(character.getStatus());
        form.setSpecies(character.getSpecies());
        form.setType(character.getType());
        form.setGender(character.getGender());
        form.setLocationId(character.getLocation() == null ? null : character.getLocation().getId());
        form.setEpisodeIds(character.getEpisodes().stream().map(Episode::getId).toList());
        form.setImage(character.getImage());
        form.setWeight(character.getWeight());
        form.setHeight(character.getHeight());
        return form;
    }

    public Character create(CharacterDTO formCharacter) {
        Character character = new Character();
        applyForm(character, formCharacter);
        return characters.save(character);
    }

    public Character update(Long id, CharacterDTO formCharacter) {
        Character character = findById(id);
        applyForm(character, formCharacter);
        return characters.save(character);
    }

    private void applyForm(Character character, CharacterDTO formCharacter) {
        Location location = locations.findById(formCharacter.getLocationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La localización seleccionada no existe."));
        List<Episode> selectedEpisodes = episodes.findAllById(formCharacter.getEpisodeIds());
        Set<Long> selectedEpisodeIds = selectedEpisodes.stream().map(Episode::getId).collect(Collectors.toSet());
        if (selectedEpisodeIds.size() != formCharacter.getEpisodeIds().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uno o más episodios seleccionados no existen.");
        }

        character.getEpisodes().clear();
        selectedEpisodes.forEach(episode -> {
            episode.getCharacters().add(character);
            character.getEpisodes().add(episode);
        });
        character.setLocation(location);
        character.setName(formCharacter.getName());
        character.setStatus(formCharacter.getStatus());
        character.setSpecies(formCharacter.getSpecies());
        character.setType(formCharacter.getType());
        character.setGender(formCharacter.getGender());
        character.setImage(formCharacter.getImage());
        character.setWeight(formCharacter.getWeight());
        character.setHeight(formCharacter.getHeight());
    }

    public void delete(Long id) {
        Character character = characters.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        character.getEpisodes().clear();
        characters.delete(character);
    }
}
