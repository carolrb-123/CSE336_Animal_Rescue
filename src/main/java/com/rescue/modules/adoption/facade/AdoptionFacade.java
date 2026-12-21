package com.rescue.modules.adoption.facade;

import com.rescue.modules.adopter.model.Adopter;
import com.rescue.modules.adopter.repository.AdopterRepository;
import com.rescue.modules.adoption.command.AdoptAnimalCommand;
import com.rescue.modules.adoption.model.AdoptionRecord;
import com.rescue.modules.adoption.repository.AdoptionRepository;
import com.rescue.modules.animal.model.Animal;
import com.rescue.modules.animal.repository.AnimalRepository;
import com.rescue.modules.communication.facade.CommunicationFacade;
import com.rescue.modules.payment.adapter.BankTransferAPI;
import com.rescue.modules.payment.adapter.BankTransferAdapter;
import com.rescue.modules.payment.adapter.CardGatewayAdapter;
import com.rescue.modules.payment.adapter.CardProcessorAPI;
import com.rescue.modules.payment.adapter.PaymentGateway;
import com.rescue.modules.payment.adapter.PaymentResult;
import com.rescue.modules.payment.adapter.WalletAPI;
import com.rescue.modules.payment.adapter.WalletAdapter;
import com.rescue.modules.payment.command.RefundCommand;
import com.rescue.modules.payment.model.Payment;
import com.rescue.modules.payment.model.PaymentMethod;
import com.rescue.modules.payment.repository.PaymentRepository;
import com.rescue.modules.shared.Recipient;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// FACADE pattern - one simple call to adopt an animal.
//
// adopt(...) does all the steps in the right order:
//   1) find the animal and the adopter
//   2) State: ask the animal's state if it can be adopted
//   3) Adapter: pay the adoption fee (if there is one)
//   4) Command: run Maryam's AdoptAnimalCommand (marks the animal ADOPTED and saves the record)
//   5) Observer: tell the Communication part (email to the adopter, "Happy tails" post, dashboard)
//
// undoLastAdoption() goes back: Command undo, refund the fee, tell the Communication part.
public class AdoptionFacade {

    private final AnimalRepository animalRepository;
    private final AdopterRepository adopterRepository;
    private final AdoptionRepository adoptionRepository;
    private final PaymentRepository paymentRepository;

    // Remembered so the last adoption can be undone.
    private AdoptAnimalCommand lastCommand;
    private Payment lastPayment;
    private Animal lastAnimal;
    private String statusBeforeLastAdoption;

    public AdoptionFacade() {
        this(new AnimalRepository(), new AdopterRepository(), new AdoptionRepository(), new PaymentRepository());
    }

    public AdoptionFacade(AnimalRepository animalRepository, AdopterRepository adopterRepository,
                          AdoptionRepository adoptionRepository, PaymentRepository paymentRepository) {
        this.animalRepository = animalRepository;
        this.adopterRepository = adopterRepository;
        this.adoptionRepository = adoptionRepository;
        this.paymentRepository = paymentRepository;
    }

    // fee can be 0 (no payment). method and cardLastFour are only used when fee > 0.
    public AdoptionResult adopt(int animalId, int adopterId, double fee,
                                PaymentMethod method, String cardLastFour) {
        // 1) find the animal and the adopter
        Optional<Animal> foundAnimal = animalRepository.findById(animalId);
        if (!foundAnimal.isPresent()) {
            return new AdoptionResult(false, "Animal #" + animalId + " was not found.", null, null);
        }
        Optional<Adopter> foundAdopter = adopterRepository.findById(adopterId);
        if (!foundAdopter.isPresent()) {
            return new AdoptionResult(false, "Adopter #" + adopterId + " was not found.", null, null);
        }
        Animal animal = foundAnimal.get();
        Adopter adopter = foundAdopter.get();

        if (fee < 0) {
            return new AdoptionResult(false, "The adoption fee cannot be negative.", null, null);
        }
        if (fee > 0 && method == null) {
            return new AdoptionResult(false, "Please choose a payment method for the fee.", null, null);
        }
        if (fee > 0 && method == PaymentMethod.CARD && !isFourDigits(cardLastFour)) {
            return new AdoptionResult(false, "Please enter the last 4 digits of the card.", null, null);
        }

        // 2) State: can this animal be adopted right now?
        if (!animal.canBeAdopted()) {
            return new AdoptionResult(false, animal.getName() + " cannot be adopted (status: "
                    + animal.getStatus() + ").", null, null);
        }
        String oldStatus = animal.getStatus();

        // 3) Adapter: pay the fee. If it fails, nothing has changed yet.
        int recordId = adoptionRepository.nextId();
        Payment payment = null;
        if (fee > 0) {
            payment = Payment.forAdoption(recordId, fee, method);
            if (method == PaymentMethod.CARD) {
                payment.setCardLastFour(cardLastFour.trim());   // we keep the last 4 digits only
            }
            PaymentResult result = gatewayFor(method).processPayment(payment);
            if (!result.isSuccessful()) {
                return new AdoptionResult(false, "Payment failed: " + result.getMessage(), null, null);
            }
            payment.markSuccessful(result.getTransactionId());
            paymentRepository.save(payment);
        }

        // 4) Command: mark the animal ADOPTED and save the adoption record
        AdoptAnimalCommand command = new AdoptAnimalCommand(
                animalId, adopterId, animalRepository, adopterRepository, adoptionRepository);
        command.execute();
        animalRepository.save(animal);   // so the Animals table refreshes

        lastCommand = command;
        lastPayment = payment;
        lastAnimal = animal;
        statusBeforeLastAdoption = oldStatus;

        // 5) Observer: the adopter gets an email, the public page gets a "Happy tails" post
        List<Recipient> interested = new ArrayList<>();
        interested.add(adopter);
        CommunicationFacade.getInstance().animalStatusChanged(
                animal.getId(), animal.getName(), oldStatus, animal.getStatus(), interested);

        AdoptionRecord record = adoptionRepository.findById(recordId).get();
        return new AdoptionResult(true, animal.getName() + " was adopted by " + adopter.getName()
                + ". Adoption #" + record.getId() + ".", record, payment);
    }

    // Goes back on the last adoption: the animal is available again and the fee is refunded.
    public String undoLastAdoption() {
        if (lastCommand == null) {
            return "There is no adoption to undo.";
        }

        // Command: remove the record and give the animal its old state back
        lastCommand.undo();
        animalRepository.save(lastAnimal);

        // Refund the fee, if there was one
        String refundText = "";
        if (lastPayment != null) {
            new RefundCommand(lastPayment, gatewayFor(lastPayment.getMethod())).execute();
            refundText = " The fee was refunded.";
        }

        // Observer: tell the Communication part
        CommunicationFacade.getInstance().animalStatusChanged(
                lastAnimal.getId(), lastAnimal.getName(), "ADOPTED", statusBeforeLastAdoption, null);

        String message = "Adoption of " + lastAnimal.getName() + " was undone." + refundText;
        lastCommand = null;
        lastPayment = null;
        lastAnimal = null;
        return message;
    }

    public boolean canUndo() {
        return lastCommand != null;
    }

    // ---------- helpers ----------

    // Adapter: each payment method has its own gateway, but all of them look the same to us.
    private PaymentGateway gatewayFor(PaymentMethod method) {
        if (method == PaymentMethod.CARD) {
            return new CardGatewayAdapter(new CardProcessorAPI());
        }
        if (method == PaymentMethod.BANK_TRANSFER) {
            return new BankTransferAdapter(new BankTransferAPI());
        }
        return new WalletAdapter(new WalletAPI());
    }

    private boolean isFourDigits(String text) {
        if (text == null || text.trim().length() != 4) {
            return false;
        }
        for (int i = 0; i < 4; i++) {
            if (!Character.isDigit(text.trim().charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
