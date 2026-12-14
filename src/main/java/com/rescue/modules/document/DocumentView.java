package com.rescue.modules.document;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;

import static com.rescue.modules.shared.RescueTheme.*;

// The Documents screen: choose a document, type a number or email, press Generate.
// It only shows things; the DocumentController decides what to do.
public class DocumentView extends JFrame {

    public static final String RECEIPT = "Donation receipt";
    public static final String TAX = "Donation tax document";
    public static final String CERTIFICATE = "Volunteer certificate";

    private final JComboBox<String> documentBox = new JComboBox<>(new String[]{RECEIPT, TAX, CERTIFICATE});
    private final JLabel inputLabel = new JLabel("Donation ID");
    private final JTextField inputField = new JTextField(20);
    private final JButton generateButton = new RoundedButton("Generate");
    private final JButton backBtn = new JButton("Back");
    private final JTextArea documentArea = new JTextArea(22, 62);

    public DocumentView() {
        setTitle("Animal Rescue | Documents");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(LIGHT_GREEN);
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(LIGHT_GREEN);
        headerPanel.add(header("Documents"), BorderLayout.CENTER);
        backBtn.setFont(FIELD);
        headerPanel.add(backBtn, BorderLayout.EAST);

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setBackground(WHITE);
        form.setBorder(new EmptyBorder(22, 22, 22, 22));
        styleCombo(documentBox);
        styleField(inputField);
        inputField.setPreferredSize(new Dimension(250, 38));
        generateButton.setPreferredSize(new Dimension(160, 42));
        addField(form, "Document", documentBox, 0);
        addField(form, "Look up by", inputLabel, 1);
        addField(form, "", inputField, 2);
        addField(form, "", generateButton, 3);
        inputLabel.setFont(LABEL);
        inputLabel.setForeground(GREEN);

        documentArea.setEditable(false);
        documentArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        documentArea.setForeground(TEXT);
        JScrollPane scroll = new JScrollPane(documentArea);
        scroll.setBorder(BorderFactory.createLineBorder(SECTION_BORDER));

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setBackground(LIGHT_GREEN);
        center.add(form, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(center, BorderLayout.CENTER);
        setContentPane(mainPanel);
        pack();
        setLocationRelativeTo(null);
    }

    public String getDocumentType() {
        return (String) documentBox.getSelectedItem();
    }

    public String getInput() {
        return inputField.getText().trim();
    }

    public void setInputLabel(String text) {
        inputLabel.setText(text);
    }

    public void clearInput() {
        inputField.setText("");
    }

    public void showDocument(String text) {
        documentArea.setText(text);
        documentArea.setCaretPosition(0);
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public void addGenerateListener(ActionListener listener) {
        generateButton.addActionListener(listener);
    }

    public void addDocumentTypeListener(ActionListener listener) {
        documentBox.addActionListener(listener);
    }

    public JButton getBackBtn() {
        return backBtn;
    }
}
