package ru.fa.kindergarten.child;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import ru.fa.kindergarten.group.KindergartenGroup;

import java.time.LocalDate;

/** A child enrolled in the kindergarten. */
@Entity
@Table(name = "children")
public class Child {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80)
    private String firstName;
    @Column(nullable = false, length = 80)
    private String lastName;
    @Column(nullable = false)
    private LocalDate birthDate;
    @Column(nullable = false, length = 120)
    private String parentFullName;
    @Column(nullable = false, length = 30)
    private String parentPhone;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id")
    private KindergartenGroup group;

    /** Creates an empty instance for JPA. */
    protected Child() {}

    /**
     * Creates a child record.
     * @param firstName child's given name
     * @param lastName child's family name
     * @param birthDate child's date of birth
     * @param parentFullName name of the child's parent or guardian
     * @param parentPhone contact phone number of the parent or guardian
     * @param group kindergarten group assigned to the child
     */
    public Child(String firstName, String lastName, LocalDate birthDate, String parentFullName, String parentPhone, KindergartenGroup group) {
        update(firstName, lastName, birthDate, parentFullName, parentPhone, group);
    }

    /**
     * Updates editable child data.
     * @param firstName child's given name
     * @param lastName child's family name
     * @param birthDate child's date of birth
     * @param parentFullName name of the child's parent or guardian
     * @param parentPhone contact phone number of the parent or guardian
     * @param group kindergarten group assigned to the child
     */
    public void update(String firstName, String lastName, LocalDate birthDate, String parentFullName, String parentPhone, KindergartenGroup group) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.parentFullName = parentFullName;
        this.parentPhone = parentPhone;
        this.group = group;
    }

    /** {@return identifier of the child record} */
    public Long getId() { return id; }
    /** {@return child's given name} */
    public String getFirstName() { return firstName; }
    /** {@return child's family name} */
    public String getLastName() { return lastName; }
    /** {@return child's date of birth} */
    public LocalDate getBirthDate() { return birthDate; }
    /** {@return name of the child's parent or guardian} */
    public String getParentFullName() { return parentFullName; }
    /** {@return contact phone number of the parent or guardian} */
    public String getParentPhone() { return parentPhone; }
    /** {@return kindergarten group assigned to the child} */
    public KindergartenGroup getGroup() { return group; }
}

