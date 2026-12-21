package com.rescue.modules.event.service;

import com.rescue.modules.event.model.EventRegistration;
import com.rescue.modules.event.model.RescueEvent;
import com.rescue.modules.event.repository.EventRegistrationRepository;
import com.rescue.modules.event.repository.RescueEventRepository;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.volunteer.repository.VolunteerRepository;

import java.util.Objects;

/**
 * Issues a stable attendee ticket for an existing volunteer registration.
 * The code is deterministic for this in-memory phase and can be printed on a ticket.
 */
public final class EventTicketService {
    private final EventRegistrationRepository registrations;
    private final RescueEventRepository events;
    private final VolunteerRepository volunteers;

    public EventTicketService(EventRegistrationRepository registrations,
                              RescueEventRepository events,
                              VolunteerRepository volunteers) {
        this.registrations = Objects.requireNonNull(registrations, "registrations");
        this.events = Objects.requireNonNull(events, "events");
        this.volunteers = Objects.requireNonNull(volunteers, "volunteers");
    }

    public EventTicket issue(int registrationId) {
        EventRegistration registration = registrations.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found: " + registrationId));
        if ("Cancelled".equalsIgnoreCase(registration.getStatus())) {
            throw new IllegalStateException("A ticket cannot be issued for a cancelled registration.");
        }
        RescueEvent event = events.findById(registration.getEventId())
                .orElseThrow(() -> new IllegalStateException("The registration's event no longer exists."));
        Volunteer volunteer = volunteers.findById(registration.getVolunteerId())
                .orElseThrow(() -> new IllegalStateException("The registration's volunteer no longer exists."));
        String ticketCode = String.format("AR-E%04d-R%06d", event.getId(), registration.getId());
        return new EventTicket(ticketCode, event.getId(), event.getName(), event.getDate(),
                event.getLocation(), volunteer.getId(), volunteer.getName(), registration.getStatus());
    }

    public record EventTicket(String ticketCode, int eventId, String eventName,
                              java.time.LocalDate eventDate, String location,
                              int volunteerId, String volunteerName, String registrationStatus) {}
}
