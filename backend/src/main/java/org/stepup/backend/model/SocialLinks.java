package org.stepup.backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SocialLinks(
    @NotBlank @Size(max = 500) String facebook,
    @NotBlank @Size(max = 500) String instagram
) {
}
