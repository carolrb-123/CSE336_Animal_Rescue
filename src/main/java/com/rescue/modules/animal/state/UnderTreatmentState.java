package com.rescue.modules.animal.state;

public class UnderTreatmentState implements AnimalState {

    @Override
    public String getStatus() {
        return "UNDER_TREATMENT";
    }

    @Override
    public boolean canBeAdopted() {
        return false;
    }
}