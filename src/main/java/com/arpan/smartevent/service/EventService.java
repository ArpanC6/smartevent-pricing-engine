package com.arpan.smartevent.service;

import com.arpan.smartevent.dto.EventRequestDto;
import com.arpan.smartevent.dto.EventResponseDto;
import com.arpan.smartevent.entity.Event;
import com.arpan.smartevent.entity.EventStatus;
import com.arpan.smartevent.entity.User;
import com.arpan.smartevent.exception.ResourceNotFoundException;
import com.arpan.smartevent.repository.EventRepository;
import com.arpan.smartevent.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    @Transactional
    public EventResponseDto createEvent(EventRequestDto request, String organizerEmail) {

        User organizer = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found"));

        Event event = new Event();
        event.setTitle(request.getTitle());
        event.setVenue(request.getVenue());
        event.setEventDateTime(request.getEventDateTime());
        event.setTotalCapacity(request.getTotalCapacity());
        event.setAvailableSeats(request.getTotalCapacity());
        event.setBasePrice(request.getBasePrice());
        event.setCurrentPrice(request.getBasePrice());
        event.setViewCount(0);
        event.setStatus(EventStatus.UPCOMING);
        event.setOrganizer(organizer);

        Event savedEvent = eventRepository.save(event);

        return mapToResponseDto(savedEvent);
    }

    public List<EventResponseDto> getAllEvents() {
        return eventRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public EventResponseDto getEventById(Long eventId) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        // Increment view count
        eventRepository.incrementViewCount(eventId);
        event.setViewCount(event.getViewCount() + 1);

        return mapToResponseDto(event);
    }

    @Transactional
    public EventResponseDto updateEvent(Long id, EventRequestDto request) {

        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        event.setTitle(request.getTitle());
        event.setVenue(request.getVenue());
        event.setEventDateTime(request.getEventDateTime());
        event.setTotalCapacity(request.getTotalCapacity());
        event.setBasePrice(request.getBasePrice());

        Event updatedEvent = eventRepository.save(event);

        return mapToResponseDto(updatedEvent);
    }

    @Transactional
    public void deleteEvent(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new ResourceNotFoundException("Event not found with id: " + id);
        }
        eventRepository.deleteById(id);
    }

    private EventResponseDto mapToResponseDto(Event event) {
        return new EventResponseDto(
                event.getId(),
                event.getTitle(),
                event.getVenue(),
                event.getEventDateTime(),
                event.getTotalCapacity(),
                event.getAvailableSeats(),
                event.getBasePrice(),
                event.getCurrentPrice(),
                event.getViewCount(),
                event.getStatus(),
                event.getOrganizer() != null ? event.getOrganizer().getName() : null
        );
    }
}