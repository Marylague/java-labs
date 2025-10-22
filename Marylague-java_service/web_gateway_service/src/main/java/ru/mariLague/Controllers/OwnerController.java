package ru.mariLague.Controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.mariLague.Entities.DTO.Owner.OwnerSearchRequest;
import ru.mariLague.Entities.DTO.PageRequestDto;
import ru.mariLague.Services.OwnerService;
import ru.mariLague.Entities.DTO.Owner.DataOwner;

@RestController
@RequestMapping("api/owners")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class OwnerController {

    private final OwnerService service;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public DataOwner create(@RequestBody DataOwner owner) {
        return service.create(owner);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteById(@PathVariable long id) {
        service.delete(id);
    }

    @DeleteMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteAll() {
        service.deleteAll();
    }

    @PutMapping("/{id}")
    @PreAuthorize("@securityService.isOwnerOrAdmin(#id)")
    public DataOwner update(@RequestBody DataOwner owner, @PathVariable long id) {
        return service.update(id, owner);
    }

    @GetMapping("/{id}")
    public DataOwner getById(@PathVariable long id) {
        return service.get(id);
    }

    @GetMapping
    public Page<DataOwner> getAll(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sort", defaultValue = "name") String sortField,
            @RequestParam(name = "direction", defaultValue = "asc") String direction
    ) {
        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Sort sort = Sort.by(sortDirection, sortField);

        return service.getAll(new PageRequestDto(page, size));
    }

    @GetMapping("/search")
    public Page<DataOwner> searchByName(
            @RequestParam(name = "name", required = true) String name,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sort", defaultValue = "name") String sortField,
            @RequestParam(name = "direction", defaultValue = "asc") String direction
    ) {
        Sort sort = Sort.by(
                direction.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC,
                sortField
        );

        Pageable pageable = PageRequest.of(page, size, sort);
        return service.findByName(new OwnerSearchRequest(name, page, size));
    }
}
