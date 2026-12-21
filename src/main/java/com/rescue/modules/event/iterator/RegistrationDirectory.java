package com.rescue.modules.event.iterator;

import com.rescue.core.iterator.RescueIterator;
import com.rescue.modules.event.model.EventRegistration;
import com.rescue.modules.event.repository.EventRegistrationRepository;

import java.util.Objects;

/**
 * Repository-backed queries for event registration lists.
 */
public final class RegistrationDirectory {
    private final EventRegistrationRepository repository;

    public RegistrationDirectory(EventRegistrationRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository");
    }

    public RescueIterator<EventRegistration> forEvent(int eventId) {
        return RegistrationCollection.from(repository.findAll()).forEvent(eventId);
    }

    public RescueIterator<EventRegistration> forVolunteer(int volunteerId) {
        return RegistrationCollection.from(repository.findAll()).forVolunteer(volunteerId);
    }

    public RescueIterator<EventRegistration> withStatus(String status) {
        return RegistrationCollection.from(repository.findAll()).withStatus(status);
    }

    public RescueIterator<EventRegistration> page(int pageNumber, int pageSize) {
        return RegistrationCollection.from(repository.findAll()).page(pageNumber, pageSize);
    }
}
