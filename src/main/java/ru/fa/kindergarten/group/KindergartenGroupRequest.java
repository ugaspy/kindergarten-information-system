package ru.fa.kindergarten.group;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Validated input for creating or updating a kindergarten group.
 * @param name display name of the group
 * @param minimumAge lower age limit in years
 * @param maximumAge upper age limit in years
 * @param capacity maximum group size
 */
public record KindergartenGroupRequest(
        @NotBlank @Size(max = 80) String name,
        @Min(1) @Max(7) int minimumAge,
        @Min(1) @Max(8) int maximumAge,
        @Min(1) @Max(50) int capacity) {

    /**
     * Ensures that the age interval is not inverted.
     * @return true if the maximum age is at least the minimum age
     */
    @AssertTrue(message = "Максимальный возраст не может быть меньше минимального")
    public boolean isAgeRangeValid() {
        return minimumAge <= maximumAge;
    }
}
