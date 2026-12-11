package com.rescue.modules.adopter.repository;

import com.rescue.core.repository.LookupTable;

import com.rescue.modules.adopter.model.Adopter;
import com.rescue.core.singleton.DataStore;

public class AdopterRepository extends LookupTable<Adopter> {
	public AdopterRepository() {
		super(DataStore.getInstance().getAdopters());
	}
}