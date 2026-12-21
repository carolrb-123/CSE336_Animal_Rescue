package com.rescue.core.iterator;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Iterator that lazily visits only elements matching a predicate.
 */
public final class FilteredIterator<T> implements RescueIterator<T> {
    private final Iterator<T> source;
    private final Predicate<? super T> predicate;
    private T next;
    private boolean prepared;

    public FilteredIterator(Iterator<T> source, Predicate<? super T> predicate) {
        this.source = Objects.requireNonNull(source, "source");
        this.predicate = Objects.requireNonNull(predicate, "predicate");
    }

    @Override
    public boolean hasNext() {
        prepareNext();
        return prepared;
    }

    @Override
    public T next() {
        prepareNext();
        if (!prepared) {
            throw new NoSuchElementException("No more elements match the filter.");
        }
        T result = next;
        next = null;
        prepared = false;
        return result;
    }

    private void prepareNext() {
        if (prepared) return;
        while (source.hasNext()) {
            T candidate = source.next();
            if (predicate.test(candidate)) {
                next = candidate;
                prepared = true;
                return;
            }
        }
    }
}
