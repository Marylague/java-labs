package ru.mariLague.Controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.mariLague.Entities.BreedColors.Colors;
import ru.mariLague.Entities.DTO.Owner.DataOwner;
import ru.mariLague.Entities.DTO.PageRequestDto;
import ru.mariLague.Entities.DTO.Pet.DataPet;
import ru.mariLague.Entities.DTO.Pet.PetSearchRequest;
import ru.mariLague.Services.OwnerService;
import ru.mariLague.Services.PetService;
import ru.mariLague.Services.SecurityService;

@RestController
@RequestMapping("api/pets")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class PetController {

    private final PetService service;
    private final OwnerService ownerService;
    private final SecurityService securityService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DataPet create(@RequestBody DataPet pet) {
        if (securityService.isAdmin()) {
            return service.create(pet);
        }

        DataOwner currentOwner = securityService.getCurrentOwner();
        if (pet.getOwnerId() != null && pet.getOwnerId() != currentOwner.getId()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can't create this pet, you're not its owner.");
        }

        pet.setOwnerId(currentOwner.getId());

        DataPet returnedPet = service.create(pet);

        currentOwner.addPetId(returnedPet.getId());
        ownerService.update(currentOwner.getId(), currentOwner);

        return returnedPet;
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@securityService.canModifyPet(#id)")
    public void deleteById(@PathVariable long id) {
        DataOwner currentOwner = securityService.getCurrentOwner();
        currentOwner.removePetId(id);
        ownerService.update(currentOwner.getId(), currentOwner);
        service.delete(id);
    }

    @DeleteMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteAll() {
        DataOwner currentOwner = securityService.getCurrentOwner();
        currentOwner.removeAllPetIds();
        ownerService.update(currentOwner.getId(), currentOwner);
        service.deleteAll();
    }

    @PutMapping("/{id}")
    @PreAuthorize("@securityService.canModifyPet(#id)")
    public DataPet update(@RequestBody DataPet pet, @PathVariable(name = "id") long id) {
        return service.update(id, pet);
    }

    @GetMapping("/{id}")
    public DataPet getById(@PathVariable long id) {
        return service.get(id);
    }

    @GetMapping
    public Page<DataPet> getAll(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "1") int size,
            @RequestParam(name = "sort", defaultValue = "name") String sort,
            @RequestParam(name = "direction", defaultValue = "asc") String direction

    ) {
        Pageable pageable = createPageable(page, size, sort, direction);
        return service.getAll(new PageRequestDto(page, size));
    }

    @GetMapping("/search/by-breed")
    public Page<DataPet> searchByBreed(
            @RequestParam(name = "breed", required = true) String breed,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "1") int size,
            @RequestParam(name = "sort", defaultValue = "name") String sort,
            @RequestParam(name = "direction", defaultValue = "asc") String direction
    ) {
        Pageable pageable = createPageable(page, size, sort, direction);
        return service.findByBreed(new PetSearchRequest(breed, null, null, page, size));
    }

    @GetMapping("/search/by-name")
    public Page<DataPet> searchByName(
            @RequestParam(name = "name", required = true) String name,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "1") int size,
            @RequestParam(name = "sort", defaultValue = "name") String sort,
            @RequestParam(name = "direction", defaultValue = "asc") String direction
    ) {
        Pageable pageable = createPageable(page, size, sort, direction);
        return service.findByName(new PetSearchRequest(null, null, name, page, size));
    }

    @GetMapping("/search/by-color")
    public Page<DataPet> searchByColor(
            @RequestParam(name = "color", required = true) Colors color,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "1") int size,
            @RequestParam(name = "sort", defaultValue = "name") String sort,
            @RequestParam(name = "direction", defaultValue = "asc") String direction
    ) {
        Pageable pageable = createPageable(page, size, sort, direction);
        return service.findByColor(new PetSearchRequest(null, color, null, page, size));
    }

    private Pageable createPageable(int page, int size, String sort, String direction) {
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return PageRequest.of(page, size, Sort.by(sortDirection, sort));
    }
}
