package com.rescue.modules.event.service;

import com.rescue.modules.event.model.EventRegistration;
import com.rescue.modules.event.model.RescueEvent;
import com.rescue.modules.event.repository.EventRegistrationRepository;
import com.rescue.modules.event.repository.RescueEventRepository;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.volunteer.repository.VolunteerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventTicketServiceTest {
    private EventRegistrationRepository registrations;
    private RescueEventRepository events;
    private VolunteerRepository volunteers;
    private EventTicketService ticketService;
    private EventRegistration registration;

    @BeforeEach
    void setUp() {
        registrations = new EventRegistrationRepository();
        events = new RescueEventRepository();
        volunteers = new VolunteerRepository();
        ticketService = new EventTicketService(registrations, events, volunteers);

        Volunteer volunteer = new Volunteer(0, "Nour", "nour@example.com", "010",
                List.of("Care"), List.of("Morning"), List.of());
        volunteers.save(volunteer);
        RescueEvent event = new RescueEvent(0, "Adoption Day", "Adoption",
                LocalDate.of(2027, 1, 10), "Shelter", List.of("Care"),
                "Community adoption day", 4.0);
        events.save(event);
        registration = new EventRegistration(0, event.getId(), volunteer.getId(),
                "Confirmed", LocalDateTime.now());
        registrations.save(registration);
    }

    @Test
    void issuesStableTicketForConfirmedRegistration() {
        EventTicketService.EventTicket first = ticketService.issue(registration.getId());
        EventTicketService.EventTicket second = ticketService.issue(registration.getId());

        assertEquals(first.ticketCode(), second.ticketCode());
        assertTrue(first.ticketCode().startsWith("AR-E"));
        assertEquals("Adoption Day", first.eventName());
        assertEquals("Nour", first.volunteerName());
    }

    @Test
    void refusesTicketsForCancelledRegistration() {
        registrations.save(new EventRegistration(registration.getId(), registration.getEventId(),
                registration.getVolunteerId(), "Cancelled", registration.getRegisteredAt()));
        assertThrows(IllegalStateException.class, () -> ticketService.issue(registration.getId()));
    }
}
