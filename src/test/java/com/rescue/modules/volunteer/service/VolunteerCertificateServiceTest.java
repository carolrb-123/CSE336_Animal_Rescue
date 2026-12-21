package com.rescue.modules.volunteer.service;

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

class VolunteerCertificateServiceTest {
    private VolunteerRepository volunteers;
    private EventRegistrationRepository registrations;
    private RescueEventRepository events;
    private VolunteerCertificateService service;

    @BeforeEach
    void setUp() {
        volunteers = new VolunteerRepository();
        registrations = new EventRegistrationRepository();
        events = new RescueEventRepository();
        service = new VolunteerCertificateService(volunteers, registrations, events);
    }

    @Test
    void certificateIncludesOnlyVerifiedCompletedEventHours() {
        Volunteer volunteer = new Volunteer(0, "Nour", "nour@example.com", "010",
                List.of("Care"), List.of("Morning"), List.of());
        volunteers.save(volunteer);
        RescueEvent clinic = event("Clinic", 2.5);
        RescueEvent fundraiser = event("Fundraiser", 3.0);
        events.save(clinic);
        events.save(fundraiser);
        registrations.save(new EventRegistration(0, clinic.getId(), volunteer.getId(),
                "Completed", LocalDateTime.now()));
        registrations.save(new EventRegistration(0, fundraiser.getId(), volunteer.getId(),
                "Registered", LocalDateTime.now()));

        VolunteerCertificateService.CertificateData certificate = service.prepare(volunteer.getId());

        assertEquals(2.5, certificate.completedHours());
        assertEquals(1, certificate.completedEvents().size());
        assertEquals("Clinic", certificate.completedEvents().get(0).eventName());
    }

    private static RescueEvent event(String name, double hours) {
        return new RescueEvent(0, name, "Clinic", LocalDate.now(), "Shelter",
                List.of("Care"), "Test event", hours);
    }
}
