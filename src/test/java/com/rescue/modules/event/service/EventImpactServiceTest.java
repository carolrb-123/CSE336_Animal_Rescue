package com.rescue.modules.event.service;

import com.rescue.modules.event.model.EventRegistration;
import com.rescue.modules.event.model.RescueEvent;
import com.rescue.modules.event.repository.EventRegistrationRepository;
import com.rescue.modules.event.repository.RescueEventRepository;
import com.rescue.core.singleton.DataStore;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.volunteer.repository.VolunteerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class EventImpactServiceTest {
    private RescueEventRepository events;
    private EventRegistrationRepository registrations;
    private Volunteer volunteer;

    @BeforeEach
    void setUp() {
        // Repositories share the application's singleton in-memory store.
        // Clear these test-owned collections to prevent order-dependent results.
        DataStore.getInstance().getEvents().clear();
        DataStore.getInstance().getEventRegistrations().clear();
        DataStore.getInstance().getVolunteers().clear();

        events = new RescueEventRepository();
        registrations = new EventRegistrationRepository();
        VolunteerRepository volunteers = new VolunteerRepository();
        volunteer = new Volunteer(0, "Nour", "nour@example.com", "010",
                List.of("Care"), List.of("Morning"), List.of());
        volunteers.save(volunteer);
    }

    @Test
    void countsOnlyCompletedAttendanceInEventMonth() {
        RescueEvent event = new RescueEvent(0, "Clinic", "Vaccine", LocalDate.of(2026, 12, 10),
                "Shelter", List.of("Care"), "Clinic", 2.5);
        events.save(event);
        registrations.save(registration(event, "Completed"));
        registrations.save(registration(event, "Registered"));

        EventImpactService impact = new EventImpactService(events, registrations);
        assertEquals(2.5, impact.completedVolunteerHoursByEventMonth().get(YearMonth.of(2026, 12)));
        assertEquals(1, impact.completedRegistrationsForEvent(event.getId()));
    }

    private EventRegistration registration(RescueEvent event, String status) {
        return new EventRegistration(0, event.getId(), volunteer.getId(), status, LocalDateTime.now());
    }
}
