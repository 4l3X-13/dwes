package daw2.dwes.morty1.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "characters")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Character {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 255, message = "El nombre no puede superar los 255 caracteres.")
    private String name;

    @Size(max = 50, message = "El estado no puede superar los 50 caracteres.")
    private String status;

    @Size(max = 100, message = "La especie no puede superar los 100 caracteres.")
    private String species;

    @Size(max = 100, message = "El tipo no puede superar los 100 caracteres.")
    private String type;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    @Size(max = 255, message = "La URL de la imagen no puede superar los 255 caracteres.")
    @Column(name = "image_url")
    private String image;

    @PositiveOrZero(message = "El peso debe ser cero o superior.")
    private Float weight;

    @PositiveOrZero(message = "La altura debe ser cero o superior.")
    private Float height;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "character_episode",
            joinColumns = @JoinColumn(name = "character_id"),
            inverseJoinColumns = @JoinColumn(name = "episode_id")
    )
    private List<Episode> episodes = new ArrayList<>();
}
