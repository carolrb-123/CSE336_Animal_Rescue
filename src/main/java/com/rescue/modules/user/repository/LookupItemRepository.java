package com.rescue.modules.user.repository;

import com.rescue.core.repository.LookupTable;
import com.rescue.core.singleton.DataStore;
import com.rescue.modules.user.model.LookupItem;

public class LookupItemRepository extends LookupTable<LookupItem> {
    public LookupItemRepository() {
        super(DataStore.getInstance().getLookupItems());
    }
}