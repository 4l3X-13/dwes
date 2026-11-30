package daw2.dwes.morty1.controller;

import daw2.dwes.morty1.dto.LocationDTO;
import daw2.dwes.morty1.service.CharacterService;
import daw2.dwes.morty1.service.LocationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/locations")
public class LocationController {

    private final LocationService service;
    private final CharacterService characterService;

    public LocationController(LocationService service, CharacterService characterService) {
        this.service = service;
        this.characterService = characterService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("locations", service.findAll());
        return "locations/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        addFormAttributes(model, new LocationDTO());
        return "locations/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("location") LocationDTO location,
                         BindingResult bindingResult, Model model) {
        validateCharacters(location, bindingResult);
        if (bindingResult.hasErrors()) {
            addFormAttributes(model, location);
            return "locations/form";
        }

        service.create(location);
        return "redirect:/locations";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("location", service.findById(id));
        return "locations/detail";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        addFormAttributes(model, service.findFormById(id));
        return "locations/form";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("location") LocationDTO formLocation,
                       BindingResult bindingResult, Model model) {
        validateCharacters(formLocation, bindingResult);
        if (bindingResult.hasErrors()) {
            formLocation.setId(id);
            addFormAttributes(model, formLocation);
            return "locations/form";
        }

        service.update(id, formLocation);
        return "redirect:/locations";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!service.delete(id)) {
            redirectAttributes.addFlashAttribute("error",
                    "No se puede eliminar la única localización que tiene personajes.");
        }
        return "redirect:/locations";
    }

    private void addFormAttributes(Model model, LocationDTO location) {
        model.addAttribute("location", location);
        model.addAttribute("characters", characterService.findAll());
    }

    private void validateCharacters(LocationDTO location, BindingResult bindingResult) {
        if (location.getCharacterIds() == null) {
            return;
        }
        var availableIds = characterService.findAll().stream().map(character -> character.getId()).toList();
        if (location.getCharacterIds().stream().anyMatch(id -> id == null || !availableIds.contains(id))) {
            bindingResult.rejectValue("characterIds", "characters.invalid", "Uno o más personajes seleccionados no existen.");
        }
    }
}
