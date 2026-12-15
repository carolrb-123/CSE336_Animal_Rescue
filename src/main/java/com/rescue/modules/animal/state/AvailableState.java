package com.rescue.modules.animal.state;

public class AvailableState implements AnimalState {

    @Override
    public String getStatus() {
        return "AVAILABLE";
    }

    @Override
    public boolean canBeAdopted() {
        return true;
    }
}