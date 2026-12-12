package ru.fa.kindergarten.web;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.fa.kindergarten.group.KindergartenGroup;
import ru.fa.kindergarten.group.KindergartenGroupRequest;

/** Mutable Thymeleaf form for a kindergarten group. */
public class GroupForm {
    @NotBlank @Size(max = 80)
    private String name;
    @Min(1) @Max(7)
    private int minimumAge = 3;
    @Min(1) @Max(8)
    private int maximumAge = 4;
    @Min(1) @Max(50)
    private int capacity = 25;

    /** Creates a form with safe initial values. */
    public GroupForm() {}

    /**
     * Creates a prefilled form.
     * @param group kindergarten group assigned to the child
     * @return form populated from the supplied data
     */
    public static GroupForm from(KindergartenGroup group) {
        GroupForm form = new GroupForm();
        form.name = group.getName();
        form.minimumAge = group.getMinimumAge();
        form.maximumAge = group.getMaximumAge();
        form.capacity = group.getCapacity();
        return form;
    }

    /**
     * Verifies the relationship between the two age fields.
     * @return true if the maximum age is at least the minimum age
     */
    @AssertTrue(message = "Максимальный возраст не может быть меньше минимального")
    public boolean isAgeRangeValid() { return minimumAge <= maximumAge; }

    /**
     * Converts validated form data to a service request.
     * @return request populated from the bound form fields
     */
    public KindergartenGroupRequest toRequest() {
        return new KindergartenGroupRequest(name, minimumAge, maximumAge, capacity);
    }

    /** {@return display name of the group} */
    public String getName() { return name; }
    /**
     * Sets the display name of the group in the form.
     * @param name display name of the group
     */
    public void setName(String name) { this.name = name; }
    /** {@return lower age limit in years} */
    public int getMinimumAge() { return minimumAge; }
    /**
     * Sets the lower age limit in years in the form.
     * @param minimumAge lower age limit in years
     */
    public void setMinimumAge(int minimumAge) { this.minimumAge = minimumAge; }
    /** {@return upper age limit in years} */
    public int getMaximumAge() { return maximumAge; }
    /**
     * Sets the upper age limit in years in the form.
     * @param maximumAge upper age limit in years
     */
    public void setMaximumAge(int maximumAge) { this.maximumAge = maximumAge; }
    /** {@return maximum group size} */
    public int getCapacity() { return capacity; }
    /**
     * Sets the maximum group size in the form.
     * @param capacity maximum group size
     */
    public void setCapacity(int capacity) { this.capacity = capacity; }
}
