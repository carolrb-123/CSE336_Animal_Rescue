package com.rescue.modules.volunteer.strategy;

import com.rescue.modules.volunteer.model.Volunteer;

import java.util.List;

public interface VolunteerMatchingStrategy {

    String getName();

    List<Volunteer> match(List<Volunteer> volunteers, String criterion);
}
