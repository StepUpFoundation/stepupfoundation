package org.stepup.backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProgramItem(
    @NotBlank @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$") @Size(max = 100) String id,
    @NotBlank @Size(max = 200) String title,
    @NotBlank @Size(max = 300) String audience,
    @NotBlank @Size(max = 2000) String summary,
    @NotBlank @Size(max = 2000) String outcome
) {
}
