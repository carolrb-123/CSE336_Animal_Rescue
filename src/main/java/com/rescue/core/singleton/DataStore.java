package com.rescue.core.singleton;

import java.util.LinkedHashMap;
import java.util.Map;

import com.rescue.modules.adopter.model.Adopter;
import com.rescue.modules.adoption.model.AdoptionRecord;
import com.rescue.modules.animal.model.Animal;
import com.rescue.modules.communication.model.SentMessage;
import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.donation.model.Donor;
import com.rescue.modules.event.model.EventRegistration;
import com.rescue.modules.event.model.RescueEvent;
import com.rescue.modules.payment.model.Payment;
import com.rescue.modules.user.model.LookupItem;
import com.rescue.modules.user.model.User;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.user.model.Role;
import com.rescue.core.proxy.AuditLogEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class DataStore {
    private static DataStore instance = new DataStore();


    private Map<Integer, Animal> animals = new LinkedHashMap<>();
    private Map<Integer, Adopter> adopters = new LinkedHashMap<>();
    private Map<Integer, AdoptionRecord> adoptionRecords = new LinkedHashMap<>();
    private Map<Integer, Donation> donations = new LinkedHashMap<>();
    private Map<Integer, Donor> donors = new LinkedHashMap<>();
    private Map<Integer, SentMessage> sentMessages = new LinkedHashMap<>();
    private Map<Integer, Volunteer> volunteers = new LinkedHashMap<>();
    private Map<Integer, RescueEvent> events = new LinkedHashMap<>();
    private Map<Integer, EventRegistration> eventRegistrations = new LinkedHashMap<>();
    private Map<Integer, User> users = new LinkedHashMap<>();
    private Map<Integer, Payment> payments = new LinkedHashMap<>();
    private final List<AuditLogEntry> auditLogs = Collections.synchronizedList(new ArrayList<>());
    private final Map<Integer, LookupItem> lookupItems = new LinkedHashMap<>();

    private int nextVolunteerId = 1;
    private int nextEventId = 1;
    private int nextPaymentId = 1;


    private DataStore() {
        users.put(1, new User(1, "admin", "admin123", Role.ADMIN));
        users.put(2, new User(2, "volunteer1", "pass123", Role.VOLUNTEER));
        users.put(3, new User(3, "donor_sarah", "pass123", Role.DONOR));
        lookupItems.put(1, new LookupItem(1, "Species", "Dog"));
        lookupItems.put(2, new LookupItem(2, "Species", "Cat"));
        lookupItems.put(3, new LookupItem(3, "Species", "Bird"));
        lookupItems.put(4, new LookupItem(4, "Skill", "Animal Care"));
        lookupItems.put(5, new LookupItem(5, "Skill", "First Aid"));
        lookupItems.put(6, new LookupItem(6, "Skill", "Driving"));
        lookupItems.put(7, new LookupItem(7, "Event Type", "Adoption Drive"));
        lookupItems.put(8, new LookupItem(8, "Event Type", "Fundraiser"));
        lookupItems.put(9, new LookupItem(9, "Event Type", "Vaccination Clinic"));
    }

    public static DataStore getInstance() {
        return instance;
    }

    public Map<Integer, Animal> getAnimals() {
        return animals;
    }

    public Map<Integer, Adopter> getAdopters() {
        return adopters;
    }

    public Map<Integer, AdoptionRecord> getAdoptionRecords() {
        return adoptionRecords;
    }

    public Map<Integer, Donation> getDonations() {
        return donations;
    }

    public Map<Integer, Donor> getDonors() {
        return donors;
    }

    public Map<Integer, SentMessage> getSentMessages() {
        return sentMessages;
    }

    public Map<Integer, Volunteer> getVolunteers() {
        return volunteers;
    }

    public Map<Integer, RescueEvent> getEvents() {
        return events;
    }

    public Map<Integer, EventRegistration> getEventRegistrations() {
        return eventRegistrations;
    }

    public Map<Integer, User> getUsers() {
        return users;
    }

    public Map<Integer, Payment> getPayments() {
        return payments;
    }
    public List<AuditLogEntry> getAuditLogs() {return auditLogs;}
    public Map<Integer, LookupItem> getLookupItems() {
        return lookupItems;
    }

    public synchronized int allocateVolunteerId() {
        nextVolunteerId = Math.max(nextVolunteerId, nextIdAfter(volunteers));
        return nextVolunteerId++;
    }

    public synchronized void reserveVolunteerId(int id) {
        nextVolunteerId = Math.max(nextVolunteerId, id + 1);
    }

    public synchronized int allocateEventId() {
        nextEventId = Math.max(nextEventId, nextIdAfter(events));
        return nextEventId++;
    }

    public synchronized void reserveEventId(int id) {
        nextEventId = Math.max(nextEventId, id + 1);
    }

    public synchronized int allocatePaymentId() {
        nextPaymentId = Math.max(
                nextPaymentId,
                nextIdAfter(payments)
        );

        return nextPaymentId++;
    }

    public synchronized void reservePaymentId(int id) {
        nextPaymentId = Math.max(nextPaymentId, id + 1);
    }

    private static int nextIdAfter(Map<Integer, ?> items) {
        return items.keySet().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0) + 1;
    }
}