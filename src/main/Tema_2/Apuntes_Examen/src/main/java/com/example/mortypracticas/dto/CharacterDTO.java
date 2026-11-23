package com.example.mortypracticas.dto;

import com.example.mortypracticas.model.Gender;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.ArrayList;
import java.util.List;

public class CharacterDTO {

    private Long id;

    @NotBlank(message = "El nombre es obligatorio.")
    private String name;

    @NotBlank(message = "El estado es obligatorio.")
    private String status;

    @NotBlank(message = "La especie es obligatoria.")
    private String species;

    @NotBlank(message = "El tipo es obligatorio.")
    private String type;

    @NotNull(message = "Selecciona un género.")
    private Gender gender;

    @NotNull(message = "El peso es obligatorio.")
    @DecimalMin(value = "0", inclusive = false, message = "El peso debe ser mayor que 0.")
    @DecimalMax(value = "1000000", inclusive = false, message = "El peso debe ser menor que 1000000.")
    private Float weight;

    @NotNull(message = "La altura es obligatoria.")
    @DecimalMin(value = "0", inclusive = false, message = "La altura debe ser mayor que 0.")
    @DecimalMax(value = "1000000", inclusive = false, message = "La altura debe ser menor que 1000000.")
    private Float height;

    private String image;

    @NotNull(message = "Selecciona una localización.")
    @Positive(message = "La localización no es válida.")
    private Long locationId;

    @NotEmpty(message = "Selecciona al menos un episodio.")
    private List<@NotNull @Positive Long> episodeIds = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public Float getWeight() {
        return weight;
    }

    public void setWeight(Float weight) {
        this.weight = weight;
    }

    public Float getHeight() {
        return height;
    }

    public void setHeight(Float height) {
        this.height = height;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Long getLocationId() {
        return locationId;
    }

    public void setLocationId(Long locationId) {
        this.locationId = locationId;
    }

    public List<Long> getEpisodeIds() {
        return episodeIds;
    }

    public void setEpisodeIds(List<Long> episodeIds) {
        this.episodeIds = episodeIds;
    }
}
