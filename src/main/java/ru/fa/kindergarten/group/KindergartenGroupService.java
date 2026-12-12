package ru.fa.kindergarten.group;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.kindergarten.child.ChildRepository;
import ru.fa.kindergarten.common.ConflictException;
import ru.fa.kindergarten.common.ResourceNotFoundException;

import java.util.List;

/** Application service for kindergarten group CRUD operations. */
@Service
@Transactional(readOnly = true)
public class KindergartenGroupService {
    private final KindergartenGroupRepository groupRepository;
    private final ChildRepository childRepository;

    /**
     * Creates the service with explicit persistence dependencies.
     * @param groupRepository repository for kindergarten groups
     * @param childRepository repository for child records
     */
    public KindergartenGroupService(KindergartenGroupRepository groupRepository, ChildRepository childRepository) {
        this.groupRepository = groupRepository;
        this.childRepository = childRepository;
    }

    /**
     * Returns all groups ordered by name.
     * @return list of matching kindergarten group entries
     */
    public List<KindergartenGroup> findAll() {
        return groupRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
    }

    /**
     * Returns one group or raises a domain-specific not-found error.
     * @param id identifier of the kindergarten group
     * @return matching kindergarten group
     */
    public KindergartenGroup findById(long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Группа не найдена"));
    }

    /**
     * Creates a group after checking case-insensitive name uniqueness.
     * @param request validated values submitted for the operation
     * @return created kindergarten group returned by the service
     */
    @Transactional
    public KindergartenGroup create(KindergartenGroupRequest request) {
        String name = request.name().trim();
        if (groupRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Группа с таким названием уже существует");
        }
        return groupRepository.save(new KindergartenGroup(
                name, request.minimumAge(), request.maximumAge(), request.capacity()));
    }

    /**
     * Updates a group while preserving uniqueness of its name.
     * @param id identifier of the kindergarten group
     * @param request validated values submitted for the operation
     * @return updated kindergarten group returned by the service
     */
    @Transactional
    public KindergartenGroup update(long id, KindergartenGroupRequest request) {
        KindergartenGroup group = findById(id);
        String name = request.name().trim();
        if (groupRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("Группа с таким названием уже существует");
        }
        group.update(name, request.minimumAge(), request.maximumAge(), request.capacity());
        return group;
    }

    /**
     * Deletes an empty group and protects groups that still contain children.
     * @param id identifier of the kindergarten group
     */
    @Transactional
    public void delete(long id) {
        KindergartenGroup group = findById(id);
        if (childRepository.countByGroupId(id) > 0) {
            throw new ConflictException("Нельзя удалить группу, пока в ней числятся дети");
        }
        groupRepository.delete(group);
    }
}
