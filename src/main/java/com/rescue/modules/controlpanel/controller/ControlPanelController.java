package com.rescue.modules.controlpanel.controller;

import com.rescue.core.proxy.AuditLoggingRepository;
import com.rescue.core.repository.Repository;
import com.rescue.core.singleton.UserSession;
import com.rescue.modules.adopter.controller.AdopterController;
import com.rescue.modules.adopter.repository.AdopterRepository;
import com.rescue.modules.adopter.view.AdopterView;
import com.rescue.modules.adoption.controller.AdoptionCheckoutController;
import com.rescue.modules.adoption.view.AdoptionView;
import com.rescue.modules.animal.controller.AnimalController;
import com.rescue.modules.animal.repository.AnimalRepository;
import com.rescue.modules.animal.view.AnimalView;
import com.rescue.modules.controlpanel.view.ControlPanelView;
import com.rescue.modules.donation.DonationController;
import com.rescue.modules.donation.DonationRepository;
import com.rescue.modules.donation.DonationView;
import com.rescue.modules.donation.DonorRepository;
import com.rescue.modules.event.controller.EventController;
import com.rescue.modules.event.repository.EventRegistrationRepository;
import com.rescue.modules.event.repository.RescueEventRepository;
import com.rescue.modules.event.view.EventView;
import com.rescue.modules.user.controller.AuditLogController;
import com.rescue.modules.user.controller.LookupTableController;
import com.rescue.modules.user.controller.UserManagementController;
import com.rescue.modules.user.model.LookupItem;
import com.rescue.modules.user.model.Role;
import com.rescue.modules.user.model.User;
import com.rescue.modules.user.repository.LookupItemRepository;
import com.rescue.modules.user.repository.UserRepository;
import com.rescue.modules.user.view.AuditLogView;
import com.rescue.modules.user.view.LookupTableView;
import com.rescue.modules.user.view.UserManagementView;
import com.rescue.modules.volunteer.controller.VolunteerController;
import com.rescue.modules.volunteer.repository.VolunteerRepository;
import com.rescue.modules.volunteer.view.VolunteerView;
import com.rescue.modules.user.controller.SystemSettingsController;
import com.rescue.modules.user.view.SystemSettingsView;

import com.rescue.modules.communication.facade.CommunicationFacade;


public class ControlPanelController {
    private final ControlPanelView view;
    private final Runnable onLogout;

    public ControlPanelController(ControlPanelView view) {
        this(view, () -> {});
    }

    public ControlPanelController(ControlPanelView view, Runnable onLogout) {
        this.view = view;
        this.onLogout = onLogout;
        applyRolePermissions();
        initController();
    }

    private void applyRolePermissions() {
        UserSession session = UserSession.getInstance();
        Role role = session.getCurrentRole();
        String roleName = (role != null) ? role.getDisplayName() : "Guest";
        view.setSessionInfo(session.getCurrentUsername(), roleName);

        boolean isAdmin = (role == Role.ADMIN);
        boolean isVolunteer = (role == Role.VOLUNTEER);
        boolean isDonor = (role == Role.DONOR);

        view.getAnimalBtn().setEnabled(isAdmin || isVolunteer || isDonor);
        view.getAdopterBtn().setEnabled(isAdmin || isVolunteer);
        view.getAdoptionBtn().setEnabled(isAdmin || isVolunteer);
        view.getDonationBtn().setEnabled(isAdmin || isDonor);
        view.getVolunteerBtn().setEnabled(isAdmin || isVolunteer);
        view.getEventBtn().setEnabled(isAdmin || isVolunteer || isDonor);
        view.getCommsBtn().setEnabled(isAdmin || isVolunteer);
        view.getUserMgmtBtn().setEnabled(isAdmin);
        view.getLookupBtn().setEnabled(isAdmin || isVolunteer);
        view.getAuditLogBtn().setEnabled(isAdmin);
        view.getSettingsBtn().setEnabled(isAdmin);
    }

    private void initController() {
        view.getAnimalBtn().addActionListener(e -> openAnimalModule());
        view.getAdopterBtn().addActionListener(e -> openAdopterModule());
        view.getAdoptionBtn().addActionListener(e -> openAdoptionModule());
        view.getDonationBtn().addActionListener(e -> openDonationModule());
        view.getVolunteerBtn().addActionListener(e -> openVolunteerModule());
        view.getEventBtn().addActionListener(e -> openEventModule());
        view.getCommsBtn().addActionListener(e -> openCommunicationModule());
        view.getUserMgmtBtn().addActionListener(e -> openUserModule());
        view.getLookupBtn().addActionListener(e -> openLookupModule());
        view.getAuditLogBtn().addActionListener(e -> openAuditLogModule());
        view.getLogoutBtn().addActionListener(e -> handleLogout());
        view.getSettingsBtn().addActionListener(e -> openSettingsModule());
    }

    private void handleLogout() {
        UserSession.getInstance().logout();
        view.dispose();
        onLogout.run();
    }

    private void openAnimalModule() {
        AnimalView animalView = new AnimalView();
        new AnimalController(animalView, new AnimalRepository());
        animalView.setVisible(true);
    }

    private void openAdopterModule() {
        AdopterView adopterView = new AdopterView();
        new AdopterController(adopterView, new AdopterRepository());
        adopterView.setVisible(true);
    }

    private void openAdoptionModule() {
        AdoptionCheckoutController controller = new AdoptionCheckoutController(new AdoptionView());
        controller.getView().setVisible(true);
    }

    private void openDonationModule() {
        DonationView donationView = new DonationView();
        new DonationController(donationView, new DonationRepository(), new DonorRepository());
        donationView.setVisible(true);
    }

    private void openVolunteerModule() {
        VolunteerView volunteerView = new VolunteerView();
        new VolunteerController(volunteerView, new VolunteerRepository(),
                new RescueEventRepository(), new EventRegistrationRepository());
        volunteerView.setVisible(true);
    }

    private void openEventModule() {
        EventView eventView = new EventView();
        new EventController(
                eventView,
                new RescueEventRepository(),
                new VolunteerRepository(),
                new EventRegistrationRepository());
        eventView.setVisible(true);
    }

    private void openUserModule() {
        Repository<User> securedUserRepo =
                AuditLoggingRepository.wrapSecured(new UserRepository(), "users");
        UserManagementView userView = new UserManagementView();
        new UserManagementController(userView, securedUserRepo);
        userView.setVisible(true);
    }

    private void openLookupModule() {
        Repository<LookupItem> securedLookupRepo =
                AuditLoggingRepository.wrapSecured(new LookupItemRepository(), "lookups");
        LookupTableView lookupView = new LookupTableView();
        new LookupTableController(lookupView, securedLookupRepo);
        lookupView.setVisible(true);
    }

    private void openAuditLogModule() {
        AuditLogView auditLogView = new AuditLogView();
        new AuditLogController(auditLogView);
        if (UserSession.getInstance().hasRole(Role.ADMIN)) {
            auditLogView.setVisible(true);
        }
    }

    private void openCommunicationModule() {
        CommunicationFacade.getInstance().openScreen();
    }

    private void openSettingsModule() {
        SystemSettingsView settingsView = new SystemSettingsView();
        new SystemSettingsController(settingsView);
        if (UserSession.getInstance().hasRole(Role.ADMIN)) {
            settingsView.setVisible(true);
        }
    }
}