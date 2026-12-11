package com.rescue.core.repository;

import com.rescue.modules.shared.Entity;

public record RepositoryEvent<T extends Entity>(Operation operation, T entity) {

    public enum Operation {
        SAVED,
        DELETED
    }
}