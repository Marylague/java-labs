package ru.mariLague.Entities.DTO.Owner;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.mariLague.Entities.BreedColors.Colors;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OwnerSearchRequest {

    private String name;

    private int page;

    private int size;
}