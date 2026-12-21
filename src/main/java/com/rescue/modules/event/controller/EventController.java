package com.rescue.modules.event.controller;

import com.rescue.core.iterator.RescueIterator;
import com.rescue.modules.communication.facade.CommunicationFacade;
import com.rescue.modules.event.iterator.RegistrationCollection;
import com.rescue.modules.event.model.EventRegistration;
import com.rescue.modules.event.model.RescueEvent;
import com.rescue.modules.event.repository.EventRegistrationRepository;
import com.rescue.modules.event.repository.RescueEventRepository;
import com.rescue.modules.event.service.EventOperations;
import com.rescue.modules.event.service.EventTicketService;
import com.rescue.modules.event.view.EventView;
import com.rescue.modules.shared.Contact;
import com.rescue.modules.shared.Recipient;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.volunteer.repository.VolunteerRepository;

import javax.swing.JTable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EventController {
    private final EventView view;
    private final RescueEventRepository eventRepository;
    private final VolunteerRepository volunteerRepository;
    private final EventRegistrationRepository registrationRepository;
    private final EventOperations operations;
    private final EventTicketService ticketService;

    public EventController(EventView view, RescueEventRepository eventRepository,
                           VolunteerRepository volunteerRepository,
                           EventRegistrationRepository registrationRepository) {
        this.view = view;
        this.eventRepository = eventRepository;
        this.volunteerRepository = volunteerRepository;
        this.registrationRepository = registrationRepository;
        this.operations = new EventOperations(eventRepository, registrationRepository,
                volunteerRepository, CommunicationFacade.getInstance());
        this.ticketService = new EventTicketService(registrationRepository, eventRepository, volunteerRepository);

        view.getBackButton().addActionListener(e -> view.dispose());
        view.getAddButton().addActionListener(e -> addEvent());
        view.getUpdateButton().addActionListener(e -> updateEvent());
        view.getDeleteButton().addActionListener(e -> deleteEvent());
        view.getClearButton().addActionListener(e -> view.clearEventFields());
        view.getEventTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedEvent();
        });
        view.getAddRegistrationButton().addActionListener(e -> saveRegistration(false));
        view.getUpdateRegistrationButton().addActionListener(e -> saveRegistration(true));
        view.getDeleteRegistrationButton().addActionListener(e -> deleteRegistration());
        view.getClearRegistrationButton().addActionListener(e -> view.clearRegistrationFields());
        view.getRegistrationTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedRegistration();
        });
        view.getAttendanceButton().addActionListener(e -> recordAttendance());
        view.getReminderButton().addActionListener(e -> sendReminder());
        view.getIssueTicketButton().addActionListener(e -> issueTicket());
        view.getRegistrationSearchButton().addActionListener(e -> searchRegistrations());
        view.getClearRegistrationSearchButton().addActionListener(e -> {
            view.getRegistrationSearchField().setText("");
            view.getRegistrationStatusFilter().setSelectedIndex(0);
            refreshTables();
        });
        refreshTables();
    }

    private void addEvent() {
        try {
            RescueEvent event = readEvent(0);
            eventRepository.save(event);

            // Observer (US-21): a new event goes on the dashboard.
            CommunicationFacade.getInstance().eventUpdated(event.getId(), event.getName(),
                    "New event on " + event.getDate() + " at " + event.getLocation() + ".", null);

            refreshTables();
            view.clearEventFields();
            view.showMessage("Event added successfully!");
        } catch (IllegalArgumentException ex) {
            view.showMessage(ex.getMessage());
        }
    }

    private void updateEvent() {
        try {
            Optional<Integer> selectedId = selectedId(view.getEventTable());
            if (selectedId.isEmpty()) {
                view.showMessage("Select an event from the table to update.");
                return;
            }
            int id = selectedId.get();
            if (eventRepository.findById(id).isEmpty()) {
                view.showMessage("The selected event no longer exists.");
                return;
            }
            RescueEvent updated = readEvent(id);
            eventRepository.save(updated);
            List<Recipient> participants = operations.recipientsFor(id,
                    List.of("Registered", "Confirmed", "Completed"));

            // Observer (US-21): everyone registered for the event is told about the change.
            CommunicationFacade.getInstance().eventUpdated(id, updated.getName(),
                    "Updated: " + updated.getDate() + " at " + updated.getLocation(), participants);
            refreshTables();
            view.clearEventFields();
            view.showMessage("Event updated successfully!");
        } catch (IllegalArgumentException ex) {
            view.showMessage(ex.getMessage());
        }
    }

    private RescueEvent readEvent(int id) {
        String name = view.getNameField().getText().trim();
        String type = (String) view.getTypeBox().getSelectedItem();
        String dateText = view.getDateField().getText().trim();
        String location = view.getLocationField().getText().trim();
        List<String> skills = view.getSkillsList().getSelectedValuesList();
        String description = view.getDescriptionField().getText().trim();
        String hoursText = view.getHoursField().getText().trim();
        if (name.isEmpty() || type == null || dateText.isEmpty()
                || location.isEmpty() || description.isEmpty() || hoursText.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please fill in the event name, type, date, location, description, and hours.");
        }
        try {
            double hours = Double.parseDouble(hoursText);
            if (!Double.isFinite(hours) || hours <= 0) {
                throw new IllegalArgumentException("Event hours must be greater than zero.");
            }
            return new RescueEvent(id, name, type, LocalDate.parse(dateText),
                    location, skills, description, hours);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Enter a numeric value for event hours.");
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Enter the event date in YYYY-MM-DD format.");
        }
    }

    private void deleteEvent() {
        Optional<Integer> id = selectedId(view.getEventTable());
        if (id.isEmpty() || eventRepository.findById(id.get()).isEmpty()) {
            view.showMessage("Select an event from the table to delete.");
            return;
        }
        RescueIterator<EventRegistration> registrations =
                RegistrationCollection.from(registrationRepository.findAll()).forEvent(id.get());
        if (registrations.hasNext()) {
            view.showMessage("Remove this event's volunteer registrations before deleting the event.");
            return;
        }
        RescueEvent removed = eventRepository.findById(id.get()).get();
        eventRepository.delete(id.get());

        // Observer (US-21): the cancelled event goes on the dashboard.
        CommunicationFacade.getInstance().eventUpdated(removed.getId(), removed.getName(),
                "Cancelled.", null);
        refreshTables();
        view.clearEventFields();
        view.showMessage("Event deleted successfully!");
    }

    private void saveRegistration(boolean update) {
        try {
            String idText = view.getRegistrationIdField().getText().trim();
            if (update && idText.isEmpty()) {
                view.showMessage("Select an existing registration to update.");
                return;
            }
            if (!update && !idText.isEmpty()) {
                view.showMessage("Leave Registration ID blank when adding a new registration.");
                return;
            }
            int id = idText.isEmpty() ? 0 : parseId(idText);
            if (update && registrationRepository.findById(id).isEmpty()) {
                view.showMessage("Select an existing registration or enter a valid ID.");
                return;
            }
            RescueEvent event = (RescueEvent) view.getEventBox().getSelectedItem();
            Volunteer volunteer = (Volunteer) view.getVolunteerBox().getSelectedItem();
            String status = (String) view.getStatusBox().getSelectedItem();
            if (event == null || volunteer == null || status == null) {
                view.showMessage("Create at least one event and one volunteer before registering.");
                return;
            }
            boolean duplicate = registrationRepository.findAll().stream()
                    .anyMatch(registration -> registration.getId() != id
                            && registration.getEventId() == event.getId()
                            && registration.getVolunteerId() == volunteer.getId());
            if (duplicate) {
                view.showMessage("This volunteer is already registered for the selected event.");
                return;
            }
            LocalDateTime registeredAt = registrationRepository.findById(id)
                    .map(EventRegistration::getRegisteredAt).orElseGet(LocalDateTime::now);
            registrationRepository.save(new EventRegistration(
                    id, event.getId(), volunteer.getId(), status, registeredAt));

            // Observer (US-21): the volunteer gets a message about the registration.
            String change;
            if (update) {
                change = "your registration status is now " + status + ".";
            } else {
                change = "you are registered for " + event.getDate() + " at " + event.getLocation()
                        + " (status: " + status + ").";
            }
            CommunicationFacade.getInstance().eventUpdated(event.getId(), event.getName(), change,
                    oneVolunteer(volunteer));
            refreshTables();
            view.clearRegistrationFields();
            view.showMessage(update ? "Registration updated successfully!"
                    : "Volunteer registered successfully!");
        } catch (IllegalArgumentException ex) {
            view.showMessage(ex.getMessage());
        }
    }

    private void deleteRegistration() {
        Optional<Integer> id = selectedOrEnteredId(
                view.getRegistrationTable(), view.getRegistrationIdField().getText());
        if (id.isEmpty() || registrationRepository.findById(id.get()).isEmpty()) {
            view.showMessage("Select an existing registration to delete.");
            return;
        }
        EventRegistration removed = registrationRepository.findById(id.get()).get();
        registrationRepository.delete(id.get());

        // Observer (US-21): the volunteer is told the registration was cancelled.
        Optional<RescueEvent> event = eventRepository.findById(removed.getEventId());
        Optional<Volunteer> volunteer = volunteerRepository.findById(removed.getVolunteerId());
        if (event.isPresent() && volunteer.isPresent()) {
            CommunicationFacade.getInstance().eventUpdated(event.get().getId(), event.get().getName(),
                    "your registration was cancelled.", oneVolunteer(volunteer.get()));
        }
        refreshTables();
        view.clearRegistrationFields();
        view.showMessage("Registration deleted successfully!");
    }

    // A list with one volunteer, as a Recipient the Communication part can message.
    private List<Recipient> oneVolunteer(Volunteer volunteer) {
        List<Recipient> list = new ArrayList<>();
        list.add(new Contact(volunteer.getName(), volunteer.getEmail(), volunteer.getPhone()));
        return list;
    }

    private void recordAttendance() {
        Optional<Integer> id = selectedId(view.getRegistrationTable());
        if (id.isEmpty()) {
            view.showMessage("Select a registration to record attendance.");
            return;
        }
        try {
            operations.recordAttendance(id.get());
            refreshTables();
            view.showMessage("Attendance recorded. The volunteer's completed hours have been updated.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            view.showMessage(ex.getMessage());
        }
    }

    private void sendReminder() {
        Optional<Integer> id = selectedId(view.getEventTable());
        if (id.isEmpty()) {
            view.showMessage("Select an event before sending a reminder.");
            return;
        }
        try {
            int recipients = operations.sendEventReminder(id.get());
            view.showMessage("Reminder processed for " + recipients + " registered/confirmed volunteer(s).");
        } catch (IllegalArgumentException ex) {
            view.showMessage(ex.getMessage());
        }
    }

    private void issueTicket() {
        Optional<Integer> id = selectedId(view.getRegistrationTable());
        if (id.isEmpty()) {
            view.showMessage("Select a volunteer registration before issuing a ticket.");
            return;
        }
        try {
            EventTicketService.EventTicket ticket = ticketService.issue(id.get());
            view.showMessage("EVENT TICKET\\n"
                    + "Ticket code: " + ticket.ticketCode() + "\\n"
                    + "Event: " + ticket.eventName() + "\\n"
                    + "Date: " + ticket.eventDate() + "\\n"
                    + "Location: " + ticket.location() + "\\n"
                    + "Volunteer: " + ticket.volunteerName() + "\\n"
                    + "Registration status: " + ticket.registrationStatus());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            view.showMessage(ex.getMessage());
        }
    }

    private void searchRegistrations() {
        String query = view.getRegistrationSearchField().getText().trim().toLowerCase();
        String selectedStatus = (String) view.getRegistrationStatusFilter().getSelectedItem();
        RescueIterator<EventRegistration> iterator =
                RegistrationCollection.from(registrationRepository.findAll())
                        .filteredIterator(registration -> {
                            boolean statusMatches = selectedStatus == null || "All statuses".equals(selectedStatus)
                                    || registration.getStatus().equalsIgnoreCase(selectedStatus);
                            boolean textMatches = query.isEmpty()
                                    || eventRepository.findById(registration.getEventId())
                                    .map(event -> event.getName().toLowerCase().contains(query)).orElse(false)
                                    || volunteerRepository.findById(registration.getVolunteerId())
                                    .map(volunteer -> volunteer.getName().toLowerCase().contains(query)).orElse(false);
                            return statusMatches && textMatches;
                        });
        populateRegistrationTable(iterator);
    }

    private void loadSelectedEvent() {
        int row = selectedModelRow(view.getEventTable());
        if (row < 0) return;
        int id = Integer.parseInt(view.getTableModel().getValueAt(row, 0).toString());
        eventRepository.findById(id).ifPresent(event -> {
            view.getNameField().setText(event.getName());
            view.getTypeBox().setSelectedItem(event.getType());
            view.getDateField().setText(event.getDate().toString());
            view.getLocationField().setText(event.getLocation());
            view.getSkillsList().clearSelection();
            event.getRequiredSkills().forEach(skill -> {
                int index = com.rescue.modules.volunteer.model.VolunteerOptions.SKILLS.indexOf(skill);
                if (index >= 0) view.getSkillsList().addSelectionInterval(index, index);
            });
            view.getDescriptionField().setText(event.getDescription());
            view.getHoursField().setText(String.valueOf(event.getHours()));
        });
    }

    private void loadSelectedRegistration() {
        int row = selectedModelRow(view.getRegistrationTable());
        if (row < 0) return;
        int id = Integer.parseInt(view.getRegistrationTableModel().getValueAt(row, 0).toString());
        registrationRepository.findById(id).ifPresent(registration -> {
            view.getRegistrationIdField().setText(String.valueOf(registration.getId()));
            selectEvent(registration.getEventId());
            for (int i = 0; i < view.getVolunteerBox().getItemCount(); i++) {
                if (view.getVolunteerBox().getItemAt(i).getId() == registration.getVolunteerId()) {
                    view.getVolunteerBox().setSelectedIndex(i);
                    break;
                }
            }
            view.getStatusBox().setSelectedItem(registration.getStatus());
        });
    }

    private void selectEvent(int eventId) {
        for (int i = 0; i < view.getEventBox().getItemCount(); i++) {
            if (view.getEventBox().getItemAt(i).getId() == eventId) {
                view.getEventBox().setSelectedIndex(i);
                break;
            }
        }
    }

    private void refreshTables() {
        view.getTableModel().setRowCount(0);
        eventRepository.findAll().forEach(event -> view.getTableModel().addRow(new Object[]{
                event.getId(), event.getName(), event.getType(), event.getDate(),
                event.getLocation(), String.join(", ", event.getRequiredSkills()),
                event.getDescription(), event.getHours()
        }));
        view.setRegistrationOptions(eventRepository.findAll(), volunteerRepository.findAll());
        populateRegistrationTable(RegistrationCollection.from(registrationRepository.findAll()).iterator());
    }

    private void populateRegistrationTable(RescueIterator<EventRegistration> iterator) {
        view.getRegistrationTableModel().setRowCount(0);
        while (iterator.hasNext()) {
            EventRegistration registration = iterator.next();
            String eventName = eventRepository.findById(registration.getEventId())
                    .map(RescueEvent::getName).orElse("Missing event");
            String volunteerName = volunteerRepository.findById(registration.getVolunteerId())
                    .map(Volunteer::getName).orElse("Missing volunteer");
            view.getRegistrationTableModel().addRow(new Object[]{registration.getId(),
                    eventName, volunteerName, registration.getStatus(), registration.getRegisteredAt()});
        }
    }

    private static Optional<Integer> selectedId(JTable table) {
        int row = selectedModelRow(table);
        if (row < 0) return Optional.empty();
        return Optional.of(Integer.parseInt(table.getModel().getValueAt(row, 0).toString()));
    }

    private static Optional<Integer> selectedOrEnteredId(JTable table, String text) {
        if (!text.isBlank()) {
            try { return Optional.of(parseId(text)); }
            catch (IllegalArgumentException ex) { return Optional.empty(); }
        }
        int row = selectedModelRow(table);
        if (row < 0) return Optional.empty();
        return Optional.of(Integer.parseInt(table.getModel().getValueAt(row, 0).toString()));
    }

    private static int selectedModelRow(JTable table) {
        int selected = table.getSelectedRow();
        return selected < 0 ? -1 : table.convertRowIndexToModel(selected);
    }

    private static int parseId(String text) {
        try {
            int id = Integer.parseInt(text.trim());
            if (id <= 0) throw new IllegalArgumentException("ID must be positive.");
            return id;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Enter a valid ID.");
        }
    }
}
