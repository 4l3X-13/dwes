package com.example.mortypracticas.controller;

import com.example.mortypracticas.repository.EpisodeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Controller
@RequestMapping("/episodes")
public class EpisodeController {

    private final EpisodeRepository episodeRepository;

    public EpisodeController(EpisodeRepository episodeRepository) {
        this.episodeRepository = episodeRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("episodes", episodeRepository.findAll(Sort.by("name")));
        return "episodes/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("episode", episodeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Episodio no encontrado")));
        return "episodes/detail";
    }
}
