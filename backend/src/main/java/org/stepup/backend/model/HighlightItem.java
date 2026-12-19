package org.stepup.backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HighlightItem(
    @NotBlank @Size(max = 100) String date,
    @NotBlank @Size(max = 200) String title,
    @NotBlank @Size(max = 2000) String summary
) {
}
