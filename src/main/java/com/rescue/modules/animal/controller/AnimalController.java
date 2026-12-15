package com.rescue.modules.animal.controller;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

import javax.swing.SwingUtilities;

import com.rescue.core.repository.RepositoryEvent;
import com.rescue.modules.animal.model.Animal;
import com.rescue.modules.animal.repository.AnimalRepository;
import com.rescue.modules.animal.view.AnimalView;
import com.rescue.modules.communication.CommunicationModule;
import com.rescue.modules.communication.observer.AnimalStatusChanged;
import com.rescue.modules.communication.observer.Observer;

public class AnimalController {

    private final AnimalView view;
    private final AnimalRepository repository;

    private final Observer<RepositoryEvent<Animal>> repositoryObserver = event -> {
        if (SwingUtilities.isEventDispatchThread()) {
            refreshTable();
        } else {
            SwingUtilities.invokeLater(this::refreshTable);
        }
    };

    public AnimalController(
            AnimalView view,
            AnimalRepository repository) {

        this.view = view;
        this.repository = repository;

        this.view.getBackBtn().addActionListener(e -> this.view.dispose());

        repository.addObserver(repositoryObserver);

        view.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                repository.removeObserver(repositoryObserver);
            }
        });

        view.getAddButton().addActionListener(e -> addAnimal());
        view.getUpdateButton().addActionListener(e -> updateAnimal());
        view.getDeleteButton().addActionListener(e -> deleteAnimal());
        view.getClearButton().addActionListener(e -> clearFields());

        view.getAnimalTable()
                .getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        loadSelectedAnimal();
                    }
                });

        refreshTable();
    }

    private void addAnimal() {

        try {
            String name = view.getNameField().getText().trim();
            String species = (String) view.getSpeciesComboBox().getSelectedItem();
            String healthStatus = (String) view.getHealthComboBox().getSelectedItem();

            boolean available = view.getAvailableCheckBox().isSelected();

            if (name.isEmpty()
                    || view.getSpeciesComboBox().getSelectedIndex() == 0
                    || view.getHealthComboBox().getSelectedIndex() == 0) {

                view.showMessage(
                        "Enter a name and select a species and health status."
                );
                return;
            }

            Animal animal = new Animal(
                    repository.nextId(),
                    name,
                    species,
                    (Integer) view.getAgeYearsSpinner().getValue(),
                    (Integer) view.getAgeMonthsSpinner().getValue(),
                    healthStatus,
                    available,
                    view.getDescriptionArea().getText().trim()
            );

            repository.save(animal);

            if (animal.isAvailableForAdoption()) {
                CommunicationModule.getInstance().getAnimalSubject().publish(
                        new AnimalStatusChanged(
                                animal.getId(),
                                animal.getName(),
                                "NEW",
                                "AVAILABLE",
                                null
                        )
                );
            }

            refreshTable();
            clearFields();
            view.showMessage("Animal added successfully!");

        } catch (NumberFormatException ex) {
            view.showMessage("Please enter valid animal information.");
        }
    }

    private void updateAnimal() {

        try {
            int id = Integer.parseInt(
                    view.getIdField().getText().trim()
            );

            Animal oldAnimal = repository.findById(id).orElse(null);

            if (oldAnimal == null) {
                view.showMessage("Animal not found.");
                return;
            }

            String name = view.getNameField().getText().trim();
            String species = (String) view.getSpeciesComboBox().getSelectedItem();
            String healthStatus = (String) view.getHealthComboBox().getSelectedItem();

            boolean available = view.getAvailableCheckBox().isSelected();

            if (name.isEmpty()
                    || view.getSpeciesComboBox().getSelectedIndex() == 0
                    || view.getHealthComboBox().getSelectedIndex() == 0) {

                view.showMessage(
                        "Enter a name and select a species and health status."
                );
                return;
            }

            Animal updatedAnimal = new Animal(
                    id,
                    name,
                    species,
                    (Integer) view.getAgeYearsSpinner().getValue(),
                    (Integer) view.getAgeMonthsSpinner().getValue(),
                    healthStatus,
                    available,
                    view.getDescriptionArea().getText().trim()
            );

            // Preserve the existing state if the animal was already adopted.
            if ("ADOPTED".equals(oldAnimal.getStatus())) {
                updatedAnimal.setState(oldAnimal.getState());
            }

            repository.save(updatedAnimal);

            String oldStatus = statusOf(oldAnimal);
            String newStatus = statusOf(updatedAnimal);

            if (!oldStatus.equals(newStatus)) {
                CommunicationModule.getInstance().getAnimalSubject().publish(
                        new AnimalStatusChanged(
                                id,
                                name,
                                oldStatus,
                                newStatus,
                                null
                        )
                );
            }

            refreshTable();
            clearFields();

            view.showMessage("Animal updated successfully!");

        } catch (NumberFormatException ex) {
            view.showMessage(
                    "Select an animal from the table before updating it."
            );
        }
    }

    private String statusOf(Animal animal) {
        return animal.getStatus();
    }

    private void deleteAnimal() {

        try {
            int id = Integer.parseInt(
                    view.getIdField().getText().trim()
            );

            if (repository.findById(id).isEmpty()) {
                view.showMessage("Animal not found.");
                return;
            }

            repository.delete(id);

            clearFields();

            view.showMessage("Animal deleted successfully!");

        } catch (NumberFormatException ex) {
            view.showMessage(
                    "Select an animal from the table before deleting it."
            );
        }
    }

    private void loadSelectedAnimal() {

        int selectedRow = view.getAnimalTable().getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        int modelRow = view.getAnimalTable()
                .convertRowIndexToModel(selectedRow);

        int id = Integer.parseInt(
                view.getTableModel().getValueAt(modelRow, 0).toString()
        );

        repository.findById(id).ifPresent(animal -> {

            view.getIdField().setText(
                    String.valueOf(animal.getId())
            );

            view.getNameField().setText(animal.getName());

            view.getSpeciesComboBox().setSelectedItem(animal.getSpecies());

            view.getAgeYearsSpinner().setValue(animal.getAgeYears());

            view.getAgeMonthsSpinner().setValue(animal.getAgeMonths());

            view.getHealthComboBox().setSelectedItem(animal.getHealthStatus());

            view.getDescriptionArea().setText(animal.getDescription());

            view.getAvailableCheckBox().setSelected(
                    animal.isAvailableForAdoption()
            );
        });
    }

    private void refreshTable() {

        view.getTableModel().setRowCount(0);

        List<Animal> animals = repository.findAll();

        for (Animal animal : animals) {

            view.getTableModel().addRow(new Object[]{
                    animal.getId(),
                    animal.getName(),
                    animal.getSpecies(),
                    animal.getAgeYears(),
                    animal.getAgeMonths(),
                    animal.getHealthStatus(),
                    animal.isAvailableForAdoption()
            });
        }
    }

    private void clearFields() {

        view.getIdField().setText("");
        view.getNameField().setText("");

        view.getSpeciesComboBox().setSelectedIndex(0);

        view.getAgeYearsSpinner().setValue(0);
        view.getAgeMonthsSpinner().setValue(0);

        view.getHealthComboBox().setSelectedIndex(0);

        view.getDescriptionArea().setText("");

        view.getAvailableCheckBox().setSelected(false);

        view.getAnimalTable().clearSelection();
    }
}