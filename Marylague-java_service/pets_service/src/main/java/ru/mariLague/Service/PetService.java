package ru.mariLague.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mariLague.Entities.BreedColors.Colors;
import ru.mariLague.Entities.DTO.DataPet;
import ru.mariLague.Entities.Pet;
import ru.mariLague.ExceptionsLogic.PetIdMismatchException;
import ru.mariLague.ExceptionsLogic.PetNotFoundException;
import ru.mariLague.Repositories.PetRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class PetService {
    private final PetRepository petRepository;

    public DataPet save(DataPet pet) {
        return new DataPet(petRepository.save(new Pet(pet)));
    }

    public void deleteById(long id) {
        if (!petRepository.existsById(id)) {
            throw new PetNotFoundException("Pet with id " + id + " not found");
        }

        petRepository.deleteById(id);
    }

    public void deleteAll() {
        petRepository.deleteAll();
    }

    public DataPet update(DataPet pet, Long id) {
        if (pet.getId() != id) {
            throw new PetIdMismatchException("Pet id mismatch " + pet.getId() + " != " + id);
        }

        if (!petRepository.existsById(id)) {
            throw new PetNotFoundException("Pet with id " + pet.getId() + " not found");
        }

        Pet existing = petRepository.findById(pet.getId())
                .orElseThrow(() -> new RuntimeException("Pet not found"));

        if (pet.getName() != null) {
            existing.setName(pet.getName());
        }
        if (pet.getBirthday() != null) {
            existing.setBirthday(pet.getBirthday());
        }
        if (pet.getBreed() != null) {
            existing.setBreed(pet.getBreed());
        }
        if (pet.getColor() != null) {
            existing.setColor(pet.getColor());
        }
        if (pet.getOwnerId() != null) {
            existing.setOwnerId(pet.getOwnerId());
        }
        if (pet.getFriendIds() != null) {
            existing.setFriendIds(pet.getFriendIds());
        }

        return new DataPet(petRepository.save(existing));
    }

    public DataPet getById(long id) {
        if (!petRepository.existsById(id)) {
            throw new PetNotFoundException("Pet with id " + id + " not found");
        }

        return new DataPet(petRepository.getOne(id));
    }

    public Page<DataPet> getAll(Pageable pageable) {
        return petRepository.findAll(pageable)
                .map(DataPet::new);
    }

    public Page<DataPet> findByName(String name, Pageable pageable) {
        return petRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(DataPet::new);
    }

    public Page<DataPet> findByColor(Colors color, Pageable pageable) {
        return petRepository.findByColor(color, pageable)
                .map(DataPet::new);
    }

    public Page<DataPet> findByBreed(String breed, Pageable pageable) {
        return petRepository.findByBreed(breed, pageable)
                .map(DataPet::new);
    }
}
