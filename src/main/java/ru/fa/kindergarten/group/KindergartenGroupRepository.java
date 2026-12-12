package ru.fa.kindergarten.group;

import org.springframework.data.jpa.repository.JpaRepository;

/** Persistence operations for kindergarten groups. */
public interface KindergartenGroupRepository extends JpaRepository<KindergartenGroup, Long> {
    /**
     * Reports whether another group already uses the supplied name.
     * @param name display name of the group
     * @return true if a group with the same name exists
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Reports whether another group excluding the selected identifier uses the supplied name.
     * @param name display name of the group
     * @param id identifier of the kindergarten group
     * @return true if a different group has the same name
     */
    boolean existsByNameIgnoreCaseAndIdNot(String name, long id);
}

