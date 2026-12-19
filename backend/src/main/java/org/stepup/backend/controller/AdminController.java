package org.stepup.backend.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.stepup.backend.model.SiteContent;
import org.stepup.backend.service.StepUpContentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AdminController {

    private final StepUpContentService stepUpContentService;

    public AdminController(StepUpContentService stepUpContentService) {
        this.stepUpContentService = stepUpContentService;
    }

    @GetMapping("/auth/csrf")
    public Map<String, String> csrf(CsrfToken csrfToken) {
        return Map.of(
            "headerName", csrfToken.getHeaderName(),
            "parameterName", csrfToken.getParameterName(),
            "token", csrfToken.getToken()
        );
    }

    @GetMapping("/admin/session")
    public Map<String, Object> session(Authentication authentication) {
        return Map.of(
            "username", authentication.getName(),
            "authenticated", true
        );
    }

    @PutMapping("/admin/content")
    public ResponseEntity<SiteContent> updateContent(
        @Valid @RequestBody SiteContent content,
        Authentication authentication
    ) {
        return ResponseEntity.ok(stepUpContentService.updateSiteContent(content, authentication.getName()));
    }
}
