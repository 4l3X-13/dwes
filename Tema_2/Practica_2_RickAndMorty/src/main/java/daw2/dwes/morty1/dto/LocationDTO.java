package daw2.dwes.morty1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class LocationDTO {

    private Long id;

    @NotBlank(message = "El nombre de la localización es obligatorio.")
    @Size(max = 255, message = "El nombre no puede superar los 255 caracteres.")
    private String name;

    @Size(max = 255, message = "El tipo no puede superar los 255 caracteres.")
    private String type;

    @Size(max = 255, message = "La dimensión no puede superar los 255 caracteres.")
    private String dimension;

    private List<Long> characterIds = new ArrayList<>();
}
