package com.rescue.modules.controlpanel.controller;

import com.rescue.modules.adopter.controller.AdopterController;
import com.rescue.modules.adopter.repository.AdopterRepository;
import com.rescue.modules.adopter.view.AdopterView;
import com.rescue.modules.animal.controller.AnimalController;
import com.rescue.modules.animal.repository.AnimalRepository;
import com.rescue.modules.animal.view.AnimalView;
import com.rescue.modules.communication.CommunicationController;
import com.rescue.modules.controlpanel.view.ControlPanelView;
import com.rescue.modules.donation.DonationController;
import com.rescue.modules.donation.DonationRepository;
import com.rescue.modules.donation.DonationView;
import com.rescue.modules.donation.DonorRepository;
import com.rescue.modules.event.controller.EventController;
import com.rescue.modules.event.repository.EventRegistrationRepository;
import com.rescue.modules.event.repository.RescueEventRepository;
import com.rescue.modules.event.view.EventView;
import com.rescue.modules.user.controller.UserManagementController;
import com.rescue.modules.user.repository.UserRepository;
import com.rescue.modules.user.view.UserManagementView;
import com.rescue.modules.volunteer.controller.VolunteerController;
import com.rescue.modules.volunteer.repository.VolunteerRepository;
import com.rescue.modules.volunteer.view.VolunteerView;

import com.rescue.modules.communication.CommunicationModule;


public class ControlPanelController {
    private ControlPanelView view;

    public ControlPanelController(ControlPanelView view) {
        this.view = view;
        initController();
    }

    private void initController() {

        view.getAnimalBtn().addActionListener(e -> openAnimalModule());
        view.getAdopterBtn().addActionListener(e -> openAdopterModule());
        view.getDonationBtn().addActionListener(e -> openDonationModule());
        view.getVolunteerBtn().addActionListener(e -> openVolunteerModule());
        view.getEventBtn().addActionListener(e -> openEventModule());
        view.getUserMgmtBtn().addActionListener(e -> openUserModule());
        view.getCommsBtn().addActionListener(e -> openCommunicationModule());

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
        UserManagementView userView = new UserManagementView();
        new UserManagementController(userView, new UserRepository());
        userView.setVisible(true);
    }

    private void openCommunicationModule() {
        CommunicationModule module = CommunicationModule.getInstance();
        CommunicationController commsController = module.createController();
        commsController.getView().setVisible(true);
    }
}
