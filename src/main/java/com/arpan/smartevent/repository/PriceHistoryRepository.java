package com.arpan.smartevent.repository;

import com.arpan.smartevent.entity.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {
    List<PriceHistory> findByEventIdOrderByChangedAtDesc(Long eventId);
}