package com.arpan.smartevent.service;

import com.arpan.smartevent.entity.Event;
import com.arpan.smartevent.entity.EventStatus;
import com.arpan.smartevent.entity.PriceHistory;
import com.arpan.smartevent.repository.EventRepository;
import com.arpan.smartevent.repository.PriceHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PricingService {

    private final EventRepository eventRepository;
    private final PriceHistoryRepository priceHistoryRepository;

    private static final BigDecimal MAX_SURGE_MULTIPLIER = BigDecimal.valueOf(1.5);

    @Scheduled(fixedRate = 300000) // Runs every 5 minutes
    @Transactional
    public void recalculateAllEventPrices() {
        List<Event> activeEvents = eventRepository.findByStatus(EventStatus.UPCOMING);

        for (Event event : activeEvents) {
            recalculatePrice(event);
        }
    }

    public void recalculatePrice(Event event) {

        BigDecimal oldPrice = event.getCurrentPrice();

        // 1. Booking demand ratio (0.0 to 1.0)
        int totalBooked = event.getTotalCapacity() - event.getAvailableSeats();
        double bookingRatio = event.getTotalCapacity() == 0
                ? 0
                : (double) totalBooked / event.getTotalCapacity();

        // 2. View score (0.0 to 1.0)
        double viewScore = Math.min(event.getViewCount() / 100.0, 1.0);

        // 3. Urgency score (increases as event gets closer)
        long hoursRemaining = Duration.between(LocalDateTime.now(), event.getEventDateTime()).toHours();
        double urgencyScore = hoursRemaining <= 0
                ? 1.0
                : Math.min(1.0 / (hoursRemaining / 24.0 + 1), 1.0);

        // 4. Combined demand score (booking gets 50% weight)
        double demandScore = (bookingRatio * 0.5) + (viewScore * 0.3) + (urgencyScore * 0.2);

        // 5. Calculate surge multiplier (max +50%)
        BigDecimal surgeMultiplier = BigDecimal.ONE.add(
                BigDecimal.valueOf(demandScore).multiply(BigDecimal.valueOf(0.5))
        );

        if (surgeMultiplier.compareTo(MAX_SURGE_MULTIPLIER) > 0) {
            surgeMultiplier = MAX_SURGE_MULTIPLIER;
        }

        BigDecimal newPrice = event.getBasePrice()
                .multiply(surgeMultiplier)
                .setScale(2, RoundingMode.HALF_UP);

        // Save price history if changed
        if (newPrice.compareTo(oldPrice) != 0) {
            event.setCurrentPrice(newPrice);
            eventRepository.save(event);

            PriceHistory history = new PriceHistory();
            history.setEvent(event);
            history.setOldPrice(oldPrice);
            history.setNewPrice(newPrice);
            history.setReason(String.format(
                    "bookingRatio=%.2f, viewScore=%.2f, urgencyScore=%.2f, demandScore=%.2f",
                    bookingRatio, viewScore, urgencyScore, demandScore
            ));
            history.setChangedAt(LocalDateTime.now());
            priceHistoryRepository.save(history);
        }
    }
}