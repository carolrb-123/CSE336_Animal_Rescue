package com.rescue.modules.payment.model;

import com.rescue.modules.shared.Entity;

import java.time.LocalDateTime;

public class Payment implements Entity {

    private int id;
    private final int donationId;
    private final double amount;
    private final PaymentMethod method;

    private PaymentStatus status;
    private String transactionId;
    private String cardLastFour;

    private final LocalDateTime createdAt;
    // What the money is for: "DONATION" (donationId = donation id)
    // or "ADOPTION" (donationId = adoption record id). Added for AdoptionFacade.
    private String purpose = "DONATION";

    public Payment(
            int donationId,
            double amount,
            PaymentMethod method) {

        if (donationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid donation ID."
            );
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be positive."
            );
        }

        if (method == null) {
            throw new IllegalArgumentException(
                    "Payment method is required."
            );
        }

        this.donationId = donationId;
        this.amount = amount;
        this.method = method;

        this.status = PaymentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    // Used by AdoptionFacade: the same kind of payment, but for an adoption fee.
    public static Payment forAdoption(int adoptionId, double amount, PaymentMethod method) {
        Payment payment = new Payment(adoptionId, amount, method);
        payment.purpose = "ADOPTION";
        return payment;
    }

    public String getPurpose() {
        return purpose;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDonationId() {
        return donationId;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getCardLastFour() {
        return cardLastFour;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCardLastFour(String cardLastFour) {
        if (cardLastFour == null
                || !cardLastFour.matches("\\d{4}")) {
            throw new IllegalArgumentException(
                    "Only the last four card digits are accepted."
            );
        }

        this.cardLastFour = cardLastFour;
    }

    public void markSuccessful(String transactionId) {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending payments can succeed."
            );
        }

        if (transactionId == null || transactionId.isBlank()) {
            throw new IllegalArgumentException(
                    "Transaction ID is required."
            );
        }

        this.transactionId = transactionId;
        this.status = PaymentStatus.SUCCESSFUL;
    }

    public void markFailed() {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending payments can fail."
            );
        }

        this.status = PaymentStatus.FAILED;
    }

    public void markRefunded() {
        if (status != PaymentStatus.SUCCESSFUL) {
            throw new IllegalStateException(
                    "Only successful payments can be refunded."
            );
        }

        this.status = PaymentStatus.REFUNDED;
    }
}