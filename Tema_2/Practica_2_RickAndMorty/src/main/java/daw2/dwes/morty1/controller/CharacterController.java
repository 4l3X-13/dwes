package daw2.dwes.morty1.controller;

import daw2.dwes.morty1.dto.CharacterDTO;
import daw2.dwes.morty1.dto.CharacterSearchDTO;
import daw2.dwes.morty1.model.Character;
import daw2.dwes.morty1.model.Gender;
import daw2.dwes.morty1.service.CharacterImageService;
import daw2.dwes.morty1.service.EpisodeService;
import daw2.dwes.morty1.service.LocationService;
import daw2.dwes.morty1.service.CharacterService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@Controller
@RequestMapping("/characters")
public class CharacterController {

    private final CharacterService service;
    private final CharacterImageService imageService;
    private final LocationService locationService;
    private final EpisodeService episodeService;

    public CharacterController(CharacterService service, CharacterImageService imageService,
                               LocationService locationService, EpisodeService episodeService) {
        this.service = service;
        this.imageService = imageService;
        this.locationService = locationService;
        this.episodeService = episodeService;
    }

    @GetMapping({"", "/list"})
    public String list(Model model) {
        CharacterSearchDTO search = new CharacterSearchDTO();
        model.addAttribute("search", search);
        model.addAttribute("characters", service.search(search));
        return "characters/list";
    }

    @PostMapping
    public String search(@ModelAttribute("search") CharacterSearchDTO search, Model model) {
        model.addAttribute("search", search);
        model.addAttribute("characters", service.search(search));
        return "characters/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        CharacterDTO character = new CharacterDTO();
        character.setGender(Gender.Unknown);
        var availableLocations = locationService.findAll();
        if (!availableLocations.isEmpty()) {
            character.setLocationId(availableLocations.get(0).getId());
        }
        addFormAttributes(model, character);
        return "characters/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("character") CharacterDTO character,
                         BindingResult bindingResult, Model model) {
        validateRelationships(character, bindingResult);
        if (bindingResult.hasErrors()) {
            addFormAttributes(model, character);
            return "characters/form";
        }

        service.create(character);
        return "redirect:/characters";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        addFormAttributes(model, service.findFormById(id));
        return "characters/form";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("character") CharacterDTO formCharacter,
                       BindingResult bindingResult, Model model) {
        validateRelationships(formCharacter, bindingResult);
        if (bindingResult.hasErrors()) {
            formCharacter.setId(id);
            addFormAttributes(model, formCharacter);
            return "characters/form";
        }

        service.update(id, formCharacter);
        return "redirect:/characters";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/characters";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("character", service.findById(id));
        return "characters/detail";
    }

    @GetMapping(value = "/{id}/image", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<byte[]> image(@PathVariable Long id) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePublic())
                .body(imageService.findImage(id));
    }

    private void addFormAttributes(Model model, CharacterDTO character) {
        model.addAttribute("character", character);
        model.addAttribute("genders", Arrays.asList(Gender.values()));
        model.addAttribute("locations", locationService.findAll());
        model.addAttribute("episodes", episodeService.findAll());
    }

    private void validateRelationships(CharacterDTO character, BindingResult bindingResult) {
        if (character.getLocationId() != null
                && locationService.findAll().stream().noneMatch(location -> location.getId().equals(character.getLocationId()))) {
            bindingResult.rejectValue("locationId", "location.invalid", "La localización seleccionada no existe.");
        }
        if (character.getEpisodeIds() != null) {
            var availableEpisodeIds = episodeService.findAll().stream().map(episode -> episode.getId()).toList();
            if (character.getEpisodeIds().stream().anyMatch(id -> id == null || !availableEpisodeIds.contains(id))) {
                bindingResult.rejectValue("episodeIds", "episodes.invalid", "Uno o más episodios seleccionados no existen.");
            }
        }
    }
}
