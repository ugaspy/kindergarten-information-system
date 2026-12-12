package ru.fa.kindergarten.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ru.fa.kindergarten.account.RegistrationRequest;

/** Mutable model for the public parent registration form. */
public class RegistrationForm {

    /** Creates an empty registration form for MVC binding. */
    public RegistrationForm() {}
    @NotBlank @Size(min = 3, max = 60)
    @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "Допустимы латинские буквы, цифры, точка, дефис и подчеркивание")
    private String username;
    @NotBlank @Email @Size(max = 160)
    private String email;
    @NotBlank @Size(min = 10, max = 72)
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
            message = "Нужны строчная и прописная латинские буквы и цифра")
    private String password;
    @NotBlank @Size(max = 160)
    private String fullName;

    /**
     * Converts validated form data to the registration request.
     * @return request populated from the bound form fields
     */
    public RegistrationRequest toRequest() {
        return new RegistrationRequest(username, email, password, fullName);
    }

    /** {@return account login} */
    public String getUsername() { return username; }
    /**
     * Sets the account login in the form.
     * @param username account login
     */
    public void setUsername(String username) { this.username = username; }
    /** {@return account email address} */
    public String getEmail() { return email; }
    /**
     * Sets the account email address in the form.
     * @param email account email address
     */
    public void setEmail(String email) { this.email = email; }
    /** {@return plaintext password supplied for hashing} */
    public String getPassword() { return password; }
    /**
     * Sets the plaintext password supplied for hashing in the form.
     * @param password plaintext password supplied for hashing
     */
    public void setPassword(String password) { this.password = password; }
    /** {@return account holder's display name} */
    public String getFullName() { return fullName; }
    /**
     * Sets the account holder's display name in the form.
     * @param fullName account holder's display name
     */
    public void setFullName(String fullName) { this.fullName = fullName; }
}
