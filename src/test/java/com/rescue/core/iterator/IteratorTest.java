package com.rescue.core.iterator;

import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class IteratorTest {
    @Test
    void filteredIteratorSkipsNonMatchingElementsAndCachesLookahead() {
        RescueIterator<Integer> iterator =
                new FilteredIterator<>(List.of(1, 2, 3, 4, 5).iterator(), value -> value % 2 == 0);
        assertTrue(iterator.hasNext());
        assertTrue(iterator.hasNext());
        assertEquals(2, iterator.next());
        assertEquals(4, iterator.next());
        assertFalse(iterator.hasNext());
        assertThrows(java.util.NoSuchElementException.class, iterator::next);
    }

    @Test
    void pagedIteratorReturnsOnlyRequestedWindow() {
        RescueIterator<Integer> iterator =
                new PagedIterator<>(List.of(0, 1, 2, 3, 4, 5).iterator(), 2, 3);
        assertEquals(List.of(2, 3, 4), drain(iterator));
    }

    @Test
    void pagedIteratorValidatesArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> new PagedIterator<>(List.of(1).iterator(), -1, 2));
        assertThrows(IllegalArgumentException.class,
                () -> new PagedIterator<>(List.of(1).iterator(), 0, 0));
    }

    private static <T> List<T> drain(RescueIterator<T> iterator) {
        java.util.ArrayList<T> items = new java.util.ArrayList<>();
        while (iterator.hasNext()) items.add(iterator.next());
        return items;
    }
}
