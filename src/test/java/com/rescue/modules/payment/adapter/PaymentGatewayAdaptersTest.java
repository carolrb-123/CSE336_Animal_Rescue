
package com.rescue.modules.payment.adapter;

import com.rescue.modules.payment.model.Payment;
import com.rescue.modules.payment.model.PaymentMethod;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentGatewayAdaptersTest {

    @Test
    void cardAdapterProcessesPayment() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);
        PaymentGateway gateway =
                new CardGatewayAdapter(new CardProcessorAPI());

        PaymentResult result = gateway.processPayment(payment);

        assertTrue(result.isSuccessful());
        assertNotNull(result.getTransactionId());
        assertTrue(result.getTransactionId().startsWith("CARD-"));
        assertEquals("Card payment successful.", result.getMessage());
    }

    @Test
    void cardAdapterHandlesDeclinedPayment() {
        CardProcessorAPI failingAPI = new CardProcessorAPI() {
            @Override
            public String chargeCard(long amountInCents) {
                return "DECLINED";
            }
        };

        PaymentGateway gateway = new CardGatewayAdapter(failingAPI);
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);

        PaymentResult result = gateway.processPayment(payment);

        assertFalse(result.isSuccessful());
        assertNull(result.getTransactionId());
        assertEquals("Card payment declined.", result.getMessage());
    }

    @Test
    void cardAdapterRefundsPayment() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);
        payment.markSuccessful("CARD-123");

        PaymentGateway gateway =
                new CardGatewayAdapter(new CardProcessorAPI());

        assertTrue(gateway.refundPayment(payment));
    }

    @Test
    void bankAdapterProcessesPayment() {
        Payment payment =
                new Payment(2, 150.0, PaymentMethod.BANK_TRANSFER);

        PaymentGateway gateway =
                new BankTransferAdapter(new BankTransferAPI());

        PaymentResult result = gateway.processPayment(payment);

        assertTrue(result.isSuccessful());
        assertEquals("BANK-2", result.getTransactionId());
        assertEquals(
                "Bank transfer initiated successfully.",
                result.getMessage()
        );
    }

    @Test
    void bankAdapterHandlesRejectedTransfer() {
        BankTransferAPI failingAPI = new BankTransferAPI() {
            @Override
            public String initiateTransfer(double amount, int donationId) {
                return "TRANSFER_REJECTED";
            }
        };

        PaymentGateway gateway = new BankTransferAdapter(failingAPI);
        Payment payment =
                new Payment(2, 150.0, PaymentMethod.BANK_TRANSFER);

        PaymentResult result = gateway.processPayment(payment);

        assertFalse(result.isSuccessful());
        assertNull(result.getTransactionId());
        assertEquals("Bank transfer was rejected.", result.getMessage());
    }

    @Test
    void bankAdapterRefundsPayment() {
        Payment payment =
                new Payment(2, 150.0, PaymentMethod.BANK_TRANSFER);
        payment.markSuccessful("BANK-2");

        PaymentGateway gateway =
                new BankTransferAdapter(new BankTransferAPI());

        assertTrue(gateway.refundPayment(payment));
    }

    @Test
    void walletAdapterProcessesPayment() {
        Payment payment = new Payment(3, 75.0, PaymentMethod.WALLET);

        PaymentGateway gateway =
                new WalletAdapter(new WalletAPI());

        PaymentResult result = gateway.processPayment(payment);

        assertTrue(result.isSuccessful());
        assertEquals("WALLET-3", result.getTransactionId());
        assertEquals("Wallet payment successful.", result.getMessage());
    }

    @Test
    void walletAdapterHandlesFailedPayment() {
        WalletAPI failingAPI = new WalletAPI() {
            @Override
            public String makePayment(double amount, int donationId) {
                return "FAILED";
            }
        };

        PaymentGateway gateway = new WalletAdapter(failingAPI);
        Payment payment = new Payment(3, 75.0, PaymentMethod.WALLET);

        PaymentResult result = gateway.processPayment(payment);

        assertFalse(result.isSuccessful());
        assertNull(result.getTransactionId());
        assertEquals("Wallet payment failed.", result.getMessage());
    }

    @Test
    void walletAdapterRefundsPayment() {
        Payment payment = new Payment(3, 75.0, PaymentMethod.WALLET);
        payment.markSuccessful("WALLET-3");

        PaymentGateway gateway =
                new WalletAdapter(new WalletAPI());

        assertTrue(gateway.refundPayment(payment));
    }

    @Test
    void allAdaptersCanBeUsedThroughSameInterface() {
        Payment payment1 = new Payment(1, 100, PaymentMethod.CARD);
        Payment payment2 = new Payment(2, 100, PaymentMethod.BANK_TRANSFER);
        Payment payment3 = new Payment(3, 100, PaymentMethod.WALLET);

        PaymentGateway[] gateways = {
                new CardGatewayAdapter(new CardProcessorAPI()),
                new BankTransferAdapter(new BankTransferAPI()),
                new WalletAdapter(new WalletAPI())
        };

        Payment[] payments = {payment1, payment2, payment3};

        for (int i = 0; i < gateways.length; i++) {
            PaymentResult result =
                    gateways[i].processPayment(payments[i]);

            assertTrue(result.isSuccessful());
            assertNotNull(result.getTransactionId());
        }
    }
}
