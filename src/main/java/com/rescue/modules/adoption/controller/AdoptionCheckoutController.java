package com.rescue.modules.adoption.controller;

import com.rescue.modules.adopter.model.Adopter;
import com.rescue.modules.adopter.repository.AdopterRepository;
import com.rescue.modules.adoption.facade.AdoptionFacade;
import com.rescue.modules.adoption.facade.AdoptionResult;
import com.rescue.modules.adoption.model.AdoptionRecord;
import com.rescue.modules.adoption.repository.AdoptionRepository;
import com.rescue.modules.adoption.view.AdoptionView;
import com.rescue.modules.animal.model.Animal;
import com.rescue.modules.animal.repository.AnimalRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// The controller of the Adoptions screen. It only reads the form and calls the AdoptionFacade:
// the facade does the State check, the payment, the adoption Command and the notifications.
public class AdoptionCheckoutController {

    private final AdoptionView view;
    private final AdoptionFacade facade;
    private final AnimalRepository animalRepository;
    private final AdopterRepository adopterRepository;
    private final AdoptionRepository adoptionRepository;

    public AdoptionCheckoutController(AdoptionView view) {
        this.view = view;
        this.animalRepository = new AnimalRepository();
        this.adopterRepository = new AdopterRepository();
        this.adoptionRepository = new AdoptionRepository();
        this.facade = new AdoptionFacade();

        view.addAdoptListener(e -> adopt());
        view.addUndoListener(e -> undo());
        view.getBackBtn().addActionListener(e -> view.dispose());
        refresh();
    }

    public AdoptionView getView() {
        return view;
    }

    private void adopt() {
        if (view.getSelectedAnimalId() < 0) {
            view.showMessage("There is no animal available for adoption.");
            return;
        }
        if (view.getSelectedAdopterId() < 0) {
            view.showMessage("Please add an adopter first (Adopter Management).");
            return;
        }

        double fee;
        try {
            fee = Double.parseDouble(view.getFeeText());
        } catch (NumberFormatException ex) {
            view.showMessage("Please enter the fee as a number (0 for no fee).");
            return;
        }

        // FACADE: one call does the whole adoption.
        AdoptionResult result = facade.adopt(view.getSelectedAnimalId(), view.getSelectedAdopterId(),
                fee, view.getPaymentMethod(), view.getCardLastFour());

        view.showMessage(result.getMessage());
        if (result.isSuccess()) {
            view.clearPayment();
            refresh();
        }
    }

    private void undo() {
        view.showMessage(facade.undoLastAdoption());
        refresh();
    }

    // Fills the two lists and the table again.
    private void refresh() {
        List<String> animals = new ArrayList<>();
        for (Animal animal : animalRepository.findAll()) {
            if (animal.canBeAdopted()) {
                animals.add(animal.getId() + " - " + animal.getName() + " (" + animal.getSpecies() + ")");
            }
        }
        view.setAnimals(animals);

        List<String> adopters = new ArrayList<>();
        for (Adopter adopter : adopterRepository.findAll()) {
            adopters.add(adopter.getId() + " - " + adopter.getName());
        }
        view.setAdopters(adopters);

        view.clearRecords();
        for (AdoptionRecord record : adoptionRepository.findAll()) {
            view.addRecord(record.getId(), animalName(record.getAnimalId()),
                    adopterName(record.getAdopterId()), record.getAdoptionDate().toString());
        }
    }

    private String animalName(int id) {
        Optional<Animal> animal = animalRepository.findById(id);
        if (animal.isPresent()) {
            return animal.get().getName();
        }
        return "#" + id;
    }

    private String adopterName(int id) {
        Optional<Adopter> adopter = adopterRepository.findById(id);
        if (adopter.isPresent()) {
            return adopter.get().getName();
        }
        return "#" + id;
    }
}
