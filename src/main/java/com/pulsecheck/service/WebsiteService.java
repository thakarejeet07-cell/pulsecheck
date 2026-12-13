package com.pulsecheck.service;

import com.pulsecheck.dto.AddWebsiteRequest;
import com.pulsecheck.dto.WebsiteResponse;
import com.pulsecheck.entity.User;
import com.pulsecheck.entity.Website;
import com.pulsecheck.repository.UserRepository;
import com.pulsecheck.repository.WebsiteRepository;
import org.springframework.stereotype.Service;
import com.pulsecheck.exception.ResourceNotFoundException;

import java.util.List;
import java.util.Optional;

@Service
public class WebsiteService {

    private final WebsiteRepository websiteRepository;
    private final UserRepository userRepository;

    public WebsiteService(WebsiteRepository websiteRepository,
                          UserRepository userRepository) {
        this.websiteRepository = websiteRepository;
        this.userRepository = userRepository;
    }

    public WebsiteResponse addWebsite(AddWebsiteRequest request) {
        User owner = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + request.userId()));

        Website website = new Website();
        website.setName(request.name());
        website.setUrl(request.url());
        website.setUser(owner);

        Website savedWebsite = websiteRepository.save(website);
        return WebsiteResponse.from(savedWebsite);
    }

    public List<WebsiteResponse> getAllWebsites(Long userId) {
        return websiteRepository.findByUserId(userId)
                .stream()
                .map(WebsiteResponse::from)
                .toList();
    }

    public Optional<WebsiteResponse> getWebsiteById(Long id, Long userId) {
        return websiteRepository.findByIdAndUserId(id, userId)
                .map(WebsiteResponse::from);
    }

    public boolean deleteWebsite(Long id, Long userId) {
        Optional<Website> website = websiteRepository.findByIdAndUserId(id, userId);

        if (website.isEmpty()) {
            return false;
        }

        websiteRepository.delete(website.get());
        return true;
    }
}