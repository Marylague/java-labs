package ru.mariLague.Entitys;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.mariLague.Entitys.DTO.DataOwner;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "Owners_Info")
@NoArgsConstructor
public class Owner {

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
    @ElementCollection
    @CollectionTable(name = "owner_pets", joinColumns = @JoinColumn(name = "owner_id"))
    @Column(name = "pet_id")
    private Set<Long> petIds = new HashSet<>();

    public Owner(String name, LocalDate birthday) {
        this.name = name;
        this.birthday = birthday;
    }

    public Owner(DataOwner owner) {
        this.id = owner.getId();
        this.name = owner.getName();
        this.birthday = owner.getBirthday();
        this.petIds = owner.getPetIds();
    }
}