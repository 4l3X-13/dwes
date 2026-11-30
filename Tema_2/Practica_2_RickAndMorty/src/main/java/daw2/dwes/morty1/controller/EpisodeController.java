package daw2.dwes.morty1.controller;

import daw2.dwes.morty1.model.Episode;
import daw2.dwes.morty1.service.EpisodeService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;

@Controller
@RequestMapping("/episodes")
public class EpisodeController {

    private final EpisodeService service;

    public EpisodeController(EpisodeService service) {
        this.service = service;
    }

    @GetMapping
    public String listEpisodes(Model model) {
        model.addAttribute("episodes", service.findAll());
        return "episodes/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        Episode episode = new Episode();
        episode.setAirDate(LocalDate.now());
        addFormAttributes(model, episode);
        return "episodes/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute Episode episode, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            addFormAttributes(model, episode);
            return "episodes/form";
        }

        service.create(episode);
        return "redirect:/episodes";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        addFormAttributes(model, service.findById(id));
        return "episodes/form";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute Episode formEpisode,
                       BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            formEpisode.setId(id);
            addFormAttributes(model, formEpisode);
            return "episodes/form";
        }

        service.update(id, formEpisode);
        return "redirect:/episodes";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/episodes";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("episode", service.findById(id));
        return "episodes/detail";
    }

    private void addFormAttributes(Model model, Episode episode) {
        model.addAttribute("episode", episode);
    }
}
