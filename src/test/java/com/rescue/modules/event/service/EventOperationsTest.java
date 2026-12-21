package com.rescue.modules.event.service;

import com.rescue.modules.communication.facade.CommunicationFacade;
import com.rescue.modules.communication.MemoryMessageRepository;
import com.rescue.modules.event.model.EventRegistration;
import com.rescue.modules.event.model.RescueEvent;
import com.rescue.modules.event.repository.EventRegistrationRepository;
import com.rescue.modules.event.repository.RescueEventRepository;
import com.rescue.modules.shared.Contact;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.volunteer.repository.VolunteerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class EventOperationsTest {
    private RescueEventRepository events;
    private EventRegistrationRepository registrations;
    private VolunteerRepository volunteers;
    private MemoryMessageRepository messages;
    private CommunicationFacade communication;
    private EventOperations operations;

    @BeforeEach
    void setUp() {
        events = new RescueEventRepository();
        registrations = new EventRegistrationRepository();
        volunteers = new VolunteerRepository();
        messages = new MemoryMessageRepository();
        communication = new CommunicationFacade(messages, "Rescue", new Contact("Coordinator", null, "010"));
        operations = new EventOperations(events, registrations, volunteers, communication);
    }

    @Test
    void attendanceMarksRegistrationCompletedAndCreditsEventHours() {
        Volunteer volunteer = volunteer(0, "Nour");
        volunteers.save(volunteer);
        RescueEvent event = event(0, "Clinic", 3.5);
        events.save(event);
        EventRegistration registration = new EventRegistration(0, event.getId(),
                volunteer.getId(), "Confirmed", LocalDateTime.now());
        registrations.save(registration);
        operations.recordAttendance(registration.getId());
        assertEquals("Completed", registrations.findById(registration.getId()).orElseThrow().getStatus());
        assertEquals(3.5, operations.completedHoursForVolunteer(volunteer.getId()));
    }

    @Test
    void cancelledRegistrationCannotBeCompleted() {
        Volunteer volunteer = volunteer(0, "Nour");
        volunteers.save(volunteer);
        RescueEvent event = event(0, "Clinic", 2);
        events.save(event);
        EventRegistration registration = new EventRegistration(0, event.getId(),
                volunteer.getId(), "Cancelled", LocalDateTime.now());
        registrations.save(registration);
        assertThrows(IllegalStateException.class, () -> operations.recordAttendance(registration.getId()));
    }

    @Test
    void reminderTargetsOnlyRegisteredAndConfirmedParticipants() {
        Volunteer registered = volunteer(0, "Registered");
        Volunteer confirmed = volunteer(0, "Confirmed");
        Volunteer completed = volunteer(0, "Completed");
        volunteers.save(registered); volunteers.save(confirmed); volunteers.save(completed);
        RescueEvent event = event(0, "Adoption Day", 2);
        events.save(event);
        registrations.save(new EventRegistration(0,event.getId(),registered.getId(),"Registered",LocalDateTime.now()));
        registrations.save(new EventRegistration(0,event.getId(),confirmed.getId(),"Confirmed",LocalDateTime.now()));
        registrations.save(new EventRegistration(0,event.getId(),completed.getId(),"Completed",LocalDateTime.now()));
        assertEquals(2, operations.sendEventReminder(event.getId()));
        assertEquals(1, communication.getFeed().getEntries().size());
        assertEquals(2, messages.findAll().size());
        assertTrue(messages.findAll().stream().allMatch(message ->
                message.getText().contains("Reminder: Adoption Day")));
    }

    private Volunteer volunteer(int id, String name) {
        return new Volunteer(id, name, name.toLowerCase()+"@example.com", "010",
                List.of("Care"), List.of("Morning"), List.of());
    }
    private RescueEvent event(int id, String name, double hours) {
        return new RescueEvent(id,name,"Clinic",LocalDate.now().plusDays(1),"Shelter",
                List.of("Care"),"Community rescue event",hours);
    }
}
