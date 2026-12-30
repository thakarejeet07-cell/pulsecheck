package com.pulsecheck.scheduler;


import com.pulsecheck.entity.CheckResult;
import com.pulsecheck.entity.Website;
import com.pulsecheck.repository.WebsiteRepository;
import com.pulsecheck.service.WebsiteMonitor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.pulsecheck.exception.CheckAlreadyRunningException;

import java.util.List;

@Slf4j
@Component
public class MonitoringScheduler {
    private final WebsiteRepository websiteRepository;
    private final WebsiteMonitor websiteMonitor;

    public MonitoringScheduler(WebsiteRepository websiteRepository,
                               WebsiteMonitor websiteMonitor) {
        this.websiteRepository = websiteRepository;
        this.websiteMonitor = websiteMonitor;
    }

    @Scheduled(initialDelay = 15_000, fixedDelayString = "${monitor.interval-ms:60000}")
    public void checkAllWebsites(){
        List<Website> websites = websiteRepository.findAll();
        log.info("Scheduled check started for {} website(s)", websites.size());

        for(Website website : websites){
            try {
                CheckResult result = websiteMonitor.checkWebsite(website);
                log.info("Checked website {}: {} in {} ms",
                        website.getId(), result.getStatus(), result.getResponseTimeMs());
            } catch (CheckAlreadyRunningException e) {
                log.info("Skipped website {}: a check is already running", website.getId());
            } catch (Exception e) {
                log.error("Check failed for website {}", website.getId(), e);
            }
        }
        log.info("Scheduled check finished");
    }
}
