package ru.fa.kindergarten.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import ru.fa.kindergarten.child.Child;
import ru.fa.kindergarten.child.ChildRequest;

import java.time.LocalDate;

/** Mutable form model used by Thymeleaf child forms. */
public class ChildForm {
    @NotBlank @Size(max = 80)
    private String firstName;
    @NotBlank @Size(max = 80)
    private String lastName;
    @NotNull @Past @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;
    @NotBlank @Size(max = 120)
    private String parentFullName;
    @NotBlank @Pattern(regexp = "^\\+?[0-9 ()-]{10,20}$", message = "Укажите корректный номер телефона")
    private String parentPhone;
    @NotNull @Positive
    private Long groupId;

    /** Creates an empty form for data binding. */
    public ChildForm() {}

    /**
     * Creates a prefilled form from a child.
     * @param child child associated with the record
     * @return form populated from the supplied data
     */
    public static ChildForm from(Child child) {
        ChildForm form = new ChildForm();
        form.firstName = child.getFirstName();
        form.lastName = child.getLastName();
        form.birthDate = child.getBirthDate();
        form.parentFullName = child.getParentFullName();
        form.parentPhone = child.getParentPhone();
        form.groupId = child.getGroup() == null ? null : child.getGroup().getId();
        return form;
    }

    /**
     * Converts validated form data to the service request.
     * @return request populated from the bound form fields
     */
    public ChildRequest toRequest() {
        return new ChildRequest(firstName, lastName, birthDate, parentFullName, parentPhone, groupId);
    }

    /** {@return child's given name} */
    public String getFirstName() { return firstName; }
    /**
     * Sets the child's given name in the form.
     * @param firstName child's given name
     */
    public void setFirstName(String firstName) { this.firstName = firstName; }
    /** {@return child's family name} */
    public String getLastName() { return lastName; }
    /**
     * Sets the child's family name in the form.
     * @param lastName child's family name
     */
    public void setLastName(String lastName) { this.lastName = lastName; }
    /** {@return child's date of birth} */
    public LocalDate getBirthDate() { return birthDate; }
    /**
     * Sets the child's date of birth in the form.
     * @param birthDate child's date of birth
     */
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    /** {@return name of the child's parent or guardian} */
    public String getParentFullName() { return parentFullName; }
    /**
     * Sets the name of the child's parent or guardian in the form.
     * @param parentFullName name of the child's parent or guardian
     */
    public void setParentFullName(String parentFullName) { this.parentFullName = parentFullName; }
    /** {@return contact phone number of the parent or guardian} */
    public String getParentPhone() { return parentPhone; }
    /**
     * Sets the contact phone number of the parent or guardian in the form.
     * @param parentPhone contact phone number of the parent or guardian
     */
    public void setParentPhone(String parentPhone) { this.parentPhone = parentPhone; }
    /** {@return identifier of the kindergarten group} */
    public Long getGroupId() { return groupId; }
    /**
     * Sets the identifier of the kindergarten group in the form.
     * @param groupId identifier of the kindergarten group
     */
    public void setGroupId(Long groupId) { this.groupId = groupId; }
}
