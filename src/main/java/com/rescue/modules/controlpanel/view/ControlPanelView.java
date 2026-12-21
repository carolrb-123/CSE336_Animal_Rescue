package com.rescue.modules.controlpanel.view;

import javax.swing.*;
import java.awt.*;

import static com.rescue.modules.shared.RescueTheme.*;

public class ControlPanelView extends JFrame {
    private final JLabel sessionLabel = new JLabel("Signed in as: -");
    private final JButton logoutBtn = new JButton("Sign Out");

    private final JButton animalBtn = new RoundedButton("Animal Management");
    private final JButton adopterBtn = new RoundedButton("Adopter Management");
    private final JButton adoptionBtn = new RoundedButton("Adoptions");
    private final JButton donationBtn = new RoundedButton("Donation Management");
    private final JButton volunteerBtn = new RoundedButton("Volunteer Management");
    private final JButton eventBtn = new RoundedButton("Event Management");
    private final JButton commsBtn = new RoundedButton("Communication Center");
    private final JButton userMgmtBtn = new RoundedButton("User Management (Admin)");
    private final JButton lookupBtn = new RoundedButton("Lookup Tables");
    private final JButton auditLogBtn = new RoundedButton("Audit Log (Admin)");
    private final JButton settingsBtn = new RoundedButton("System Settings (Admin)");

    public ControlPanelView() {
        setTitle("Animal Rescue | Control Panel");
        setSize(520, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 18));
        mainPanel.setBackground(LIGHT_GREEN);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        JPanel headerPanel = new JPanel(new BorderLayout(0, 6));
        headerPanel.setBackground(LIGHT_GREEN);
        headerPanel.add(header("Animal Rescue Control Panel"), BorderLayout.NORTH);

        JPanel sessionBar = new JPanel(new BorderLayout());
        sessionBar.setBackground(LIGHT_GREEN);
        sessionLabel.setFont(LABEL);
        sessionLabel.setForeground(DARK_GREEN);
        logoutBtn.setFont(FIELD);
        sessionBar.add(sessionLabel, BorderLayout.WEST);
        sessionBar.add(logoutBtn, BorderLayout.EAST);
        headerPanel.add(sessionBar, BorderLayout.SOUTH);

        JPanel buttonGrid = new JPanel(new GridLayout(11, 1, 10, 10));
        buttonGrid.setBackground(WHITE);
        buttonGrid.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        buttonGrid.add(animalBtn);
        buttonGrid.add(adopterBtn);
        buttonGrid.add(adoptionBtn);
        buttonGrid.add(donationBtn);
        buttonGrid.add(volunteerBtn);
        buttonGrid.add(eventBtn);
        buttonGrid.add(commsBtn);
        buttonGrid.add(userMgmtBtn);
        buttonGrid.add(lookupBtn);
        buttonGrid.add(auditLogBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(buttonGrid, BorderLayout.CENTER);
        setContentPane(mainPanel);
        buttonGrid.add(settingsBtn);
    }

    public void setSessionInfo(String username, String role) {
        sessionLabel.setText("Signed in as: " + username + " (" + role + ")");
    }

    public JButton getAnimalBtn() { return animalBtn; }
    public JButton getAdopterBtn() { return adopterBtn; }
    public JButton getAdoptionBtn() { return adoptionBtn; }
    public JButton getDonationBtn() { return donationBtn; }
    public JButton getVolunteerBtn() { return volunteerBtn; }
    public JButton getEventBtn() { return eventBtn; }
    public JButton getCommsBtn() { return commsBtn; }
    public JButton getUserMgmtBtn() { return userMgmtBtn; }
    public JButton getLookupBtn() { return lookupBtn; }
    public JButton getAuditLogBtn() { return auditLogBtn; }
    public JButton getLogoutBtn() { return logoutBtn; }
    public JButton getSettingsBtn() { return settingsBtn; }
}