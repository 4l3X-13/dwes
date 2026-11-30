package daw2.dwes.morty1.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "locations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre de la localización es obligatorio.")
    @Size(max = 255, message = "El nombre no puede superar los 255 caracteres.")
    private String name;

    @Size(max = 255, message = "El tipo no puede superar los 255 caracteres.")
    private String type;

    @Size(max = 255, message = "La dimensión no puede superar los 255 caracteres.")
    private String dimension;

    @OneToMany(mappedBy = "location", fetch = FetchType.LAZY)
    private List<Character> characters = new ArrayList<>();

    public Location(Long id, String name, String type, String dimension) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.dimension = dimension;
        this.characters = new ArrayList<>();
    }
}
