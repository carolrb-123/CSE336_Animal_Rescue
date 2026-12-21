package com.rescue.modules.volunteer.controller;

import com.rescue.core.iterator.RescueIterator;
import com.rescue.modules.event.iterator.RegistrationCollection;
import com.rescue.modules.event.model.EventRegistration;
import com.rescue.modules.event.repository.EventRegistrationRepository;
import com.rescue.modules.event.repository.RescueEventRepository;
import com.rescue.modules.volunteer.iterator.VolunteerCollection;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.volunteer.model.VolunteerOptions;
import com.rescue.modules.volunteer.repository.VolunteerRepository;
import com.rescue.modules.volunteer.service.VolunteerCertificateService;
import com.rescue.modules.volunteer.strategy.AvailabilityMatchingStrategy;
import com.rescue.modules.volunteer.strategy.SkillMatchingStrategy;
import com.rescue.modules.volunteer.strategy.VolunteerMatchingStrategy;
import com.rescue.modules.volunteer.view.VolunteerView;
import com.rescue.modules.communication.facade.CommunicationFacade;
import com.rescue.modules.shared.Contact;
import com.rescue.modules.shared.RecipientType;

import javax.swing.JTable;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class VolunteerController {
    private final VolunteerView view;
    private final VolunteerRepository repository;
    private final RescueEventRepository eventRepository;
    private final EventRegistrationRepository registrationRepository;
    private final VolunteerCertificateService certificateService;

    public VolunteerController(VolunteerView view, VolunteerRepository repository,
                               RescueEventRepository eventRepository,
                               EventRegistrationRepository registrationRepository) {
        this.view = view;
        this.repository = repository;
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.certificateService = new VolunteerCertificateService(
                repository, registrationRepository, eventRepository);

        view.getBackButton().addActionListener(e -> view.dispose());
        view.getAddButton().addActionListener(e -> addVolunteer());
        view.getUpdateButton().addActionListener(e -> updateVolunteer());
        view.getDeleteButton().addActionListener(e -> deleteVolunteer());
        view.getClearButton().addActionListener(e -> view.clearVolunteerFields());
        view.getVolunteerTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedVolunteer();
        });

        List<VolunteerMatchingStrategy> strategies = List.of(
                new SkillMatchingStrategy(), new AvailabilityMatchingStrategy());
        view.setMatchingStrategies(strategies);
        view.setMatchOptions(VolunteerOptions.SKILLS);
        view.getStrategyBox().addActionListener(e -> updateMatchOptions());
        view.getMatchButton().addActionListener(e -> findVolunteers());
        view.setVolunteerSearchCriteria();
        view.getSearchButton().addActionListener(e -> searchVolunteers());
        view.getCertificateButton().addActionListener(e -> generateCertificate());
        view.getClearSearchButton().addActionListener(e -> {
            view.getSearchField().setText("");
            view.getSkillFilterBox().setSelectedIndex(0);
            refreshTable();
        });
        refreshTable();
    }

    private void addVolunteer() {
        try {
            Volunteer volunteer = readVolunteer(0);
            repository.save(volunteer);

            // Observer (US-21): the new volunteer gets a welcome message.
            CommunicationFacade.getInstance().personRegistered(
                    new Contact(volunteer.getName(), volunteer.getEmail(), volunteer.getPhone()),
                    RecipientType.VOLUNTEER);
            refreshTable();
            view.clearVolunteerFields();
            view.showMessage("Volunteer added successfully!");
        } catch (IllegalArgumentException ex) {
            view.showMessage(ex.getMessage());
        }
    }

    private void updateVolunteer() {
        try {
            Optional<Integer> selectedId = selectedId(view.getVolunteerTable());
            if (selectedId.isEmpty()) {
                view.showMessage("Select a volunteer from the table to update.");
                return;
            }
            int id = selectedId.get();
            if (repository.findById(id).isEmpty()) {
                view.showMessage("The selected volunteer no longer exists.");
                return;
            }
            repository.save(readVolunteer(id));
            refreshTable();
            view.clearVolunteerFields();
            view.showMessage("Volunteer updated successfully!");
        } catch (IllegalArgumentException ex) {
            view.showMessage(ex.getMessage());
        }
    }

    private Volunteer readVolunteer(int id) {
        String name = view.getNameField().getText().trim();
        String email = view.getEmailField().getText().trim();
        String phone = view.getPhoneField().getText().trim();
        List<String> skills = view.getSkillsList().getSelectedValuesList();
        List<String> availability = view.getAvailabilityList().getSelectedValuesList();
        List<String> certificates = parseList(view.getCertificatesField().getText());

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || skills.isEmpty()
                || availability.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please fill in the volunteer's name, contact, skills, and availability.");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        return new Volunteer(id, name, email, phone, skills, availability, certificates);
    }

    private void deleteVolunteer() {
        Optional<Integer> id = selectedId(view.getVolunteerTable());
        if (id.isEmpty() || repository.findById(id.get()).isEmpty()) {
            view.showMessage("Select a volunteer from the table to delete.");
            return;
        }
        RescueIterator<EventRegistration> registrations =
                RegistrationCollection.from(registrationRepository.findAll()).forVolunteer(id.get());
        if (registrations.hasNext()) {
            view.showMessage("Remove this volunteer's event registrations before deleting the volunteer.");
            return;
        }
        repository.delete(id.get());
        refreshTable();
        view.clearVolunteerFields();
        view.clearMatchResults();
        view.showMessage("Volunteer deleted successfully!");
    }

    private void findVolunteers() {
        VolunteerMatchingStrategy strategy =
                (VolunteerMatchingStrategy) view.getStrategyBox().getSelectedItem();
        String criterion = (String) view.getMatchCriterionBox().getSelectedItem();
        if (strategy == null || criterion == null) {
            view.showMessage("Choose a matching strategy and match option.");
            return;
        }
        view.getMatchTableModel().setRowCount(0);
        VolunteerCollection volunteers = VolunteerCollection.from(repository.findAll());
        RescueIterator<Volunteer> matches = volunteers.filteredIterator(
                volunteer -> strategy.match(List.of(volunteer), criterion).size() == 1);
        while (matches.hasNext()) {
            Volunteer volunteer = matches.next();
            view.getMatchTableModel().addRow(new Object[]{
                    volunteer.getId(), volunteer.getName(),
                    String.join(", ", volunteer.getSkills()),
                    String.join(", ", volunteer.getAvailability()),
                    completedHours(volunteer.getId())
            });
        }
    }

    private void generateCertificate() {
        Optional<Integer> selectedId = selectedId(view.getVolunteerTable());
        if (selectedId.isEmpty()) {
            view.showMessage("Select a volunteer before preparing a service certificate.");
            return;
        }
        try {
            VolunteerCertificateService.CertificateData certificate =
                    certificateService.prepare(selectedId.get());
            StringBuilder message = new StringBuilder("VOLUNTEER SERVICE CERTIFICATE\\n")
                    .append("Volunteer: ").append(certificate.volunteerName()).append("\\n")
                    .append("Email: ").append(certificate.volunteerEmail()).append("\\n")
                    .append("Verified completed hours: ").append(certificate.completedHours()).append("\\n\\n")
                    .append("Completed events:\\n");
            if (certificate.completedEvents().isEmpty()) {
                message.append("No completed event attendance recorded.");
            } else {
                certificate.completedEvents().forEach(event -> message
                        .append("• ").append(event.eventName()).append(" — ")
                        .append(event.eventDate()).append(" — ")
                        .append(event.creditedHours()).append(" hours\\n"));
            }
            view.showMessage(message.toString());
        } catch (IllegalArgumentException ex) {
            view.showMessage(ex.getMessage());
        }
    }

    private void searchVolunteers() {
        String query = view.getSearchField().getText().trim().toLowerCase();
        String selectedSkill = (String) view.getSkillFilterBox().getSelectedItem();
        VolunteerCollection collection = VolunteerCollection.from(repository.findAll());
        RescueIterator<Volunteer> iterator = collection.filteredIterator(volunteer -> {
            boolean textMatches = query.isEmpty()
                    || volunteer.getName().toLowerCase().contains(query)
                    || volunteer.getEmail().toLowerCase().contains(query);
            boolean skillMatches = selectedSkill == null || "All skills".equals(selectedSkill)
                    || volunteer.getSkills().stream()
                    .anyMatch(skill -> skill.equalsIgnoreCase(selectedSkill));
            return textMatches && skillMatches;
        });
        populateVolunteerTable(iterator);
    }

    private void loadSelectedVolunteer() {
        int row = selectedModelRow(view.getVolunteerTable());
        if (row < 0) return;
        int id = Integer.parseInt(view.getTableModel().getValueAt(row, 0).toString());
        repository.findById(id).ifPresent(volunteer -> {
            view.getNameField().setText(volunteer.getName());
            view.getEmailField().setText(volunteer.getEmail());
            view.getPhoneField().setText(volunteer.getPhone());
            view.getSkillsList().clearSelection();
            volunteer.getSkills().forEach(skill -> {
                int index = VolunteerOptions.SKILLS.indexOf(skill);
                if (index >= 0) view.getSkillsList().addSelectionInterval(index, index);
            });
            view.getAvailabilityList().clearSelection();
            volunteer.getAvailability().forEach(availability -> {
                int index = VolunteerOptions.AVAILABILITIES.indexOf(availability);
                if (index >= 0) view.getAvailabilityList().addSelectionInterval(index, index);
            });
            view.getCertificatesField().setText(String.join(", ", volunteer.getCertificates()));
        });
    }

    private void refreshTable() {
        populateVolunteerTable(VolunteerCollection.from(repository.findAll()).iterator());
    }

    private void populateVolunteerTable(RescueIterator<Volunteer> volunteers) {
        view.getTableModel().setRowCount(0);
        while (volunteers.hasNext()) {
            Volunteer volunteer = volunteers.next();
            view.getTableModel().addRow(new Object[]{
                    volunteer.getId(), volunteer.getName(), volunteer.getEmail(),
                    volunteer.getPhone(), String.join(", ", volunteer.getSkills()),
                    String.join(", ", volunteer.getAvailability()),
                    completedHours(volunteer.getId()),
                    String.join(", ", volunteer.getCertificates())
            });
        }
    }

    private double completedHours(int volunteerId) {
        double total = 0.0;
        RescueIterator<EventRegistration> iterator =
                RegistrationCollection.from(registrationRepository.findAll()).forVolunteer(volunteerId);
        while (iterator.hasNext()) {
            EventRegistration registration = iterator.next();
            if ("Completed".equalsIgnoreCase(registration.getStatus())) {
                total += eventRepository.findById(registration.getEventId())
                        .map(event -> event.getHours()).orElse(0.0);
            }
        }
        return total;
    }

    private static Optional<Integer> selectedId(JTable table) {
        int row = selectedModelRow(table);
        if (row < 0) return Optional.empty();
        return Optional.of(Integer.parseInt(table.getModel().getValueAt(row, 0).toString()));
    }

    private static int selectedModelRow(JTable table) {
        int selected = table.getSelectedRow();
        return selected < 0 ? -1 : table.convertRowIndexToModel(selected);
    }

    private static List<String> parseList(String text) {
        return Arrays.stream(text.split(","))
                .map(String::trim).filter(value -> !value.isEmpty())
                .distinct().collect(Collectors.toList());
    }

    private void updateMatchOptions() {
        VolunteerMatchingStrategy strategy =
                (VolunteerMatchingStrategy) view.getStrategyBox().getSelectedItem();
        if (strategy != null) {
            view.setMatchOptions(strategy instanceof SkillMatchingStrategy
                    ? VolunteerOptions.SKILLS : VolunteerOptions.AVAILABILITIES);
        }
    }
}
