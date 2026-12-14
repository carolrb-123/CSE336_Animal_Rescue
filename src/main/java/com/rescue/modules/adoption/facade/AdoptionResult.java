package com.rescue.modules.adoption.facade;

import com.rescue.modules.adoption.model.AdoptionRecord;
import com.rescue.modules.payment.model.Payment;

// What AdoptionFacade gives back to the screen after an adoption.
public class AdoptionResult {

    private final boolean success;
    private final String message;
    private final AdoptionRecord record;   // null if it failed
    private final Payment payment;         // null if there was no fee

    public AdoptionResult(boolean success, String message, AdoptionRecord record, Payment payment) {
        this.success = success;
        this.message = message;
        this.record = record;
        this.payment = payment;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public AdoptionRecord getRecord() {
        return record;
    }

    public Payment getPayment() {
        return payment;
    }
}
