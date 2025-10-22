package ru.mariLague.Entities.DTO.Owner;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataUpdateOwner {

    private Long id;

    private DataOwner owner;
}
