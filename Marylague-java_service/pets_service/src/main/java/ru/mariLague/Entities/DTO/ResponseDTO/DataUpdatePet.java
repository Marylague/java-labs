package ru.mariLague.Entities.DTO.ResponseDTO;

import lombok.*;
import ru.mariLague.Entities.DTO.DataPet;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataUpdatePet {

    private long id;

    private DataPet pet;
}
