package ru.fa.kindergarten.account;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Administrator API for account roles and account availability. */
@RestController
@RequestMapping("/api/admin/users")
public class UserAdminRestController {
    private final UserAccountService service;

    /**
     * Creates the controller.
     * @param service service responsible for account operations
     */
    public UserAdminRestController(UserAccountService service) {
        this.service = service;
    }

    /**
     * Lists accounts without password hashes.
     * @return list of matching account entries
     */
    @GetMapping
    public List<UserSummary> list() {
        return service.findAll();
    }

    /**
     * Changes an account role.
     * @param id identifier of the account
     * @param request validated values submitted for the operation
     * @return updated account returned by the service
     */
    @PatchMapping("/{id}/role")
    public UserSummary changeRole(@PathVariable long id, @Valid @RequestBody RoleUpdateRequest request) {
        return service.changeRole(id, request.role());
    }

    /**
     * Enables or disables an account.
     * @param id identifier of the account
     * @param value whether the target account should be enabled
     * @return updated account returned by the service
     */
    @PatchMapping("/{id}/enabled")
    public UserSummary changeEnabled(@PathVariable long id, @RequestParam boolean value) {
        return service.changeEnabled(id, value);
    }
}
