package ru.mariLague.Entitys.DTO.ResponseDTO;

import lombok.Data;

@Data
public class OwnerSearchRequest {

    private String name;

    private int page;

    private int size;
}
