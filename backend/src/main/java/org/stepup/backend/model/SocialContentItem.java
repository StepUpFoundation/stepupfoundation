package org.stepup.backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SocialContentItem(
    @NotBlank @Pattern(regexp = "^[A-Za-z0-9_-]+$") @Size(max = 120) String id,
    @NotBlank @Pattern(regexp = "facebook|instagram") String platform,
    @NotBlank @Pattern(regexp = "text|image|video") String contentType,
    @NotBlank @Size(max = 200) String title,
    @NotBlank @Size(max = 3000) String text,
    @NotBlank @Size(max = 1000) String postUrl,
    @Size(max = 1000) String embedUrl,
    @Size(max = 1000) String mediaUrl,
    @NotBlank @Size(max = 100) String publishedAt
) {
}
