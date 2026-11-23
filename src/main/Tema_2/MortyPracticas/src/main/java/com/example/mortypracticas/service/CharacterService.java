package com.example.mortypracticas.service;

import com.example.mortypracticas.dto.CharacterDTO;
import com.example.mortypracticas.model.Character;
import com.example.mortypracticas.model.Episode;
import com.example.mortypracticas.model.Location;
import com.example.mortypracticas.repository.CharacterRepository;
import com.example.mortypracticas.repository.EpisodeRepository;
import com.example.mortypracticas.repository.LocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class CharacterService {

    private final CharacterRepository characterRepository;
    private final LocationRepository locationRepository;
    private final EpisodeRepository episodeRepository;

    public CharacterService(CharacterRepository characterRepository,
                            LocationRepository locationRepository,
                            EpisodeRepository episodeRepository) {
        this.characterRepository = characterRepository;
        this.locationRepository = locationRepository;
        this.episodeRepository = episodeRepository;
    }

    @Transactional(readOnly = true)
    public List<Character> search(String name, String locationName) {
        return characterRepository.search(normalize(name), normalize(locationName));
    }

    @Transactional(readOnly = true)
    public Character findById(Long id) {
        return characterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Personaje no encontrado"));
    }

    @Transactional
    public Character save(CharacterDTO dto, Long id) {
        Character character = id == null ? new Character() : findById(id);
        Location location = locationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Localización no encontrada"));
        List<Episode> episodes = episodeRepository.findAllById(dto.getEpisodeIds());

        character.setName(dto.getName().trim());
        character.setStatus(dto.getStatus().trim());
        character.setSpecies(dto.getSpecies().trim());
        character.setType(dto.getType().trim());
        character.setGender(dto.getGender());
        character.setWeight(dto.getWeight());
        character.setHeight(dto.getHeight());
        character.setImage(dto.getImage() == null ? "" : dto.getImage().trim());
        character.setLocation(location);
        character.setEpisodes(episodes);

        return characterRepository.save(character);
    }

    @Transactional
    public void delete(Long id) {
        if (!characterRepository.existsById(id)) {
            throw new ResponseStatusException(NOT_FOUND, "Personaje no encontrado");
        }
        characterRepository.deleteById(id);
    }

    public CharacterDTO toDTO(Character character) {
        CharacterDTO dto = new CharacterDTO();
        dto.setId(character.getId());
        dto.setName(character.getName());
        dto.setStatus(character.getStatus());
        dto.setSpecies(character.getSpecies());
        dto.setType(character.getType());
        dto.setGender(character.getGender());
        dto.setWeight(character.getWeight());
        dto.setHeight(character.getHeight());
        dto.setImage(character.getImage());
        dto.setLocationId(character.getLocation() == null ? null : character.getLocation().getId());
        dto.setEpisodeIds(character.getEpisodes().stream().map(Episode::getId).toList());
        return dto;
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
