package ru.mariLague.Entitys.DTO.ResponseDTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataOwnerResponse {
    @JsonProperty("operation")
    private String operation;

    @JsonProperty("data")
    private String data;

    @JsonProperty("error")
    private String error;

    @JsonProperty("timestamp")
    private long timestamp;
}
