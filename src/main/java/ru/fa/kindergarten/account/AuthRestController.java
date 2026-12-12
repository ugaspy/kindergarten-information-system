package ru.fa.kindergarten.account;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Public authentication-related API. */
@RestController
@RequestMapping("/api/auth")
public class AuthRestController {
    private final UserAccountService service;

    /**
     * Creates the controller.
     * @param service service responsible for account operations
     */
    public AuthRestController(UserAccountService service) {
        this.service = service;
    }

    /**
     * Registers a parent account.
     * @param request validated registration values
     * @return created account returned by the service
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserSummary register(@Valid @RequestBody RegistrationRequest request) {
        return service.registerParent(request);
    }
}
