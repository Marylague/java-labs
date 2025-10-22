package ru.mariLague.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.mariLague.Entities.BreedColors.Colors;
import ru.mariLague.Entities.DTO.DataPet;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity(name = "Pet")
@Table(name = "Pets_Info")
@NoArgsConstructor
public class Pet {

    @Getter
    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Getter @Setter
    @Column(nullable = false)
    private String name;

    @Getter @Setter
    @Column(nullable = false, name = "birth_date")
    private LocalDate birthday;

    @Getter @Setter
    private String breed;

    @Getter @Setter
    @Enumerated(EnumType.STRING)
    private Colors color;

    @Getter @Setter
    @JoinColumn(name = "owner_id")
    private Long ownerId;

    @Getter @Setter
    @ElementCollection
    @CollectionTable(name = "pet_friends", joinColumns = @JoinColumn(name = "pet_id"))
    @Column(name = "friend_id")
    private Set<Long> friendIds = new HashSet<>();

    public Pet(String name, LocalDate birthDate, String breed, Colors color) {
        this.name = name;
        this.birthday = birthDate;
        this.breed = breed;
        this.color = color;
    }

    public Pet(DataPet pet) {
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
}
