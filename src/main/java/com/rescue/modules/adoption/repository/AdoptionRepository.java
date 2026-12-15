package com.rescue.modules.adoption.repository;

import com.rescue.core.repository.LookupTable;
import com.rescue.core.singleton.DataStore;
import com.rescue.modules.adoption.model.AdoptionRecord;

public class AdoptionRepository extends LookupTable<AdoptionRecord> {

    public AdoptionRepository() {
        super(DataStore.getInstance().getAdoptionRecords());
    }
}