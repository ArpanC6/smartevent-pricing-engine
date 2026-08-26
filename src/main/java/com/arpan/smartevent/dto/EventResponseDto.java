package com.arpan.smartevent.dto;

import com.arpan.smartevent.entity.EventStatus;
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
public class EventResponseDto {
    private Long id;
    private String title;
    private String venue;
    private LocalDateTime eventDateTime;
    private Integer totalCapacity;
    private Integer availableSeats;
    private BigDecimal basePrice;
    private BigDecimal currentPrice;
    private Integer viewCount;
    private EventStatus status;
    private String organizerName;
}