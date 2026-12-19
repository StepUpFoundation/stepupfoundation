package org.stepup.backend.model;

public record ContactResponse(
    String referenceId,
    String message,
    String expectedResponseBy
) {
}
