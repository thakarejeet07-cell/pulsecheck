package com.pulsecheck.controller;

import com.pulsecheck.dto.AddWebsiteRequest;
import com.pulsecheck.dto.WebsiteResponse;
import com.pulsecheck.security.AuthenticatedUser;
import com.pulsecheck.service.WebsiteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.pulsecheck.dto.CheckResultResponse;
import com.pulsecheck.service.WebsiteMonitor;

import java.util.List;

@RestController
@RequestMapping("/api/websites")
public class WebsiteController {

    private final WebsiteService websiteService;
    private final WebsiteMonitor websiteMonitor;

    public WebsiteController(WebsiteService websiteService, WebsiteMonitor websiteMonitor) {
        this.websiteService = websiteService;
        this.websiteMonitor = websiteMonitor;
    }

    @PostMapping
    public ResponseEntity<WebsiteResponse> addWebsite(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody AddWebsiteRequest request) {
        WebsiteResponse response = websiteService.addWebsite(user.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<WebsiteResponse> getAllWebsites(@AuthenticationPrincipal AuthenticatedUser user) {
        return websiteService.getAllWebsites(user.id());
    }

    @GetMapping("/{id}")
    public ResponseEntity<WebsiteResponse> getWebsiteById(@PathVariable Long id,
                                                          @AuthenticationPrincipal AuthenticatedUser user) {
        WebsiteResponse response = websiteService.getWebsiteById(id,user.id());
        return ResponseEntity.ok(response);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWebsite(@PathVariable Long id,
                                              @AuthenticationPrincipal AuthenticatedUser user) {
        websiteService.deleteWebsite(id, user.id());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/check")
    public CheckResultResponse checkNow(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {

        return websiteMonitor.checkNow(id, user.id());
    }
}