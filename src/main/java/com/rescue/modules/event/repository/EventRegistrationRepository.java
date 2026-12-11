package com.rescue.modules.event.repository;

import com.rescue.core.repository.LookupTable;

import com.rescue.core.singleton.DataStore;
import com.rescue.modules.event.model.EventRegistration;

public class EventRegistrationRepository extends LookupTable<EventRegistration> {

    public EventRegistrationRepository() {
        super(DataStore.getInstance().getEventRegistrations());
    }

    @Override
    public void save(EventRegistration registration) {
        if (registration.getId() <= 0) {
            registration.setId(nextId());
        }
        super.save(registration);
    }


}
