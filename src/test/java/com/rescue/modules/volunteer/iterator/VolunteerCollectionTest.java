package com.rescue.modules.volunteer.iterator;

import com.rescue.core.iterator.RescueIterator;
import com.rescue.modules.volunteer.model.Volunteer;
import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class VolunteerCollectionTest {
    private final List<Volunteer> volunteers = List.of(
            volunteer(1, "Maya", List.of("Care")),
            volunteer(2, "Omar", List.of("Driving")),
            volunteer(3, "Mona", List.of("Care", "First Aid")));

    @Test
    void filtersVolunteersAndPagesTheFilteredResult() {
        VolunteerCollection collection = VolunteerCollection.from(volunteers);
        RescueIterator<Volunteer> matches =
                collection.filteredIterator(v -> v.getSkills().contains("Care"));
        assertEquals(List.of(1, 3), drain(matches).stream().map(Volunteer::getId).toList());

        assertEquals(List.of(3), drain(collection.page(1, 2))
                .stream().map(Volunteer::getId).toList());
    }

    @Test
    void collectionIsSnapshotAndDoesNotReflectLaterSourceChanges() {
        java.util.ArrayList<Volunteer> source = new java.util.ArrayList<>(volunteers);
        VolunteerCollection collection = VolunteerCollection.from(source);
        source.clear();
        assertEquals(3, collection.size());
    }

    private static Volunteer volunteer(int id, String name, List<String> skills) {
        return new Volunteer(id, name, name.toLowerCase() + "@example.com", "010",
                skills, List.of("Morning"), List.of());
    }

    private static <T> List<T> drain(RescueIterator<T> iterator) {
        java.util.ArrayList<T> items = new java.util.ArrayList<>();
        while (iterator.hasNext()) items.add(iterator.next());
        return items;
    }
}
