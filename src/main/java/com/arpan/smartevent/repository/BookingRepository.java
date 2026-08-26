package com.arpan.smartevent.repository;

import com.arpan.smartevent.entity.Booking;
import com.arpan.smartevent.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCustomerId(Long customerId);
    List<Booking> findByCustomerIdAndStatus(Long customerId, BookingStatus status);
    long countByEventIdAndStatus(Long eventId, BookingStatus status);
}