package com.example.mortypracticas.controller;

import com.example.mortypracticas.dto.LocationDTO;
import com.example.mortypracticas.model.Character;
import com.example.mortypracticas.model.Location;
import com.example.mortypracticas.repository.CharacterRepository;
import com.example.mortypracticas.service.LocationService;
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
@RequestMapping("/locations")
public class LocationController {

    private final LocationService locationService;
    private final CharacterRepository characterRepository;

    public LocationController(LocationService locationService, CharacterRepository characterRepository) {
        this.locationService = locationService;
        this.characterRepository = characterRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("locations", locationService.findAll());
        return "locations/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("location", new LocationDTO());
        addFormOptions(model, false);
        return "locations/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("location") LocationDTO dto,
                         BindingResult result, Model model) {
        validateCharacters(dto, result);
        if (result.hasErrors()) {
            addFormOptions(model, false);
            return "locations/form";
        }
        locationService.save(dto, null);
        return "redirect:/locations";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Location location = locationService.findById(id);
        model.addAttribute("location", locationService.toDTO(location));
        addFormOptions(model, true);
        return "locations/form";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("location") LocationDTO dto,
                       BindingResult result, Model model) {
        validateCharacters(dto, result);
        if (result.hasErrors()) {
            addFormOptions(model, true);
            return "locations/form";
        }
        locationService.save(dto, id);
        return "redirect:/locations";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        locationService.delete(id);
        return "redirect:/locations";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("location", locationService.findById(id));
        return "locations/detail";
    }

    private void addFormOptions(Model model, boolean editing) {
        model.addAttribute("characters", characterRepository.findAll(Sort.by("name")));
        model.addAttribute("editing", editing);
    }

    private void validateCharacters(LocationDTO dto, BindingResult result) {
        if (result.hasFieldErrors("characterIds")
                || dto.getCharacterIds() == null
                || dto.getCharacterIds().contains(null)) {
            return;
        }
        long validCharacters = characterRepository.findAllById(dto.getCharacterIds()).size();
        if (validCharacters != dto.getCharacterIds().stream().distinct().count()) {
            result.rejectValue("characterIds", "notFound", "Alguno de los personajes seleccionados no existe.");
        }
    }
}
