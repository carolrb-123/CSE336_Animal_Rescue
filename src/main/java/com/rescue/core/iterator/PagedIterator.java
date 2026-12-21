package com.rescue.core.iterator;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Iterator over a zero-based page of another iterator.
 * The page is defined by a non-negative offset and a positive page size.
 */
public final class PagedIterator<T> implements RescueIterator<T> {
    private final Iterator<T> source;
    private final int pageSize;
    private int skipped;
    private int returned;

    public PagedIterator(Iterator<T> source, int offset, int pageSize) {
        this.source = Objects.requireNonNull(source, "source");
        if (offset < 0) throw new IllegalArgumentException("Offset cannot be negative.");
        if (pageSize <= 0) throw new IllegalArgumentException("Page size must be positive.");
        while (skipped < offset && source.hasNext()) {
            source.next();
            skipped++;
        }
        this.pageSize = pageSize;
    }

    @Override
    public boolean hasNext() {
        return returned < pageSize && source.hasNext();
    }

    @Override
    public T next() {
        if (!hasNext()) throw new NoSuchElementException("The current page is exhausted.");
        returned++;
        return source.next();
    }
}
