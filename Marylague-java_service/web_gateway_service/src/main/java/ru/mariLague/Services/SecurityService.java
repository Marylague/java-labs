package ru.mariLague.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ru.mariLague.Entities.DTO.Owner.DataOwner;
import ru.mariLague.Entities.DTO.Pet.DataPet;
import ru.mariLague.Entities.User;
import ru.mariLague.Repositories.UserRepository;

@Service
@RequiredArgsConstructor
public class SecurityService {

    private final UserRepository userRepository;
    private final PetService petService;
    private final OwnerService ownerService;

    public boolean isOwnerOrAdmin(long ownerId) {
        if (!isAuthenticated()) {
            return false;
        }

        if (isAdmin()) {
            return true;
        }

        return isOwner(ownerId);
    }

    public boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN"));
    }

    public boolean canModifyPet(long petId) {
        if (!isAuthenticated()) {
            return false;
        }

        if (isAdmin()) {
            return true;
        }

        DataPet returnedPet = petService.get(petId);
        if (returnedPet != null && returnedPet.getOwnerId() != null && isOwner(returnedPet.getOwnerId())) {
            return true;
        }
        return false;
    }

    public DataOwner getCurrentOwner() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("User not authenticated");
        }

        String username = auth.getName();
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new AccessDeniedException("User not found");
        }

        if (user.getOwnerId() == null) {
            throw new IllegalStateException("User has no associated owner");
        }

        return ownerService.get(user.getOwnerId());
    }

    private boolean isOwner(long ownerId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userRepository.findByUsername(username);
        return user != null && user.getOwnerId() != null && user.getOwnerId() == ownerId;
    }

    private boolean isAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated();
    }
}
