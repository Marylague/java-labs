package ru.mariLague.Entities.DTO.ResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Sort;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class PageRequestDto {

    private int page;

    private int size;

    private String sortBy;

    private Sort.Direction sortDirection;
}
