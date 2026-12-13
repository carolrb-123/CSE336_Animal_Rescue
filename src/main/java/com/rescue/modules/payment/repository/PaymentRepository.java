
package com.rescue.modules.payment.repository;

import com.rescue.core.repository.Repository;
import com.rescue.core.singleton.DataStore;
import com.rescue.modules.payment.model.Payment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PaymentRepository implements Repository<Payment> {

    private final Map<Integer, Payment> payments =
            DataStore.getInstance().getPayments();

    @Override
    public void save(Payment payment) {

        if (payment == null) {
            throw new IllegalArgumentException(
                    "Payment cannot be null."
            );
        }

        if (payment.getId() <= 0) {
            payment.setId(
                    DataStore.getInstance().allocatePaymentId()
            );
        } else {
            DataStore.getInstance().reservePaymentId(
                    payment.getId()
            );
        }

        payments.put(payment.getId(), payment);
    }

    @Override
    public Optional<Payment> findById(int id) {
        return Optional.ofNullable(payments.get(id));
    }

    @Override
    public List<Payment> findAll() {
        return new ArrayList<>(payments.values());
    }

    @Override
    public void delete(int id) {
        payments.remove(id);
    }
}
