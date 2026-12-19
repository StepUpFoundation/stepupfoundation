package org.stepup.backend.model;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NgoProfile(
    @NotBlank @Size(max = 120) String name,
    @NotBlank @Size(max = 200) String tagline,
    @NotBlank @Size(max = 2000) String mission,
    @NotBlank @Size(max = 200) String location,
    @NotBlank @Size(max = 40) String phone,
    @NotBlank @Email @Size(max = 200) String email,
    @NotBlank @Size(max = 500) String website,
    @NotNull @Valid SocialLinks socialLinks,
    @NotNull @Valid ImpactStats stats,
    @NotNull @Size(max = 30) List<@NotBlank @Size(max = 300) String> focusAreas
) {
}
