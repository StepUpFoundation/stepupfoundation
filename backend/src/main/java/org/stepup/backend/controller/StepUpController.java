package org.stepup.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.stepup.backend.model.ContactRequest;
import org.stepup.backend.model.ContactResponse;
import org.stepup.backend.model.HighlightItem;
import org.stepup.backend.model.NgoProfile;
import org.stepup.backend.model.ProgramItem;
import org.stepup.backend.model.SiteContent;
import org.stepup.backend.model.SocialContentItem;
import org.stepup.backend.service.StepUpContentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class StepUpController {

    private final StepUpContentService stepUpContentService;

    public StepUpController(StepUpContentService stepUpContentService) {
        this.stepUpContentService = stepUpContentService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
            "status", "ok",
            "service", "StepUp Foundation API"
        );
    }

    @GetMapping("/site-content")
    public SiteContent getSiteContent() {
        return stepUpContentService.getSiteContent();
    }

    @GetMapping("/profile")
    public NgoProfile getProfile() {
        return stepUpContentService.getProfile();
    }

    @GetMapping("/programs")
    public List<ProgramItem> getPrograms() {
        return stepUpContentService.getPrograms();
    }

    @GetMapping("/highlights")
    public List<HighlightItem> getHighlights() {
        return stepUpContentService.getHighlights();
    }

    @GetMapping("/social-content")
    public List<SocialContentItem> getSocialContent() {
        return stepUpContentService.getSocialContent();
    }

    @PostMapping("/contact")
    public ResponseEntity<ContactResponse> submitContact(@Valid @RequestBody ContactRequest request) {
        ContactResponse response = stepUpContentService.submitContact(request);
        return ResponseEntity.ok(response);
    }
}
