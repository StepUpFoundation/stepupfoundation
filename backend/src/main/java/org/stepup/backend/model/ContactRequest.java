package org.stepup.backend.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContactRequest(
    @NotBlank(message = "Name is required")
    @Size(max = 80, message = "Name must be under 80 characters")
    String name,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 120, message = "Email must be under 120 characters")
    String email,

    @Pattern(
        regexp = "^$|^(?=(?:\\D*\\d){7,15}\\D*$)[0-9+()\\-\\s]{7,20}$",
        message = "Phone must include 7 to 15 digits and can contain + - ( ) and spaces"
    )
    String phone,

    @NotBlank(message = "Message is required")
    @Size(max = 1200, message = "Message must be under 1200 characters")
    String message
) {
}
