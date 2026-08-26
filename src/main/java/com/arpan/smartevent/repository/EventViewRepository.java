package com.arpan.smartevent.repository;

import com.arpan.smartevent.entity.EventView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EventViewRepository extends JpaRepository<EventView, Long> {

    Optional<EventView> findByEventId(Long eventId);

    @Modifying
    @Query("UPDATE EventView ev SET ev.viewCount = ev.viewCount + 1 WHERE ev.event.id = :eventId")
    void incrementViewCount(Long eventId);
}