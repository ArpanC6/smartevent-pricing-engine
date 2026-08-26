package com.arpan.smartevent.service;

import com.arpan.smartevent.dto.BookingRequestDto;
import com.arpan.smartevent.dto.BookingResponseDto;
import com.arpan.smartevent.entity.Booking;
import com.arpan.smartevent.entity.BookingStatus;
import com.arpan.smartevent.entity.Event;
import com.arpan.smartevent.entity.User;
import com.arpan.smartevent.exception.ResourceNotFoundException;
import com.arpan.smartevent.repository.BookingRepository;
import com.arpan.smartevent.repository.EventRepository;
import com.arpan.smartevent.repository.UserRepository;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    private static final int MAX_RETRY = 3;

    @Transactional
    public BookingResponseDto createBooking(BookingRequestDto request, String customerEmail) {

        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        // Retry logic for Optimistic Locking conflicts
        int attempts = 0;
        while (true) {
            try {
                return attemptBooking(request, customer);
            } catch (OptimisticLockException ex) {
                attempts++;
                if (attempts >= MAX_RETRY) {
                    throw new IllegalStateException("System is busy. Please try booking again.");
                }
                try {
                    Thread.sleep(100L * attempts);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private BookingResponseDto attemptBooking(BookingRequestDto request, User customer) {

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        int requestedTickets = request.getNumberOfTickets();

        if (event.getAvailableSeats() < requestedTickets) {
            throw new IllegalArgumentException("Not enough seats available. Remaining: " + event.getAvailableSeats());
        }

        // Version check happens here via @Version
        event.setAvailableSeats(event.getAvailableSeats() - requestedTickets);
        eventRepository.save(event);

        BigDecimal totalAmount = event.getCurrentPrice().multiply(BigDecimal.valueOf(requestedTickets));

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setEvent(event);
        booking.setNumberOfTickets(requestedTickets);
        booking.setPricePerTicketAtBooking(event.getCurrentPrice());
        booking.setTotalAmount(totalAmount);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setBookedAt(LocalDateTime.now());

        Booking savedBooking = bookingRepository.save(booking);

        return mapToResponseDto(savedBooking);
    }

    public List<BookingResponseDto> getMyBookings(String customerEmail) {

        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        return bookingRepository.findByCustomerId(customer.getId())
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    private BookingResponseDto mapToResponseDto(Booking booking) {
        return new BookingResponseDto(
                booking.getId(),
                booking.getEvent().getTitle(),
                booking.getNumberOfTickets(),
                booking.getPricePerTicketAtBooking(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getBookedAt()
        );
    }
}