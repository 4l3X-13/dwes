package daw2.dwes.morty1.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "episodes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Episode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del episodio es obligatorio.")
    @Size(max = 255, message = "El nombre no puede superar los 255 caracteres.")
    private String name;

    @NotNull(message = "La fecha de emisión es obligatoria.")
    private LocalDate airDate;

    @NotBlank(message = "El código del episodio es obligatorio.")
    @Size(max = 20, message = "El código no puede superar los 20 caracteres.")
    private String episodeCode;

    @ManyToMany(mappedBy = "episodes", fetch = FetchType.LAZY)
    private List<Character> characters = new ArrayList<>();

    public Episode(Long id, String name, LocalDate airDate, String episodeCode) {
        this.id = id;
        this.name = name;
        this.airDate = airDate;
        this.episodeCode = episodeCode;
        this.characters = new ArrayList<>();
    }
}
