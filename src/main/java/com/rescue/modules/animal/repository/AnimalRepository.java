package com.rescue.modules.animal.repository;

import com.rescue.core.repository.LookupTable;

import com.rescue.modules.animal.model.Animal;
import com.rescue.core.singleton.DataStore;

public class AnimalRepository extends LookupTable<Animal> {
	public AnimalRepository() {
		super(DataStore.getInstance().getAnimals());
	}
}