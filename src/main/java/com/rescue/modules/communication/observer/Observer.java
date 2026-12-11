package com.rescue.modules.communication.observer;

public interface Observer<E> {
    void update(E event);
}
