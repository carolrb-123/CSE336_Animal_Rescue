package com.rescue.modules.volunteer.service;

import com.rescue.modules.event.iterator.RegistrationCollection;
import com.rescue.modules.event.model.EventRegistration;
import com.rescue.modules.event.model.RescueEvent;
import com.rescue.modules.event.repository.EventRegistrationRepository;
import com.rescue.modules.event.repository.RescueEventRepository;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.volunteer.repository.VolunteerRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Prepares certificate-ready details from completed registrations only.
 * Actual document rendering remains the responsibility of the Template Method
 * document module.
 */
public final class VolunteerCertificateService {
    private final VolunteerRepository volunteers;
    private final EventRegistrationRepository registrations;
    private final RescueEventRepository events;

    public VolunteerCertificateService(VolunteerRepository volunteers,
                                       EventRegistrationRepository registrations,
                                       RescueEventRepository events) {
        this.volunteers = Objects.requireNonNull(volunteers, "volunteers");
        this.registrations = Objects.requireNonNull(registrations, "registrations");
        this.events = Objects.requireNonNull(events, "events");
    }

    public CertificateData prepare(int volunteerId) {
        Volunteer volunteer = volunteers.findById(volunteerId)
                .orElseThrow(() -> new IllegalArgumentException("Volunteer not found: " + volunteerId));

        double totalHours = 0.0;
        List<CompletedEvent> completedEvents = new ArrayList<>();
        var iterator = RegistrationCollection.from(registrations.findAll()).forVolunteer(volunteerId);
        while (iterator.hasNext()) {
            EventRegistration registration = iterator.next();
            if (!"Completed".equalsIgnoreCase(registration.getStatus())) {
                continue;
            }
            RescueEvent event = events.findById(registration.getEventId()).orElse(null);
            if (event == null) {
                continue;
            }
            totalHours += event.getHours();
            completedEvents.add(new CompletedEvent(event.getId(), event.getName(),
                    event.getDate(), event.getHours()));
        }

        return new CertificateData(volunteer.getId(), volunteer.getName(), volunteer.getEmail(),
                totalHours, List.copyOf(completedEvents));
    }

    public record CompletedEvent(int eventId, String eventName, LocalDate eventDate,
                                 double creditedHours) {}

    public record CertificateData(int volunteerId, String volunteerName, String volunteerEmail,
                                  double completedHours, List<CompletedEvent> completedEvents) {}
}
