package ru.mariLague.Entities.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.mariLague.Entities.BreedColors.Colors;
import ru.mariLague.Entities.Pet;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
public class DataPet {
    @Getter
    @Setter
    private long id;

    @Getter @Setter
    private String name;

    @Getter @Setter
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate birthday;

    @Getter @Setter
    private String breed;

    @Getter @Setter
    private Colors color;

    @Getter @Setter
    private Long ownerId;

    @Getter @Setter
    private Set<Long> friendIds = new HashSet<>();

    public DataPet(Pet pet) {
        this.id = pet.getId();
        this.name = pet.getName();
        this.birthday = pet.getBirthday();
        this.breed = pet.getBreed();
        this.color = pet.getColor();
        if (pet.getOwnerId() != null) {
            this.ownerId = pet.getOwnerId();
        }
        this.friendIds = pet.getFriendIds();
    }

    public DataPet(String name, LocalDate birthday, String breed, Colors color) {
        this.name = name;
        this.birthday = birthday;
        this.breed = breed;
        this.color = color;
    }
}
