package com.rescue.modules.donation;

import com.rescue.core.repository.Repository;

import com.rescue.core.singleton.DataStore;
import com.rescue.modules.donation.model.Donor;
import java.util.*;

public class DonorRepository implements Repository<Donor> {


    private final Map<Integer, Donor> donors = DataStore.getInstance().getDonors();

    @Override
    public void save(Donor donor) {
        if (donor.getId() <= 0) {
            // Give it the next free number. (Every screen makes a new repository,
            // so a counter kept in this object would restart at 1 and overwrite old donors.)
            int biggestId = 0;
            for (int id : donors.keySet()) {
                if (id > biggestId) {
                    biggestId = id;
                }
            }
            donor.setId(biggestId + 1);
        }

        donors.put(donor.getId(), donor);
    }

    @Override
    public Optional<Donor> findById(int id) {
        return Optional.ofNullable(donors.get(id));
    }

    @Override
    public List<Donor> findAll() {
        return new ArrayList<>(donors.values());
    }

    @Override
    public void delete(int id) {
        donors.remove(id);
    }
}