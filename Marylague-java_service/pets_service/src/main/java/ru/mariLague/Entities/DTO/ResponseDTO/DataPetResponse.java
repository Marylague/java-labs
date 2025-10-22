package ru.mariLague.Entities.DTO.ResponseDTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataPetResponse {
    @JsonProperty("operation")
    private String operation;

    @JsonProperty("data")
    private String data;

    @JsonProperty("error")
    private String error;

    @JsonProperty("timestamp")
    private long timestamp;
}
