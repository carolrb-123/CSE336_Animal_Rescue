package com.rescue.modules.volunteer.iterator;

import com.rescue.core.iterator.RescueIterator;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.volunteer.repository.VolunteerRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Repository-backed read facade for filtered and paged volunteer traversal.
 */
public final class VolunteerDirectory {
    private final VolunteerRepository repository;

    public VolunteerDirectory(VolunteerRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository");
    }

    public RescueIterator<Volunteer> all() {
        return VolunteerCollection.from(repository.findAll()).iterator();
    }

    public RescueIterator<Volunteer> search(Predicate<? super Volunteer> predicate,
                                            int pageNumber, int pageSize) {
        List<Volunteer> matches = new ArrayList<>();
        RescueIterator<Volunteer> filtered =
                VolunteerCollection.from(repository.findAll()).filteredIterator(predicate);
        while (filtered.hasNext()) matches.add(filtered.next());
        return VolunteerCollection.from(matches).page(pageNumber, pageSize);
    }
}
