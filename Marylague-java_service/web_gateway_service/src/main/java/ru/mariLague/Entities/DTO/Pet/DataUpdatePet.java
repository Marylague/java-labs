package ru.mariLague.Entities.DTO.Pet;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataUpdatePet {

    private long id;

    private DataPet pet;
}