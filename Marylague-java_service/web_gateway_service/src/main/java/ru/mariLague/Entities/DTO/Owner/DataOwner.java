package ru.mariLague.Entities.DTO.Owner;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    public DataOwner(String name, LocalDate birthday) {
        this.name = name;
        this.birthday = birthday;
    }

    public void addPetId(Long petId) {
        petIds.add(petId);
    }

    public void removePetId(Long petId) {
        petIds.remove(petId);
    }

    public void removeAllPetIds() {
        petIds.clear();
    }
}
