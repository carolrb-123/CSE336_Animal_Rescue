package com.rescue.modules.event.iterator;

import com.rescue.core.iterator.FilteredIterator;
import com.rescue.core.iterator.PagedIterator;
import com.rescue.core.iterator.RescueIterator;
import com.rescue.modules.event.model.EventRegistration;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Aggregate for event registrations, supporting filtered and paged traversal.
 */
public final class RegistrationCollection {
    private final List<EventRegistration> registrations;

    public RegistrationCollection(List<EventRegistration> registrations) {
        this.registrations = List.copyOf(
                Objects.requireNonNull(registrations, "registrations"));
    }

    public static RegistrationCollection from(List<EventRegistration> registrations) {
        return new RegistrationCollection(registrations);
    }

    public int size() {
        return registrations.size();
    }

    public RescueIterator<EventRegistration> iterator() {
        return new SnapshotIterator<>(registrations);
    }

    public RescueIterator<EventRegistration> filteredIterator(
            Predicate<? super EventRegistration> predicate) {
        return new FilteredIterator<>(registrations.iterator(),
                Objects.requireNonNull(predicate, "predicate"));
    }

    public RescueIterator<EventRegistration> forEvent(int eventId) {
        return filteredIterator(registration -> registration.getEventId() == eventId);
    }

    public RescueIterator<EventRegistration> forVolunteer(int volunteerId) {
        return filteredIterator(registration -> registration.getVolunteerId() == volunteerId);
    }

    public RescueIterator<EventRegistration> withStatus(String status) {
        String expected = Objects.requireNonNull(status, "status").trim();
        return filteredIterator(registration ->
                registration.getStatus() != null
                        && registration.getStatus().equalsIgnoreCase(expected));
    }

    public RescueIterator<EventRegistration> page(int pageNumber, int pageSize) {
        if (pageNumber < 0) throw new IllegalArgumentException("Page number cannot be negative.");
        long offset = (long) pageNumber * pageSize;
        if (offset > Integer.MAX_VALUE) offset = Integer.MAX_VALUE;
        return new PagedIterator<>(registrations.iterator(), (int) offset, pageSize);
    }

    private static final class SnapshotIterator<T> implements RescueIterator<T> {
        private final java.util.Iterator<T> delegate;
        private SnapshotIterator(List<T> items) { delegate = items.iterator(); }
        @Override public boolean hasNext() { return delegate.hasNext(); }
        @Override public T next() { return delegate.next(); }
    }
}
