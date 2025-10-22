package ru.mariLague.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mariLague.Entitys.DTO.DataOwner;
import ru.mariLague.Entitys.Owner;
import ru.mariLague.ExceptionsLogic.OwnerIdMismatchException;
import ru.mariLague.ExceptionsLogic.OwnerNotFoundException;
import ru.mariLague.Repository.OwnerRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class OwnerService {

    private final OwnerRepository repository;

    public DataOwner save(DataOwner owner) {
        return new DataOwner(repository.save(new Owner(owner)));
    }

    public void deleteById(long id) {
        if (!repository.existsById(id)) {
            throw new OwnerNotFoundException("Owner with id " + id + " not found");
        }

        repository.deleteById(id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public DataOwner update(DataOwner owner, long id) {
        if (owner.getId() != id) {
            throw new OwnerIdMismatchException("Owner id mismatch " + owner.getId() + " != " + id);
        }

        if (!repository.existsById(id)) {
            throw new OwnerNotFoundException("Owner with id " + id + " not found");
        }

        return new DataOwner(repository.save(new Owner(owner)));
    }

    public DataOwner getById(long id) {
        if (!repository.existsById(id)) {
            throw new OwnerNotFoundException("Owner with id " + id + " not found");
        }

        return new DataOwner(repository.getOne(id));
    }

    public Page<DataOwner> getAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(DataOwner::new);
    }

    public Page<DataOwner> findByName(String name, Pageable pageable) {
        return repository.findByNameContainingIgnoreCase(name, pageable)
                .map(DataOwner::new);
    }
}
