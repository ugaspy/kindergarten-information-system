package ru.fa.kindergarten.child;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.kindergarten.common.ResourceNotFoundException;
import ru.fa.kindergarten.group.KindergartenGroup;
import ru.fa.kindergarten.group.KindergartenGroupRepository;

import java.util.List;

/** Application service for child search and CRUD operations. */
@Service
@Transactional(readOnly = true)
public class ChildService {
    private final ChildRepository childRepository;
    private final KindergartenGroupRepository groupRepository;

    /**
     * Creates the service with explicit dependencies.
     * @param childRepository stores child records
     * @param groupRepository resolves group assignments
     */
    public ChildService(ChildRepository childRepository, KindergartenGroupRepository groupRepository) {
        this.childRepository = childRepository;
        this.groupRepository = groupRepository;
    }

    /**
     * Returns a page of children using an allow-list of sortable fields.
     * @param query optional substring of the first or last name
     * @param page zero-based page number
     * @param size requested page size, clamped to 1–100
     * @param sort requested field, with last name as the fallback
     * @param direction sorting direction
     * @return matching children with pagination metadata
     */
    public Page<Child> findAll(String query, int page, int size, String sort, Sort.Direction direction) {
        String safeSort = switch (sort == null ? "lastName" : sort) {
            case "firstName", "birthDate" -> sort;
            default -> "lastName";
        };
        PageRequest request = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 100), Sort.by(direction, safeSort));
        return query == null || query.isBlank()
                ? childRepository.findAll(request)
                : childRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(query.trim(), query.trim(), request);
    }

    /**
     * Looks up a child.
     * @param id child identifier
     * @return existing child
     * @throws ResourceNotFoundException if the child is absent
     */
    public Child findById(long id) {
        return childRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ребенок не найден"));
    }

    /**
     * Loads available children for a selection control.
     * @return children sorted by last and first name
     */
    public List<Child> findAllForSelection() {
        return childRepository.findAll(Sort.by(Sort.Direction.ASC, "lastName", "firstName"));
    }

    /**
     * Creates a child with the specified group.
     * @param request validated child details
     * @return saved child
     * @throws ResourceNotFoundException if the group is absent
     */
    @Transactional
    public Child create(ChildRequest request) {
        KindergartenGroup group = requireGroup(request.groupId());
        return childRepository.save(new Child(request.firstName(), request.lastName(), request.birthDate(), request.parentFullName(), request.parentPhone(), group));
    }

    /**
     * Updates the editable fields and group of an existing child.
     * @param id child identifier
     * @param request validated replacement details
     * @return updated child
     * @throws ResourceNotFoundException if the child or group is absent
     */
    @Transactional
    public Child update(long id, ChildRequest request) {
        Child child = findById(id);
        child.update(request.firstName(), request.lastName(), request.birthDate(), request.parentFullName(), request.parentPhone(), requireGroup(request.groupId()));
        return child;
    }

    /**
     * Deletes a child record.
     * @param id child identifier
     * @throws ResourceNotFoundException if the child is absent
     */
    @Transactional
    public void delete(long id) {
        if (!childRepository.existsById(id)) throw new ResourceNotFoundException("Ребенок не найден");
        childRepository.deleteById(id);
    }

    private KindergartenGroup requireGroup(Long id) {
        return groupRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Группа не найдена"));
    }
}

