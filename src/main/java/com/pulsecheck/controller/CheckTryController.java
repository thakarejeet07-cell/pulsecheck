package com.pulsecheck.controller;

import com.pulsecheck.dto.WebsiteResponse;
import com.pulsecheck.security.AuthenticatedUser;
import com.pulsecheck.service.HttpCheckService;
import com.pulsecheck.service.WebsiteService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;


@RestController
@RequestMapping("/api/websites")
public class CheckTryController {

    private final WebsiteService websiteService;
    private final HttpCheckService httpCheckService;

    public CheckTryController(WebsiteService websiteService,
                              HttpCheckService httpCheckService) {
        this.websiteService = websiteService;
        this.httpCheckService = httpCheckService;
    }

    @GetMapping("/{id}/try-check")
    public Map<String, Object> tryCheck(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) throws IOException, InterruptedException {

        WebsiteResponse website = websiteService.getWebsiteById(id, user.id());
        int statusCode = httpCheckService.fetchStatusCode(website.url());

        return Map.of("url", website.url(), "statusCode", statusCode);
    }
}