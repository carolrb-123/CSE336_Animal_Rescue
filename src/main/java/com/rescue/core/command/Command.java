package com.rescue.core.command;

public interface Command {
    void execute();
    void undo();
}