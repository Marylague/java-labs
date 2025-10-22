package ru.mariLague.Entities.DTO.Pet;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
