package com.rescue.modules.event.service;

import com.rescue.modules.event.iterator.RegistrationCollection;
import com.rescue.modules.event.model.EventRegistration;
import com.rescue.modules.event.model.RescueEvent;
import com.rescue.modules.event.repository.EventRegistrationRepository;
import com.rescue.modules.event.repository.RescueEventRepository;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Simple event impact metrics based on completed attendance. */
public final class EventImpactService {
    private final RescueEventRepository events;
    private final EventRegistrationRepository registrations;

    public EventImpactService(RescueEventRepository events, EventRegistrationRepository registrations) {
        this.events = Objects.requireNonNull(events, "events");
        this.registrations = Objects.requireNonNull(registrations, "registrations");
    }

    public Map<YearMonth, Double> completedVolunteerHoursByEventMonth() {
        Map<YearMonth, Double> totals = new LinkedHashMap<>();
        for (RescueEvent event : events.findAll()) {
            YearMonth month = YearMonth.from(event.getDate());
            var iterator = RegistrationCollection.from(registrations.findAll()).forEvent(event.getId());
            while (iterator.hasNext()) {
                EventRegistration registration = iterator.next();
                if ("Completed".equalsIgnoreCase(registration.getStatus()))
                    totals.merge(month, event.getHours(), Double::sum);
            }
        }
        return Map.copyOf(totals);
    }

    public int completedRegistrationsForEvent(int eventId) {
        int count = 0;
        var iterator = RegistrationCollection.from(registrations.findAll()).forEvent(eventId);
        while (iterator.hasNext())
            if ("Completed".equalsIgnoreCase(iterator.next().getStatus())) count++;
        return count;
    }
}
