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
import com.pulsecheck.dto.HttpCheckResult;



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
    public HttpCheckResult tryCheck(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user){

        WebsiteResponse website = websiteService.getWebsiteById(id, user.id());
        return httpCheckService.check(website.url());
    }
}