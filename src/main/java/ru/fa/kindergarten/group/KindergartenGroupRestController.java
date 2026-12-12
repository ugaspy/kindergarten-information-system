package ru.fa.kindergarten.group;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** REST API for kindergarten groups. */
@RestController
@RequestMapping("/api/groups")
public class KindergartenGroupRestController {
    private final KindergartenGroupService service;

    /**
     * Creates the controller.
     * @param service service responsible for kindergarten group operations
     */
    public KindergartenGroupRestController(KindergartenGroupService service) {
        this.service = service;
    }

    /**
     * Lists all groups.
     * @return list of matching kindergarten group entries
     */
    @GetMapping
    public List<KindergartenGroup> list() {
        return service.findAll();
    }

    /**
     * Returns a group by identifier.
     * @param id identifier of the kindergarten group
     * @return matching kindergarten group
     */
    @GetMapping("/{id}")
    public KindergartenGroup get(@PathVariable long id) {
        return service.findById(id);
    }

    /**
     * Creates a group.
     * @param request validated values submitted for the operation
     * @return created kindergarten group returned by the service
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KindergartenGroup create(@Valid @RequestBody KindergartenGroupRequest request) {
        return service.create(request);
    }

    /**
     * Updates a group.
     * @param id identifier of the kindergarten group
     * @param request validated values submitted for the operation
     * @return updated kindergarten group returned by the service
     */
    @PutMapping("/{id}")
    public KindergartenGroup update(@PathVariable long id,
                                     @Valid @RequestBody KindergartenGroupRequest request) {
        return service.update(id, request);
    }

    /**
     * Deletes an empty group.
     * @param id identifier of the kindergarten group
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
