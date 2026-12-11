package com.rescue.modules.donation.model;

import com.rescue.modules.shared.Entity;

public interface Donation extends Entity{

    void setId(int id);
    double getAmount();
    String getReceiptText();
    Donor getDonor();
}
