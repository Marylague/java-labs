package ru.mariLague.Controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mariLague.Entities.SimpleUserRegistration;
import ru.mariLague.Services.UserService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    @PostMapping("/register")
    public void register(@RequestBody SimpleUserRegistration simpleUser) {
        service.register(simpleUser);
    }

    @PostMapping("/registAdmin")
    public void registerAdmin(@RequestBody SimpleUserRegistration simpleUser) {
        service.registerAsAdmin(simpleUser);
    }
}