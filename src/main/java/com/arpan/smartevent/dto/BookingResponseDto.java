package com.arpan.smartevent.dto;

import com.arpan.smartevent.entity.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponseDto {
    private Long id;
    private String eventTitle;
    private Integer numberOfTickets;
    private BigDecimal pricePerTicketAtBooking;
    private BigDecimal totalAmount;
    private BookingStatus status;
    private LocalDateTime bookedAt;
}