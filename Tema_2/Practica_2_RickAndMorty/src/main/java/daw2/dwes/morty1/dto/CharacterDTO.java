package daw2.dwes.morty1.dto;

import daw2.dwes.morty1.model.Gender;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CharacterDTO {

    private Long id;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 255, message = "El nombre no puede superar los 255 caracteres.")
    private String name;

    @NotBlank(message = "El estado es obligatorio.")
    @Size(max = 50, message = "El estado no puede superar los 50 caracteres.")
    private String status;

    @NotBlank(message = "La especie es obligatoria.")
    @Size(max = 100, message = "La especie no puede superar los 100 caracteres.")
    private String species;

    @NotBlank(message = "El tipo es obligatorio.")
    @Size(max = 100, message = "El tipo no puede superar los 100 caracteres.")
    private String type;

    @NotNull(message = "El género es obligatorio.")
    private Gender gender;

    @NotNull(message = "Selecciona una localización.")
    @Positive(message = "Selecciona una localización válida.")
    private Long locationId;

    @NotEmpty(message = "Selecciona al menos un episodio.")
    private List<@NotNull @Positive Long> episodeIds = new ArrayList<>();

    @Size(max = 255, message = "La URL de la imagen no puede superar los 255 caracteres.")
    private String image;

    @NotNull(message = "El peso es obligatorio.")
    @DecimalMin(value = "0", inclusive = false, message = "El peso debe ser mayor que 0.")
    @DecimalMax(value = "1000000", inclusive = false, message = "El peso debe ser menor que 1000000.")
    private Float weight;

    @NotNull(message = "La altura es obligatoria.")
    @DecimalMin(value = "0", inclusive = false, message = "La altura debe ser mayor que 0.")
    @DecimalMax(value = "1000000", inclusive = false, message = "La altura debe ser menor que 1000000.")
    private Float height;
}
