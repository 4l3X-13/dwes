package daw2.dwes.morty1.service;

import daw2.dwes.morty1.dto.LocationDTO;
import daw2.dwes.morty1.model.Character;
import daw2.dwes.morty1.model.Location;
import daw2.dwes.morty1.repository.CharacterRepository;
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
public class LocationService {

    private final LocationRepository locations;
    private final CharacterRepository characters;

    public LocationService(LocationRepository locations, CharacterRepository characters) {
        this.locations = locations;
        this.characters = characters;
    }

    @Transactional(readOnly = true)
    public List<Location> findAll() {
        return locations.findAll();
    }

    @Transactional(readOnly = true)
    public Location findById(Long id) {
        return locations.findWithCharactersById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public LocationDTO findFormById(Long id) {
        Location location = findById(id);
        LocationDTO form = new LocationDTO();
        form.setId(location.getId());
        form.setName(location.getName());
        form.setType(location.getType());
        form.setDimension(location.getDimension());
        form.setCharacterIds(location.getCharacters().stream().map(Character::getId).toList());
        return form;
    }

    public Location create(LocationDTO formLocation) {
        Location location = new Location();
        applyValues(location, formLocation);
        Location savedLocation = locations.save(location);
        assignCharacters(savedLocation, formLocation.getCharacterIds());
        return savedLocation;
    }

    public Location update(Long id, LocationDTO formLocation) {
        Location location = findById(id);
        applyValues(location, formLocation);
        assignCharacters(location, formLocation.getCharacterIds());
        return locations.save(location);
    }

    private void applyValues(Location location, LocationDTO formLocation) {
        location.setName(formLocation.getName());
        location.setType(formLocation.getType());
        location.setDimension(formLocation.getDimension());
    }

    private void assignCharacters(Location location, List<Long> characterIds) {
        List<Long> ids = characterIds == null ? List.of() : characterIds;
        List<Character> selectedCharacters = characters.findAllById(ids);
        Set<Long> selectedIds = selectedCharacters.stream().map(Character::getId).collect(Collectors.toSet());
        if (selectedIds.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uno o más personajes seleccionados no existen.");
        }

        location.getCharacters().stream()
                .filter(character -> !selectedIds.contains(character.getId()))
                .forEach(character -> character.setLocation(null));
        location.getCharacters().clear();
        selectedCharacters.forEach(character -> {
            character.setLocation(location);
            location.getCharacters().add(character);
        });
        characters.saveAll(selectedCharacters);
    }

    public boolean delete(Long id) {
        Location location = findById(id);
        Location replacement = locations.findFirstByIdNotOrderByIdAsc(id).orElse(null);
        if (!location.getCharacters().isEmpty() && replacement == null) {
            return false;
        }

        location.getCharacters().forEach(character -> character.setLocation(replacement));
        characters.saveAll(location.getCharacters());
        locations.delete(location);
        return true;
    }
}
