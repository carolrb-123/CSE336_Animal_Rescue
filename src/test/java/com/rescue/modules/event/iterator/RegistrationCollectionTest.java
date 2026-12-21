package com.rescue.modules.event.iterator;

import com.rescue.core.iterator.RescueIterator;
import com.rescue.modules.event.model.EventRegistration;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RegistrationCollectionTest {
    private final List<EventRegistration> registrations = List.of(
            registration(1, 10, 100, "Registered"),
            registration(2, 10, 101, "Completed"),
            registration(3, 11, 100, "Cancelled"),
            registration(4, 10, 102, "Confirmed"));

    @Test
    void filtersByEventVolunteerAndStatus() {
        RegistrationCollection collection = RegistrationCollection.from(registrations);
        assertEquals(List.of(1, 2, 4), drain(collection.forEvent(10)).stream()
                .map(EventRegistration::getId).toList());
        assertEquals(List.of(1, 3), drain(collection.forVolunteer(100)).stream()
                .map(EventRegistration::getId).toList());
        assertEquals(List.of(2), drain(collection.withStatus("completed")).stream()
                .map(EventRegistration::getId).toList());
    }

    @Test
    void returnsOnlyRequestedPage() {
        assertEquals(List.of(3, 4), drain(RegistrationCollection.from(registrations).page(1, 2))
                .stream().map(EventRegistration::getId).toList());
    }

    private static EventRegistration registration(int id, int event, int volunteer, String status) {
        return new EventRegistration(id, event, volunteer, status, LocalDateTime.now());
    }

    private static <T> List<T> drain(RescueIterator<T> iterator) {
        java.util.ArrayList<T> items = new java.util.ArrayList<>();
        while (iterator.hasNext()) items.add(iterator.next());
        return items;
    }
}
