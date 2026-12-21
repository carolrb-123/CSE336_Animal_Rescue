package com.rescue.modules.event.service;

import com.rescue.modules.communication.CommunicationModule;
import com.rescue.modules.communication.observer.EventUpdated;
import com.rescue.modules.event.iterator.RegistrationCollection;
import com.rescue.modules.event.model.EventRegistration;
import com.rescue.modules.event.model.RescueEvent;
import com.rescue.modules.event.repository.EventRegistrationRepository;
import com.rescue.modules.event.repository.RescueEventRepository;
import com.rescue.modules.shared.Contact;
import com.rescue.modules.shared.Recipient;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.volunteer.repository.VolunteerRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Event workflow operations: attendance, reminders, certificates-ready hours
 * and basic impact reporting.
 */
public final class EventOperations {
    private final RescueEventRepository events;
    private final EventRegistrationRepository registrations;
    private final VolunteerRepository volunteers;
    private final CommunicationModule communication;

    public EventOperations(RescueEventRepository events,
                           EventRegistrationRepository registrations,
                           VolunteerRepository volunteers) {
        this(events, registrations, volunteers, CommunicationModule.getInstance());
    }

    public EventOperations(RescueEventRepository events,
                           EventRegistrationRepository registrations,
                           VolunteerRepository volunteers,
                           CommunicationModule communication) {
        this.events = Objects.requireNonNull(events, "events");
        this.registrations = Objects.requireNonNull(registrations, "registrations");
        this.volunteers = Objects.requireNonNull(volunteers, "volunteers");
        this.communication = Objects.requireNonNull(communication, "communication");
    }

    /**
     * Marks an event registration as attended/completed. The event's configured
     * duration is the credited volunteer time.
     */
    public void recordAttendance(int registrationId) {
        EventRegistration registration = registrations.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found: " + registrationId));
        if ("Cancelled".equalsIgnoreCase(registration.getStatus())) {
            throw new IllegalStateException("A cancelled registration cannot be marked attended.");
        }
        RescueEvent event = events.findById(registration.getEventId())
                .orElseThrow(() -> new IllegalStateException("The registration's event no longer exists."));
        registrations.save(new EventRegistration(registration.getId(), registration.getEventId(),
                registration.getVolunteerId(), "Completed", registration.getRegisteredAt()));
    }

    /**
     * Credits hours only for completed registrations, matching the existing volunteer screen.
     */
    public double completedHoursForVolunteer(int volunteerId) {
        double total = 0.0;
        var iterator = RegistrationCollection.from(registrations.findAll()).forVolunteer(volunteerId);
        while (iterator.hasNext()) {
            EventRegistration registration = iterator.next();
            if ("Completed".equalsIgnoreCase(registration.getStatus())) {
                total += events.findById(registration.getEventId())
                        .map(RescueEvent::getHours).orElse(0.0);
            }
        }
        return total;
    }

    /**
     * Sends a reminder to registered/confirmed participants for one event.
     * In this project the communication adapters are sandbox strategies, not
     * real external providers.
     */
    public int sendEventReminder(int eventId) {
        RescueEvent event = events.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
        List<Recipient> recipients = recipientsFor(eventId, List.of("Registered", "Confirmed"));
        if (!recipients.isEmpty()) {
            communication.getEventSubject().publish(new EventUpdated(eventId, event.getName(),
                    "Reminder: " + event.getName() + " is scheduled for " + event.getDate()
                            + " at " + event.getLocation(), recipients));
        }
        return recipients.size();
    }

    /**
     * Sends a reminder for each upcoming event, returning the number of
     * recipients addressed (not the number of messages/channels).
     */
    public int sendUpcomingReminders(LocalDate fromInclusive, LocalDate toInclusive) {
        Objects.requireNonNull(fromInclusive, "fromInclusive");
        Objects.requireNonNull(toInclusive, "toInclusive");
        if (toInclusive.isBefore(fromInclusive)) {
            throw new IllegalArgumentException("Reminder end date cannot be before start date.");
        }
        int count = 0;
        for (RescueEvent event : events.findAll()) {
            if (!event.getDate().isBefore(fromInclusive) && !event.getDate().isAfter(toInclusive)) {
                count += sendEventReminder(event.getId());
            }
        }
        return count;
    }

    public List<VolunteerHours> volunteerHoursForEvent(int eventId) {
        events.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
        List<VolunteerHours> result = new ArrayList<>();
        var iterator = RegistrationCollection.from(registrations.findAll()).forEvent(eventId);
        while (iterator.hasNext()) {
            EventRegistration registration = iterator.next();
            if (!"Completed".equalsIgnoreCase(registration.getStatus())) continue;
            events.findById(eventId).ifPresent(event ->
                    volunteers.findById(registration.getVolunteerId()).ifPresent(volunteer ->
                            result.add(new VolunteerHours(volunteer.getId(), volunteer.getName(),
                                    eventId, event.getHours()))));
        }
        return List.copyOf(result);
    }

    public List<Recipient> recipientsFor(int eventId, List<String> includedStatuses) {
        List<Recipient> recipients = new ArrayList<>();
        var iterator = RegistrationCollection.from(registrations.findAll())
                .forEvent(eventId);
        while (iterator.hasNext()) {
            EventRegistration registration = iterator.next();
            boolean included = includedStatuses.stream()
                    .anyMatch(status -> status.equalsIgnoreCase(registration.getStatus()));
            if (!included) continue;
            volunteers.findById(registration.getVolunteerId()).ifPresent(volunteer ->
                    recipients.add(new Contact(volunteer.getName(), volunteer.getEmail(), volunteer.getPhone())));
        }
        return List.copyOf(recipients);
    }

    public record VolunteerHours(int volunteerId, String volunteerName, int eventId, double hours) {}
}
