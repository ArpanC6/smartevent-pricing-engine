package com.arpan.smartevent.controller;

import com.arpan.smartevent.dto.BookingRequestDto;
import com.arpan.smartevent.dto.BookingResponseDto;
import com.arpan.smartevent.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public BookingResponseDto bookTicket(@Valid @RequestBody BookingRequestDto request, Authentication auth) {
        String email = auth.getName();
        return bookingService.createBooking(request, email);
    }

    @GetMapping("/my-bookings")
    public List<BookingResponseDto> getMyBookings(Authentication auth) {
        String email = auth.getName();
        return bookingService.getMyBookings(email);
    }
}