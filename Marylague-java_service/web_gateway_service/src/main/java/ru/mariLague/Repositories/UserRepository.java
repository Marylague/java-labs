package ru.mariLague.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mariLague.Entities.User;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String name);

    boolean existsByUsername(String username);

    boolean existsByOwnerId(long ownerId);
}
