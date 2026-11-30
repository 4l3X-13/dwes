package daw2.dwes.morty1.service;

import daw2.dwes.morty1.model.Character;
import daw2.dwes.morty1.repository.CharacterRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.regex.Pattern;

@Service
public class CharacterImageService {

    private static final Pattern AVATAR_PATH = Pattern.compile("/api/character/avatar/[0-9]+\\.jpeg");

    private final CharacterRepository characters;
    private final RestClient restClient;

    public CharacterImageService(CharacterRepository characters, RestClient.Builder restClientBuilder) {
        this.characters = characters;
        this.restClient = restClientBuilder.build();
    }

    public byte[] findImage(Long characterId) {
        Character character = characters.findById(characterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        URI imageUri;
        try {
            imageUri = URI.create(character.getImage());
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El personaje no tiene una imagen válida.");
        }

        if (!"https".equalsIgnoreCase(imageUri.getScheme())
                || !"rickandmortyapi.com".equalsIgnoreCase(imageUri.getHost())
                || (imageUri.getPort() != -1 && imageUri.getPort() != 443)
                || imageUri.getUserInfo() != null
                || imageUri.getQuery() != null
                || imageUri.getFragment() != null
                || !AVATAR_PATH.matcher(imageUri.getPath()).matches()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La imagen no pertenece al API de personajes.");
        }

        try {
            byte[] image = restClient.get().uri(imageUri).retrieve().body(byte[].class);
            if (image == null || image.length == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "El API devolvió una imagen vacía.");
            }
            return image;
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No se pudo cargar la imagen del personaje.", exception);
        }
    }
}
