package org.stepup.backend.model;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SiteContent(
    @NotNull @Valid NgoProfile profile,
    @NotNull @Size(max = 50) List<@Valid ProgramItem> programs,
    @NotNull @Size(max = 100) List<@Valid HighlightItem> highlights,
    @NotNull @Size(max = 200) List<@Valid SocialContentItem> socialContent
) {
}
