package org.stepup.backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ImpactStats(
    @NotBlank @Size(max = 50) String schoolsReached,
    @NotBlank @Size(max = 50) String adolescentParticipants,
    @NotBlank @Size(max = 50) String communityWorkshops
) {
}
