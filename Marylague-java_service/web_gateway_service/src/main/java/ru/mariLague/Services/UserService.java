package ru.mariLague.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mariLague.Entities.DTO.Owner.DataOwner;
import ru.mariLague.Entities.SimpleUserRegistration;
import ru.mariLague.Entities.User;
import ru.mariLague.Entities.UserRoles.Roles;
import ru.mariLague.ExceptionsLogic.OwnerIsEmployedException;
import ru.mariLague.ExceptionsLogic.UserWithThisUsernameAlreadyExistException;
import ru.mariLague.Repositories.UserRepository;

import java.util.Set;

@Service
@Transactional
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final OwnerService ownerService;
    private final PasswordEncoder passwordEncoder;

    public void register(SimpleUserRegistration simpleUser) {
        if (userRepository.existsByUsername(simpleUser.getUsername())) {
            throw new UserWithThisUsernameAlreadyExistException("User with name " + simpleUser.getUsername() + " already exists");
        }

        DataOwner inputOwner = simpleUser.getOwner();

        if (inputOwner == null) {
            throw new IllegalArgumentException("Owner info must be provided");
        }

        if (userRepository.existsByOwnerId(inputOwner.getId())) {
            throw new OwnerIsEmployedException("Owner with id " + inputOwner.getId() + " already used");
        }

        DataOwner savedOwner = ownerService.create(inputOwner);

        User user = new User();
        user.setUsername(simpleUser.getUsername());
        user.setPassword(passwordEncoder.encode(simpleUser.getPassword()));
        user.setRoles(Set.of(Roles.USER));
        user.setOwnerId(savedOwner.getId());

        userRepository.save(user);
    }

    public void registerAsAdmin(SimpleUserRegistration simpleUser) {
        String adminName = "superadmin";
        if (userRepository.existsByUsername(adminName)) {
            throw new UserWithThisUsernameAlreadyExistException("You cant register as admin, admin already exist");
        }

        User user = new User();
        user.setUsername(adminName);
        user.setPassword(passwordEncoder.encode(simpleUser.getPassword()));
        user.setRoles(Set.of(Roles.USER, Roles.ADMIN));

        userRepository.save(user);
    }
}
