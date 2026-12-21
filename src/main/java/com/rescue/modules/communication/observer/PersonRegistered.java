package com.rescue.modules.communication.observer;

import com.rescue.modules.shared.Recipient;
import com.rescue.modules.shared.RecipientType;

// The news the Volunteers and Adopters screens publish when a new person joins.
// Example: "Youssef" joined as a VOLUNTEER.
public class PersonRegistered {

    private final Recipient person;
    private final RecipientType type;   // VOLUNTEER or ADOPTER

    public PersonRegistered(Recipient person, RecipientType type) {
        this.person = person;
        this.type = type;
    }

    public Recipient getPerson() {
        return person;
    }

    public RecipientType getType() {
        return type;
    }

    public String getSummary() {
        return "New " + type + ": " + person.getName();
    }
}
