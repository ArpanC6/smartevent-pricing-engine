package com.arpan.smartevent.repository;

import com.arpan.smartevent.entity.Event;
import com.arpan.smartevent.entity.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByStatus(EventStatus status);

    @Query("SELECT e FROM Event e WHERE e.status = 'UPCOMING' AND e.eventDateTime > :now")
    List<Event> findUpcomingEvents(LocalDateTime now);

    @Modifying
    @Transactional
    @Query("UPDATE Event e SET e.viewCount = e.viewCount + 1 WHERE e.id = :eventId")
    void incrementViewCount(@Param("eventId") Long eventId);
}