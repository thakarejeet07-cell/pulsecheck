package com.pulsecheck.service;

import com.pulsecheck.dto.AddWebsiteRequest;
import com.pulsecheck.dto.WebsiteResponse;
import com.pulsecheck.entity.User;
import com.pulsecheck.entity.Website;
import com.pulsecheck.exception.ResourceNotFoundException;
import com.pulsecheck.repository.UserRepository;
import com.pulsecheck.repository.WebsiteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WebsiteService {

    private final WebsiteRepository websiteRepository;
    private final UserRepository userRepository;

    public WebsiteService(WebsiteRepository websiteRepository,
                          UserRepository userRepository) {
        this.websiteRepository = websiteRepository;
        this.userRepository = userRepository;
    }

    public WebsiteResponse addWebsite(Long userId, AddWebsiteRequest request) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));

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

    public WebsiteResponse getWebsiteById(Long id, Long userId) {
        Website website = websiteRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Website not found with id " + id));

        return WebsiteResponse.from(website);
    }

    public void deleteWebsite(Long id, Long userId) {
        Website website = websiteRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Website not found with id " + id));

        websiteRepository.delete(website);
    }
}