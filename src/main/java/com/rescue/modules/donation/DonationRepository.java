package com.rescue.modules.donation;

import com.rescue.core.repository.Repository;

import com.rescue.core.singleton.DataStore;
import com.rescue.modules.donation.model.Donation;
import java.util.*;

public class DonationRepository implements Repository<Donation> {


    private final Map<Integer, Donation> donations = DataStore.getInstance().getDonations();
    private int nextId = 1;

    @Override
    public void save(Donation donation) {
        if (donation.getId() <= 0) {
            donation.setId(nextId++);
        } else {
            nextId = Math.max(nextId, donation.getId() + 1);
        }

        donations.put(donation.getId(), donation);
    }

    @Override
    public Optional<Donation> findById(int id) {
        return Optional.ofNullable(donations.get(id));
    }

    @Override
    public List<Donation> findAll() {
        return new ArrayList<>(donations.values());
    }

    @Override
    public void delete(int id) {
        donations.remove(id);
    }
}