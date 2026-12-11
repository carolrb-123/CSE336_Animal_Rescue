package com.rescue.modules.volunteer.strategy;

import com.rescue.modules.volunteer.model.Volunteer;

import java.util.List;

public class AvailabilityMatchingStrategy implements VolunteerMatchingStrategy {

    @Override
    public String getName() {
        return "Match by availability";
    }

    @Override
    public List<Volunteer> match(List<Volunteer> volunteers, String criterion) {
        String availability = criterion.trim();
        return volunteers.stream()
                .filter(volunteer -> volunteer.getAvailability().stream()
                        .anyMatch(existing -> existing.equalsIgnoreCase(availability)))
                .toList();
    }
}
