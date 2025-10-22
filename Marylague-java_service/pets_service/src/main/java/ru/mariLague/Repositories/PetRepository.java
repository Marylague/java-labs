package ru.mariLague.Repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mariLague.Entities.BreedColors.Colors;
import ru.mariLague.Entities.Pet;

public interface PetRepository extends JpaRepository<Pet, Long> {
    Page<Pet> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Pet> findByColor(Colors color, Pageable pageable);

    Page<Pet> findByBreed(String breed, Pageable pageable);
}
