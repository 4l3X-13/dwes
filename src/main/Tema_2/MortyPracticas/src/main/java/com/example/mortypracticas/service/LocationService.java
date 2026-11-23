package com.example.mortypracticas.service;

import com.example.mortypracticas.dto.LocationDTO;
import com.example.mortypracticas.model.Character;
import com.example.mortypracticas.model.Location;
import com.example.mortypracticas.repository.CharacterRepository;
import com.example.mortypracticas.repository.LocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class LocationService {

    private final LocationRepository locationRepository;
    private final CharacterRepository characterRepository;

    public LocationService(LocationRepository locationRepository, CharacterRepository characterRepository) {
        this.locationRepository = locationRepository;
        this.characterRepository = characterRepository;
    }

    @Transactional(readOnly = true)
    public List<Location> findAll() {
        return locationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Location findById(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Localización no encontrada"));
    }

    @Transactional
    public Location save(LocationDTO dto, Long id) {
        Location location = id == null ? new Location() : findById(id);
        location.setName(dto.getName().trim());
        location.setType(dto.getType() == null ? "" : dto.getType().trim());
        location.setDimension(dto.getDimension() == null ? "" : dto.getDimension().trim());
        location = locationRepository.save(location);

        Set<Long> selectedIds = new HashSet<>(dto.getCharacterIds());
        List<Character> existingCharacters = characterRepository.findAll();
        for (Character character : existingCharacters) {
            boolean assignedHere = character.getLocation() != null
                    && character.getLocation().getId().equals(location.getId());
            if (assignedHere && !selectedIds.contains(character.getId())) {
                character.setLocation(null);
                characterRepository.save(character);
            } else if (selectedIds.contains(character.getId())) {
                character.setLocation(location);
                characterRepository.save(character);
            }
        }
        return location;
    }

    @Transactional
    public void delete(Long id) {
        Location location = findById(id);
        for (Character character : characterRepository.findAll()) {
            if (character.getLocation() != null && character.getLocation().getId().equals(id)) {
                character.setLocation(null);
                characterRepository.save(character);
            }
        }
        locationRepository.delete(location);
    }

    @Transactional(readOnly = true)
    public LocationDTO toDTO(Location location) {
        LocationDTO dto = new LocationDTO();
        dto.setId(location.getId());
        dto.setName(location.getName());
        dto.setType(location.getType());
        dto.setDimension(location.getDimension());
        dto.setCharacterIds(location.getCharacters().stream().map(Character::getId).toList());
        return dto;
    }
}
