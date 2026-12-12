package com.pulsecheck.repository;

import com.pulsecheck.entity.Website;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WebsiteRepository extends JpaRepository<Website,Long> {
    List<Website> findByUserId(Long userId);
    Optional<Website> findByIdAndUserId(Long id, Long userId);
}
