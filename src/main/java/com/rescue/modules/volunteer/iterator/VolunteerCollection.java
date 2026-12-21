package com.rescue.modules.volunteer.iterator;

import com.rescue.core.iterator.FilteredIterator;
import com.rescue.core.iterator.PagedIterator;
import com.rescue.core.iterator.RescueIterator;
import com.rescue.modules.volunteer.model.Volunteer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Aggregate for volunteers, exposing filtered and paged iterator traversal.
 */
public final class VolunteerCollection {
    private final List<Volunteer> volunteers;

    public VolunteerCollection(List<Volunteer> volunteers) {
        this.volunteers = List.copyOf(Objects.requireNonNull(volunteers, "volunteers"));
    }

    public static VolunteerCollection from(List<Volunteer> volunteers) {
        return new VolunteerCollection(volunteers);
    }

    public int size() {
        return volunteers.size();
    }

    public RescueIterator<Volunteer> iterator() {
        return new SnapshotIterator<>(volunteers);
    }

    public RescueIterator<Volunteer> filteredIterator(Predicate<? super Volunteer> predicate) {
        return new FilteredIterator<>(volunteers.iterator(),
                Objects.requireNonNull(predicate, "predicate"));
    }

    public RescueIterator<Volunteer> page(int pageNumber, int pageSize) {
        if (pageNumber < 0) throw new IllegalArgumentException("Page number cannot be negative.");
        long offset = (long) pageNumber * pageSize;
        if (offset > Integer.MAX_VALUE) offset = Integer.MAX_VALUE;
        return new PagedIterator<>(volunteers.iterator(), (int) offset, pageSize);
    }

    public List<Volunteer> asList() {
        return new ArrayList<>(volunteers);
    }

    private static final class SnapshotIterator<T> implements RescueIterator<T> {
        private final java.util.Iterator<T> delegate;
        private SnapshotIterator(List<T> items) { delegate = items.iterator(); }
        @Override public boolean hasNext() { return delegate.hasNext(); }
        @Override public T next() { return delegate.next(); }
    }
}
