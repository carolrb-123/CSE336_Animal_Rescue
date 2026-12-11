package com.rescue.modules.event.repository;

import com.rescue.core.repository.LookupTable;

import com.rescue.core.singleton.DataStore;
import com.rescue.modules.event.model.RescueEvent;

public class RescueEventRepository extends LookupTable<RescueEvent> {

    public RescueEventRepository() {
        super(DataStore.getInstance().getEvents());
    }

    @Override
    public void save(RescueEvent event) {
        DataStore store = DataStore.getInstance();
        if (event.getId() <= 0) {
            event.setId(store.allocateEventId());
        } else {
            store.reserveEventId(event.getId());
        }
        super.save(event);
    }
}
