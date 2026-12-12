package ru.fa.kindergarten.group;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A kindergarten group with an age range and enrollment capacity. */
@Entity
@Table(name = "kindergarten_groups")
public class KindergartenGroup {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 80)
    private String name;
    @Column(nullable = false)
    private int minimumAge;
    @Column(nullable = false)
    private int maximumAge;
    @Column(nullable = false)
    private int capacity;

    /** Creates an empty instance for JPA. */
    protected KindergartenGroup() {}

    /**
     * Creates a group with an age range and a capacity.
     * @param name display name of the group
     * @param minimumAge lower age limit in years
     * @param maximumAge upper age limit in years
     * @param capacity maximum group size
     */
    public KindergartenGroup(String name, int minimumAge, int maximumAge, int capacity) {
        update(name, minimumAge, maximumAge, capacity);
    }

    /**
     * Updates editable group properties.
     * @param name display name of the group
     * @param minimumAge lower age limit in years
     * @param maximumAge upper age limit in years
     * @param capacity maximum group size
     */
    public void update(String name, int minimumAge, int maximumAge, int capacity) {
        this.name = name;
        this.minimumAge = minimumAge;
        this.maximumAge = maximumAge;
        this.capacity = capacity;
    }

    /** {@return identifier of the kindergarten group} */
    public Long getId() { return id; }
    /** {@return display name of the group} */
    public String getName() { return name; }
    /** {@return lower age limit in years} */
    public int getMinimumAge() { return minimumAge; }
    /** {@return upper age limit in years} */
    public int getMaximumAge() { return maximumAge; }
    /** {@return maximum group size} */
    public int getCapacity() { return capacity; }
}

