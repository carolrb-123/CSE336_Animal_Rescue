package com.rescue.modules;

import com.rescue.core.singleton.DataStore;

// Empties the shared DataStore, so every test starts from nothing.
public class TestData {

    public static void clearAll() {
        DataStore store = DataStore.getInstance();
        store.getAnimals().clear();
        store.getAdopters().clear();
        store.getAdoptionRecords().clear();
        store.getDonations().clear();
        store.getDonors().clear();
        store.getPayments().clear();
        store.getSentMessages().clear();
        store.getVolunteers().clear();
        store.getEvents().clear();
        store.getEventRegistrations().clear();
    }

    // How many messages (sent or failed) are in the shared message log.
    public static int messageCount() {
        return DataStore.getInstance().getSentMessages().size();
    }
}
