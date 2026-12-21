package com.rescue.modules.document.template;

import com.rescue.modules.event.model.EventRegistration;
import com.rescue.modules.event.model.RescueEvent;
import com.rescue.modules.event.repository.EventRegistrationRepository;
import com.rescue.modules.event.repository.RescueEventRepository;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.volunteer.repository.VolunteerRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// TEMPLATE METHOD pattern - concrete document 3: a certificate for a volunteer.
// It counts the hours of every event the volunteer COMPLETED (registration status "Completed").
public class VolunteerCertificateGenerator extends DocumentGenerator {

    private final int volunteerId;
    private Volunteer volunteer;
    private final List<RescueEvent> completedEvents = new ArrayList<>();
    private double totalHours;

    public VolunteerCertificateGenerator(int volunteerId) {
        this.volunteerId = volunteerId;
    }

    @Override
    protected void loadData() {
        Optional<Volunteer> found = new VolunteerRepository().findById(volunteerId);
        if (!found.isPresent()) {
            throw new IllegalArgumentException("Volunteer #" + volunteerId + " was not found.");
        }
        volunteer = found.get();

        completedEvents.clear();
        totalHours = 0;
        RescueEventRepository eventRepository = new RescueEventRepository();
        for (EventRegistration registration : new EventRegistrationRepository().findAll()) {
            if (registration.getVolunteerId() == volunteerId && registration.getStatus().equals("Completed")) {
                Optional<RescueEvent> event = eventRepository.findById(registration.getEventId());
                if (event.isPresent()) {
                    completedEvents.add(event.get());
                    totalHours = totalHours + event.get().getHours();
                }
            }
        }

        if (totalHours == 0) {
            throw new IllegalArgumentException(volunteer.getName()
                    + " has no completed volunteer hours yet. Mark a registration as Completed first.");
        }
    }

    @Override
    protected String getTitle() {
        return "VOLUNTEER CERTIFICATE";
    }

    @Override
    protected String buildBody() {
        String body = "This certifies that\n"
                + "\n"
                + "    " + volunteer.getName() + "\n"
                + "\n"
                + "completed " + totalHours + " hours of volunteer work with us.\n"
                + "\n"
                + "Events:\n";
        for (RescueEvent event : completedEvents) {
            body = body + "  - " + event.getName() + " (" + event.getDate() + "): " + event.getHours() + " hours\n";
        }
        return body;
    }

    // Hook: a certificate ends with a thank-you to the volunteer.
    @Override
    protected String buildFooter() {
        return LINE + "\n"
                + "Thank you for your time and care, " + volunteer.getName() + ".\n";
    }

    // Hook (step selection): a certificate is signed by the coordinator, so we turn the signature step on.
    @Override
    protected boolean wantsSignature() {
        return true;
    }
}
