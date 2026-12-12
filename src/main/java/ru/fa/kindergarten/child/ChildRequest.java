package ru.fa.kindergarten.child;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Validated input for creating or updating a child.
 * @param firstName child's given name
 * @param lastName child's family name
 * @param birthDate child's date of birth
 * @param parentFullName name of the child's parent or guardian
 * @param parentPhone contact phone number of the parent or guardian
 * @param groupId identifier of the kindergarten group
 */
public record ChildRequest(
        @NotBlank @Size(max = 80) String firstName,
        @NotBlank @Size(max = 80) String lastName,
        @NotNull @Past LocalDate birthDate,
        @NotBlank @Size(max = 120) String parentFullName,
        @NotBlank @Pattern(regexp = "^\\+?[0-9 ()-]{10,20}$") String parentPhone,
        @NotNull @Positive Long groupId) {}

