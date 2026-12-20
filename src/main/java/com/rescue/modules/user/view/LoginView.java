package com.rescue.modules.user.view;

import javax.swing.*;
import java.awt.*;

import static com.rescue.modules.shared.RescueTheme.*;

public class LoginView extends JFrame {
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JButton loginBtn = new RoundedButton("Sign In");
    private final JLabel errorLabel = new JLabel(" ");

    public LoginView() {
        setTitle("Animal Rescue | Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(LIGHT_GREEN);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(28, 34, 24, 34));

        mainPanel.add(header("Sign In"), BorderLayout.NORTH);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SECTION_BORDER),
                BorderFactory.createEmptyBorder(26, 28, 26, 28)
        ));

        styleField(usernameField);
        styleField(passwordField);
        usernameField.setPreferredSize(new Dimension(280, 36));
        passwordField.setPreferredSize(new Dimension(280, 36));
        loginBtn.setPreferredSize(new Dimension(140, 38));

        JLabel userLbl = new JLabel("Username");
        userLbl.setFont(LABEL);
        userLbl.setForeground(TEXT);

        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(LABEL);
        passLbl.setForeground(TEXT);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 0, 6, 16);
        gc.anchor = GridBagConstraints.WEST;

        // Row 0: Username
        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 0;
        gc.fill = GridBagConstraints.NONE;
        card.add(userLbl, gc);

        gc.gridx = 1;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 0, 6, 0);
        card.add(usernameField, gc);

        // Row 1: Password
        gc.gridx = 0;
        gc.gridy = 1;
        gc.weightx = 0;
        gc.fill = GridBagConstraints.NONE;
        gc.insets = new Insets(10, 0, 6, 16);
        card.add(passLbl, gc);

        gc.gridx = 1;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(10, 0, 6, 0);
        card.add(passwordField, gc);

        // Row 2: Error message
        errorLabel.setForeground(new Color(180, 40, 40));
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        gc.gridx = 0;
        gc.gridy = 2;
        gc.gridwidth = 2;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(10, 0, 4, 0);
        card.add(errorLabel, gc);

        // Row 3: Sign In button
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnPanel.setBackground(WHITE);
        btnPanel.add(loginBtn);

        gc.gridx = 0;
        gc.gridy = 3;
        gc.gridwidth = 2;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(12, 0, 0, 0);
        card.add(btnPanel, gc);

        mainPanel.add(card, BorderLayout.CENTER);

        JLabel hintLabel = new JLabel(
                "<html><center>Demo accounts:<br>admin / admin123 &nbsp;|&nbsp; volunteer1 / pass123 &nbsp;|&nbsp; donor_sarah / pass123</center></html>",
                SwingConstants.CENTER
        );
        hintLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hintLabel.setForeground(TEXT);
        mainPanel.add(hintLabel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(loginBtn);
        setContentPane(mainPanel);

        pack();
        setMinimumSize(new Dimension(520, 420));
        setSize(540, 430);
        setLocationRelativeTo(null);
    }

    public String getUsername() { return usernameField.getText().trim(); }
    public String getPassword() { return new String(passwordField.getPassword()); }
    public JButton getLoginBtn() { return loginBtn; }

    public void showError(String message) {
        errorLabel.setText(message);
    }

    public void clearPassword() {
        passwordField.setText("");
    }
}