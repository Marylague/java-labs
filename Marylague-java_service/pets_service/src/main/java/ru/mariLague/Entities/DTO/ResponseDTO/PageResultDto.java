package ru.mariLague.Entities.DTO.ResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class PageResultDto<T> {

    private List<T> content;

    private int pageNumber;

    private int pageSize;

    private long totalElements;
}