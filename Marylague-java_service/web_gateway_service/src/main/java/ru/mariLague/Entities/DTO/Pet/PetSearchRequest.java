package ru.mariLague.Entities.DTO.Pet;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.mariLague.Entities.BreedColors.Colors;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PetSearchRequest {

    private String breed;

    private Colors color;

    private String name;

    private int page;

    private int size;
}