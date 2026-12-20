package com.rescue.modules.animal.state;

public class AdoptedState implements AnimalState {

    @Override
    public String getStatus() {
        return "ADOPTED";
    }

    @Override
    public boolean canBeAdopted() {
        return false;
    }
}