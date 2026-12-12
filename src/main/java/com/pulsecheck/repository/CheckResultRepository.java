package com.pulsecheck.repository;

import com.pulsecheck.entity.CheckResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CheckResultRepository  extends JpaRepository<CheckResult, Long>{
    List<CheckResult> findByWebsiteIdOrderByCheckedAtDesc(Long websiteId);
}
