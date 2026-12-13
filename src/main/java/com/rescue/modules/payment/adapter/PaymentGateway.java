package com.rescue.modules.payment.adapter;

import com.rescue.modules.payment.model.Payment;

public interface PaymentGateway {

    PaymentResult processPayment(Payment payment);

    boolean refundPayment(Payment payment);
}