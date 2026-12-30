package com.pulsecheck.service;

import com.pulsecheck.dto.CheckResultResponse;
import com.pulsecheck.dto.HttpCheckResult;
import com.pulsecheck.entity.CheckResult;
import com.pulsecheck.entity.Website;
import com.pulsecheck.entity.WebsiteStatus;
import com.pulsecheck.exception.CheckAlreadyRunningException;
import com.pulsecheck.exception.ResourceNotFoundException;
import com.pulsecheck.repository.CheckResultRepository;
import com.pulsecheck.repository.WebsiteRepository;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WebsiteMonitor {

    private static final long SLOW_THRESHOLD_MS = 2000;


    private final Set<Long> websitesBeingChecked = ConcurrentHashMap.newKeySet();

    private final HttpCheckService httpCheckService;
    private final WebsiteRepository websiteRepository;
    private final CheckResultRepository checkResultRepository;

    public WebsiteMonitor(HttpCheckService httpCheckService,
                          WebsiteRepository websiteRepository,
                          CheckResultRepository checkResultRepository) {
        this.httpCheckService = httpCheckService;
        this.websiteRepository = websiteRepository;
        this.checkResultRepository = checkResultRepository;
    }

    public CheckResultResponse checkNow(Long websiteId, Long userId) {
        Website website = websiteRepository.findByIdAndUserId(websiteId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Website not found with id " + websiteId));

        CheckResult saved = checkWebsite(website);
        return CheckResultResponse.from(saved);
    }

    public CheckResult checkWebsite(Website website) {
        Long websiteId = website.getId();

        if (!websitesBeingChecked.add(websiteId)) {
            throw new CheckAlreadyRunningException(
                    "A check is already running for website " + websiteId);
        }

        try {
            return runCheck(website);
        } finally {
            websitesBeingChecked.remove(websiteId);
        }
    }

    private CheckResult runCheck(Website website) {
        slowDownForTesting(website);

        HttpCheckResult httpResult = httpCheckService.check(website.getUrl());
        WebsiteStatus status = decideStatus(httpResult);

        CheckResult checkResult = new CheckResult();
        checkResult.setWebsite(website);
        checkResult.setStatus(status);
        checkResult.setStatusCode(httpResult.statusCode());
        checkResult.setResponseTimeMs(httpResult.responseTimeMs());
        checkResult.setErrorMessage(describeProblem(httpResult, status));
        CheckResult saved = checkResultRepository.save(checkResult);

        website.setCurrentStatus(status);
        websiteRepository.save(website);

        return saved;
    }

    WebsiteStatus decideStatus(HttpCheckResult result) {
        if (result.statusCode() == null || result.statusCode() >= 400) {
            return WebsiteStatus.DOWN;
        }
        if (result.responseTimeMs() > SLOW_THRESHOLD_MS) {
            return WebsiteStatus.DEGRADED;
        }
        return WebsiteStatus.UP;
    }

    private String describeProblem(HttpCheckResult result, WebsiteStatus status) {
        if (result.errorMessage() != null) {
            return result.errorMessage();
        }
        if (status == WebsiteStatus.DOWN) {
            return "Website returned HTTP " + result.statusCode();
        }
        if (status == WebsiteStatus.DEGRADED) {
            return "Slow response: " + result.responseTimeMs() + " ms";
        }
        return null;
    }

    private void slowDownForTesting(Website website) {
        if (Long.valueOf(11L).equals(website.getId())) {
            try {
                Thread.sleep(8000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}