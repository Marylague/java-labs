package ru.mariLague.Entitys.DTO.ResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.mariLague.Entitys.DTO.DataOwner;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataUpdateOwner {

    private DataOwner owner;

    private Long id;
}
