package ru.fa.kindergarten.child;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

/** Persistence operations and search for children. */
public interface ChildRepository extends JpaRepository<Child, Long> {
    @Override
    @EntityGraph(attributePaths = "group")
    Page<Child> findAll(Pageable pageable);

    /**
     * Finds children by either part of the name, ignoring case.
     * @param firstName substring to match against the given name
     * @param lastName substring to match against the family name
     * @param pageable pagination and sorting options
     * @return page of children matching the search and sorting criteria
     */
    @EntityGraph(attributePaths = "group")
    Page<Child> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName, Pageable pageable);

    /**
     * Counts children assigned to the selected group.
     * @param groupId identifier of the kindergarten group
     * @return number of children assigned to the group
     */
    long countByGroupId(long groupId);
}

