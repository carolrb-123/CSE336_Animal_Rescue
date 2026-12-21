package com.rescue.modules.volunteer.service;

import com.rescue.modules.event.service.EventOperations;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.volunteer.repository.VolunteerRepository;

import java.util.Objects;

/**
 * Calculates verified hours and exposes certificate-ready eligibility data.
 * Actual rendering is delegated to the document Template Method module.
 */
public final class VolunteerCertificateService {
    private final VolunteerRepository volunteers;
    private final EventOperations eventOperations;

    public VolunteerCertificateService(VolunteerRepository volunteers,
                                       EventOperations eventOperations) {
        this.volunteers = Objects.requireNonNull(volunteers, "volunteers");
        this.eventOperations = Objects.requireNonNull(eventOperations, "eventOperations");
    }

    public CertificateData prepare(int volunteerId) {
        Volunteer volunteer = volunteers.findById(volunteerId)
                .orElseThrow(() -> new IllegalArgumentException("Volunteer not found: " + volunteerId));
        double hours = eventOperations.completedHoursForVolunteer(volunteerId);
        return new CertificateData(volunteer.getId(), volunteer.getName(), hours,
                volunteer.getCertificates());
    }

    public record CertificateData(int volunteerId, String volunteerName,
                                   double completedHours, java.util.List<String> existingCertificates) {}
}
