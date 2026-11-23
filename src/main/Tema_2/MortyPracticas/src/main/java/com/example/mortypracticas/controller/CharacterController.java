package com.example.mortypracticas.controller;

import com.example.mortypracticas.dto.CharacterDTO;
import com.example.mortypracticas.dto.CharacterSearchDTO;
import com.example.mortypracticas.model.Character;
import com.example.mortypracticas.model.Episode;
import com.example.mortypracticas.model.Gender;
import com.example.mortypracticas.model.Location;
import com.example.mortypracticas.repository.EpisodeRepository;
import com.example.mortypracticas.repository.LocationRepository;
import com.example.mortypracticas.service.CharacterService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/characters")
public class CharacterController {

    private final CharacterService characterService;
    private final LocationRepository locationRepository;
    private final EpisodeRepository episodeRepository;

    public CharacterController(CharacterService characterService,
                               LocationRepository locationRepository,
                               EpisodeRepository episodeRepository) {
        this.characterService = characterService;
        this.locationRepository = locationRepository;
        this.episodeRepository = episodeRepository;
    }

    @GetMapping
    public String list(@ModelAttribute("search") CharacterSearchDTO search, Model model) {
        model.addAttribute("characters", characterService.search(search.getName(), search.getLocationName()));
        return "characters/list";
    }

    @PostMapping
    public String search(@ModelAttribute("search") CharacterSearchDTO search, Model model) {
        model.addAttribute("characters", characterService.search(search.getName(), search.getLocationName()));
        return "characters/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("character", new CharacterDTO());
        addFormOptions(model, false);
        return "characters/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("character") CharacterDTO dto,
                         BindingResult result, Model model) {
        validateReferences(dto, result);
        if (result.hasErrors()) {
            addFormOptions(model, false);
            return "characters/form";
        }
        characterService.save(dto, null);
        return "redirect:/characters";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Character character = characterService.findById(id);
        model.addAttribute("character", characterService.toDTO(character));
        addFormOptions(model, true);
        return "characters/form";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("character") CharacterDTO dto,
                       BindingResult result, Model model) {
        validateReferences(dto, result);
        if (result.hasErrors()) {
            addFormOptions(model, true);
            return "characters/form";
        }
        characterService.save(dto, id);
        return "redirect:/characters";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        characterService.delete(id);
        return "redirect:/characters";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("character", characterService.findById(id));
        return "characters/detail";
    }

    private void addFormOptions(Model model, boolean editing) {
        List<Location> locations = locationRepository.findAll(Sort.by("name"));
        List<Episode> episodes = episodeRepository.findAll(Sort.by("name"));
        model.addAttribute("locations", locations);
        model.addAttribute("episodes", episodes);
        model.addAttribute("genders", Gender.values());
        model.addAttribute("editing", editing);
    }

    private void validateReferences(CharacterDTO dto, BindingResult result) {
        if (!result.hasFieldErrors("locationId")
                && dto.getLocationId() != null
                && !locationRepository.existsById(dto.getLocationId())) {
            result.rejectValue("locationId", "notFound", "La localización seleccionada no existe.");
        }
        if (!result.hasFieldErrors("episodeIds")
                && dto.getEpisodeIds() != null
                && !dto.getEpisodeIds().contains(null)) {
            long validEpisodes = episodeRepository.findAllById(dto.getEpisodeIds()).size();
            if (validEpisodes != dto.getEpisodeIds().stream().distinct().count()) {
                result.rejectValue("episodeIds", "notFound", "Alguno de los episodios seleccionados no existe.");
            }
        }
    }
}
