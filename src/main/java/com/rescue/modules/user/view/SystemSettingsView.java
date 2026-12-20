package com.rescue.modules.user.view;

import javax.swing.*;
import java.awt.*;

import static com.rescue.modules.shared.RescueTheme.*;

public class SystemSettingsView extends JFrame {
    private final JButton backBtn = new JButton("Back to Menu");
    private final JTextField orgNameField = new JTextField(22);
    private final JTextField contactEmailField = new JTextField(22);
    private final JButton saveBtn = new RoundedButton("Save Settings");
    private final JLabel statusLabel = new JLabel(" ");

    public SystemSettingsView() {
        setTitle("Animal Rescue | System Settings");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 18));
        mainPanel.setBackground(LIGHT_GREEN);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LIGHT_GREEN);
        header.add(header("System Settings"), BorderLayout.CENTER);
        backBtn.setFont(FIELD);
        header.add(backBtn, BorderLayout.EAST);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SECTION_BORDER),
                BorderFactory.createEmptyBorder(24, 26, 24, 26)
        ));

        styleField(orgNameField);
        styleField(contactEmailField);
        orgNameField.setPreferredSize(new Dimension(280, 34));
        contactEmailField.setPreferredSize(new Dimension(280, 34));

        addField(card, "Organization Name", orgNameField, 0);
        addField(card, "Contact Email", contactEmailField, 1);

        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(DARK_GREEN);
        GridBagConstraints sc = new GridBagConstraints();
        sc.gridx = 0;
        sc.gridy = 2;
        sc.gridwidth = 2;
        sc.anchor = GridBagConstraints.WEST;
        sc.insets = new Insets(10, 0, 0, 0);
        card.add(statusLabel, sc);

        GridBagConstraints bc = new GridBagConstraints();
        bc.gridx = 0;
        bc.gridy = 3;
        bc.gridwidth = 2;
        bc.anchor = GridBagConstraints.WEST;
        bc.insets = new Insets(16, 0, 0, 0);
        card.add(saveBtn, bc);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(card, BorderLayout.CENTER);
        setContentPane(mainPanel);

        pack();
        setMinimumSize(new Dimension(560, 360));
        setLocationRelativeTo(null);
    }

    public String getOrgName() { return orgNameField.getText().trim(); }
    public String getContactEmail() { return contactEmailField.getText().trim(); }

    public void setFields(String orgName, String contactEmail) {
        orgNameField.setText(orgName);
        contactEmailField.setText(contactEmail);
    }

    public void showStatus(String message) {
        statusLabel.setText(message);
    }

    public JButton getSaveBtn() { return saveBtn; }
    public JButton getBackBtn() { return backBtn; }
}