package ru.mariLague.Entitys.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.mariLague.Entitys.Owner;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class DataOwner {

    private long id;

    private String name;

    private LocalDate birthday;

    private Set<Long> petIds = new HashSet<>();

    public DataOwner(Owner owner) {
        this.id = owner.getId();
        this.name = owner.getName();
        this.birthday = owner.getBirthday();
        this.petIds = owner.getPetIds();
    }

    public DataOwner(String name, LocalDate birthday) {
        this.name = name;
        this.birthday = birthday;
    }
}
