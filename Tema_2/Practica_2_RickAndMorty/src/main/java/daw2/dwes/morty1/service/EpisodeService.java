package daw2.dwes.morty1.service;

import daw2.dwes.morty1.model.Episode;
import daw2.dwes.morty1.repository.CharacterRepository;
import daw2.dwes.morty1.repository.EpisodeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class EpisodeService {

    private final EpisodeRepository episodes;
    private final CharacterRepository characters;

    public EpisodeService(EpisodeRepository episodes, CharacterRepository characters) {
        this.episodes = episodes;
        this.characters = characters;
    }

    @Transactional(readOnly = true)
    public List<Episode> findAll() {
        return episodes.findAll();
    }

    @Transactional(readOnly = true)
    public Episode findById(Long id) {
        return episodes.findWithCharactersById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Episode create(Episode formEpisode) {
        Episode episode = new Episode();
        episode.setName(formEpisode.getName());
        episode.setAirDate(formEpisode.getAirDate());
        episode.setEpisodeCode(formEpisode.getEpisodeCode());
        return episodes.save(episode);
    }

    public Episode update(Long id, Episode formEpisode) {
        Episode episode = findById(id);
        episode.setName(formEpisode.getName());
        episode.setAirDate(formEpisode.getAirDate());
        episode.setEpisodeCode(formEpisode.getEpisodeCode());
        return episodes.save(episode);
    }

    public void delete(Long id) {
        Episode episode = episodes.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        characters.findAll().forEach(character -> character.getEpisodes().remove(episode));
        episodes.delete(episode);
    }
}
