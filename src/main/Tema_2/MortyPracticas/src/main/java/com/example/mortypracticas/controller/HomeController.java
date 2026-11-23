package com.example.mortypracticas.controller;

import com.example.mortypracticas.repository.CharacterRepository;
import com.example.mortypracticas.repository.EpisodeRepository;
import com.example.mortypracticas.repository.LocationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final CharacterRepository characterRepository;
    private final LocationRepository locationRepository;
    private final EpisodeRepository episodeRepository;

    public HomeController(CharacterRepository characterRepository,
                          LocationRepository locationRepository,
                          EpisodeRepository episodeRepository) {
        this.characterRepository = characterRepository;
        this.locationRepository = locationRepository;
        this.episodeRepository = episodeRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("characterCount", characterRepository.count());
        model.addAttribute("locationCount", locationRepository.count());
        model.addAttribute("episodeCount", episodeRepository.count());
        return "home";
    }
}
