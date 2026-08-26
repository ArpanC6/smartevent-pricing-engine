package com.arpan.smartevent.dto;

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
public class PriceHistoryResponseDto {
    private BigDecimal oldPrice;
    private BigDecimal newPrice;
    private String reason;
    private LocalDateTime changedAt;
}