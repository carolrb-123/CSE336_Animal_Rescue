package com.rescue.modules.user.repository;

import com.rescue.core.repository.LookupTable;

import com.rescue.core.singleton.DataStore;
import com.rescue.modules.user.model.User;

public class UserRepository extends LookupTable<User> {
    public UserRepository() {
        super(DataStore.getInstance().getUsers());
    }
}