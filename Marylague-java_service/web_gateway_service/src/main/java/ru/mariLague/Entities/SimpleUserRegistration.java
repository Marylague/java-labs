package ru.mariLague.Entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.mariLague.Entities.DTO.Owner.DataOwner;

@Getter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SimpleUserRegistration {

    private String username;

    private String password;

    private DataOwner owner;
}
