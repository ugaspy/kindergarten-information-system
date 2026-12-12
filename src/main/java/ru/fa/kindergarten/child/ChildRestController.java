package ru.fa.kindergarten.child;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST API for child records. */
@RestController
@RequestMapping("/api/children")
public class ChildRestController {
    private final ChildService service;

    /**
     * Creates the controller.
     * @param service service responsible for child record operations
     */
    public ChildRestController(ChildService service) { this.service = service; }

    /**
     * Lists and searches children with pagination and sorting.
     * @param query optional substring of the child's name
     * @param page zero-based page number
     * @param size requested page size
     * @param sort field to sort by
     * @param direction direction of the requested sort
     * @return page of children matching the search and sorting criteria
     */
    @GetMapping
    public Page<Child> list(@RequestParam(defaultValue = "") String query,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "20") int size,
                            @RequestParam(defaultValue = "lastName") String sort,
                            @RequestParam(defaultValue = "ASC") Sort.Direction direction) {
        return service.findAll(query, page, size, sort, direction);
    }

    /**
     * Creates a child record.
     * @param request validated values submitted for the operation
     * @return created child record returned by the service
     */
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Child create(@Valid @RequestBody ChildRequest request) { return service.create(request); }

    /**
     * Updates a child record.
     * @param id identifier of the child record
     * @param request validated values submitted for the operation
     * @return updated child record returned by the service
     */
    @PutMapping("/{id}")
    public Child update(@PathVariable long id, @Valid @RequestBody ChildRequest request) { return service.update(id, request); }

    /**
     * Deletes a child record.
     * @param id identifier of the child record
     */
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) { service.delete(id); }
}

