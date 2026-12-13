package com.pulsecheck.controller;

import com.pulsecheck.dto.AddWebsiteRequest;
import com.pulsecheck.dto.WebsiteResponse;
import com.pulsecheck.entity.User;
import com.pulsecheck.entity.Website;
import com.pulsecheck.repository.UserRepository;
import com.pulsecheck.repository.WebsiteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/websites")
public class WebsiteController {

    private final WebsiteRepository websiteRepository;
    private final UserRepository userRepository;

    public WebsiteController(WebsiteRepository websiteRepository,
                             UserRepository userRepository) {
        this.websiteRepository = websiteRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<WebsiteResponse> addWebsite(@RequestBody AddWebsiteRequest request) {
        User owner = userRepository.findById(request.userId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Website website = new Website();
        website.setName(request.name());
        website.setUrl(request.url());
        website.setUser(owner);

        Website savedWebsite = websiteRepository.save(website);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(WebsiteResponse.from(savedWebsite));
    }
}