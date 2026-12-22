package com.rescue.modules.donation;

import com.rescue.modules.donation.factory.DonationType;
import com.rescue.modules.donation.model.Donor;
import com.rescue.modules.payment.model.PaymentMethod;
import com.rescue.modules.shared.RescueTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.List;

import static com.rescue.modules.shared.RescueTheme.*;

public class DonationView extends JFrame {
    private static final long serialVersionUID = 1L;

    private final JButton backBtn = new JButton("Back to Menu");

    private final JTextField nameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);

    private final JComboBox<DonationType> typeBox =
            new JComboBox<>(DonationType.values());

    private final JTextField amountField = new JTextField(20);

    // Payment (used for Online donations only)
    private final JComboBox<PaymentMethod> paymentBox =
            new JComboBox<>(PaymentMethod.values());
    private final JTextField cardLastFourField = new JTextField(20);
    private final JTextField receiptField = new JTextField(20);

    private final JCheckBox recurringCheckBox =
            new JCheckBox("Recurring donation");

    private final JCheckBox inMemoryOfCheckBox =
            new JCheckBox("In memory of");

    private final JTextField memoryNameField =
            new JTextField(20);

    private final JButton saveButton =
            new RoundedButton("Save Donation");

    private final JTextArea outputArea = new JTextArea(8, 35);

    private final DefaultTableModel donorTableModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Email", "Phone"}, 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable donorTable = new JTable(donorTableModel);

    public DonationView() {
        setTitle("Animal Rescue | Donations");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(950, 700));

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(LIGHT_GREEN);
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LIGHT_GREEN);
        header.add(header("Donation Management"), BorderLayout.CENTER);
        backBtn.setFont(FIELD);
        header.add(backBtn, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Donations", scrollable(buildDonationPanel()));
        tabs.addTab("Donors", scrollable(buildDonorsPanel()));

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(tabs, BorderLayout.CENTER);

        setContentPane(mainPanel);
        setSize(1100, 760);
        setLocationRelativeTo(null);

        memoryNameField.setEnabled(false);

        inMemoryOfCheckBox.addActionListener(e ->
                memoryNameField.setEnabled(
                        inMemoryOfCheckBox.isSelected()));

        typeBox.addActionListener(e -> updatePaymentFields());
        paymentBox.addActionListener(e -> updatePaymentFields());
        updatePaymentFields();
    }

    private JPanel buildDonationPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(LIGHT_GREEN);
        panel.setBorder(new EmptyBorder(16, 4, 4, 4));

        // Form card
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(WHITE);
        formCard.setBorder(new EmptyBorder(22, 22, 22, 22));

        for (JTextField field : new JTextField[]{
                nameField, emailField, phoneField, amountField,
                cardLastFourField, receiptField, memoryNameField}) {
            styleField(field);
        }
        styleCombo(paymentBox);
        styleCombo(typeBox);

        int row = 0;
        addField(formCard, "Donor Name", nameField, row++);
        addField(formCard, "Email Address", emailField, row++);
        addField(formCard, "Phone Number", phoneField, row++);
        addField(formCard, "Donation Type", typeBox, row++);
        addField(formCard, "Amount (EGP)", amountField, row++);
        addField(formCard, "Payment Method", paymentBox, row++);
        addField(formCard, "Card Last 4 Digits", cardLastFourField, row++);
        addField(formCard, "Receipt Message", receiptField, row++);

        recurringCheckBox.setBackground(WHITE);
        inMemoryOfCheckBox.setBackground(WHITE);
        recurringCheckBox.setFont(FIELD);
        inMemoryOfCheckBox.setFont(FIELD);

        addField(formCard, "Recurring", recurringCheckBox, row++);
        addField(formCard, "In Memory Of", inMemoryOfCheckBox, row++);
        addField(formCard, "Person's Name", memoryNameField, row++);

        saveButton.setPreferredSize(new Dimension(180, 42));

        GridBagConstraints buttonConstraints = new GridBagConstraints();
        buttonConstraints.gridx = 0;
        buttonConstraints.gridy = row;
        buttonConstraints.gridwidth = 2;
        buttonConstraints.anchor = GridBagConstraints.WEST;
        buttonConstraints.insets = new Insets(18, 0, 0, 0);
        formCard.add(saveButton, buttonConstraints);

        // Saved donations section
        JPanel historyPanel = new JPanel(new BorderLayout(0, 10));
        historyPanel.setBackground(LIGHT_GREEN);

        JLabel historyTitle = sectionTitle("Recent Donations");

        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        outputArea.setForeground(TEXT);
        outputArea.setBackground(WHITE);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setMargin(new Insets(12, 12, 12, 12));

        JScrollPane outputScrollPane = new JScrollPane(
                outputArea,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        outputScrollPane.setBorder(BorderFactory.createLineBorder(SECTION_BORDER));
        outputScrollPane.setPreferredSize(new Dimension(0, 220));
        outputScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        historyPanel.add(historyTitle, BorderLayout.NORTH);
        historyPanel.add(outputScrollPane, BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(historyPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildDonorsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(LIGHT_GREEN);
        panel.setBorder(new EmptyBorder(16, 4, 4, 4));
        panel.add(buildDonorTablePanel("Tracked Donors", donorTable), BorderLayout.CENTER);
        return panel;
    }

    private static JPanel buildDonorTablePanel(String title, JTable table) {
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setBackground(LIGHT_GREEN);
        tablePanel.add(sectionTitle(title), BorderLayout.NORTH);

        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(WHITE);
        table.setGridColor(SECTION_BORDER);
        table.setSelectionBackground(LIGHT_GREEN);
        table.setSelectionForeground(DARK_GREEN);
        table.setRowHeight(34);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(LABEL);
        table.getTableHeader().setBackground(WHITE);
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setPreferredSize(new Dimension(0, 32));
        table.setAutoCreateRowSorter(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] widths = new int[]{70, 220, 280, 180};
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(
                table,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(BorderFactory.createLineBorder(SECTION_BORDER));
        scrollPane.setPreferredSize(new Dimension(0, 420));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        tablePanel.add(scrollPane, BorderLayout.CENTER);
        return tablePanel;
    }

    private static JScrollPane scrollable(JPanel panel) {
        JScrollPane scrollPane = new JScrollPane(
                panel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    // Only Online donations are paid here, and only a card needs the last 4 digits.
    private void updatePaymentFields() {
        boolean online = getDonationType() == DonationType.ONLINE;
        paymentBox.setEnabled(online);
        cardLastFourField.setEnabled(online && getPaymentMethod() == PaymentMethod.CARD);
    }

    private void styleField(JTextField field) {
        RescueTheme.styleField(field);
        field.setPreferredSize(new Dimension(250, 38));
    }

    private static void addField(JPanel panel, String label, javax.swing.JComponent field, int row) {
        RescueTheme.addField(panel, label, field, row);
    }

    public void setDonors(List<Donor> donors) {
        donorTableModel.setRowCount(0);
        if (donors == null) {
            return;
        }
        for (Donor donor : donors) {
            donorTableModel.addRow(new Object[]{
                    donor.getId(),
                    donor.getName(),
                    donor.getEmail(),
                    donor.getPhone()
            });
        }
    }

    public DefaultTableModel getDonorTableModel() {
        return donorTableModel;
    }

    public JTable getDonorTable() {
        return donorTable;
    }

    public JButton getBackBtn() { return backBtn; }
    public String getDonorName() { return nameField.getText().trim(); }
    public String getDonorEmail() { return emailField.getText().trim(); }
    public String getDonorPhone() { return phoneField.getText().trim(); }
    public DonationType getDonationType() { return (DonationType) typeBox.getSelectedItem(); }
    public String getAmountText() { return amountField.getText().trim(); }
    public String getReceiptText() { return receiptField.getText().trim(); }
    public PaymentMethod getPaymentMethod() { return (PaymentMethod) paymentBox.getSelectedItem(); }
    public String getCardLastFour() { return cardLastFourField.getText().trim(); }
    public boolean isRecurringSelected() { return recurringCheckBox.isSelected(); }
    public boolean isInMemoryOfSelected() { return inMemoryOfCheckBox.isSelected(); }
    public String getMemoryName() { return memoryNameField.getText().trim(); }

    public void addSaveListener(ActionListener listener) {
        saveButton.addActionListener(listener);
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public void displayDonation(String message) {
        outputArea.append(message + "\n\n");
    }

    public void clearFields() {
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        amountField.setText("");
        receiptField.setText("");
        typeBox.setSelectedIndex(0);
        paymentBox.setSelectedIndex(0);
        cardLastFourField.setText("");
        recurringCheckBox.setSelected(false);
        inMemoryOfCheckBox.setSelected(false);
        memoryNameField.setText("");
        memoryNameField.setEnabled(false);
    }
}