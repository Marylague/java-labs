package ru.mariLague.Entities.DTO.ResponseDTO;

import lombok.Data;
import ru.mariLague.Entities.BreedColors.Colors;

@Data
public class PetSearchRequest {

    private String name;

    private String breed;

    private Colors color;

    private int page;

    private int size;
}