package com.rescue.modules.adoption.view;

import com.rescue.modules.payment.model.PaymentMethod;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.util.List;

import static com.rescue.modules.shared.RescueTheme.*;

// The Adoptions screen: pick an animal and an adopter, enter the fee, press Complete Adoption.
// It only shows things; AdoptionCheckoutController decides what to do.
public class AdoptionView extends JFrame {

    private final JComboBox<String> animalBox = new JComboBox<>();
    private final JComboBox<String> adopterBox = new JComboBox<>();
    private final JTextField feeField = new JTextField("0", 20);
    private final JComboBox<PaymentMethod> paymentBox = new JComboBox<>(PaymentMethod.values());
    private final JTextField cardLastFourField = new JTextField(20);
    private final JButton adoptButton = new RoundedButton("Complete Adoption");
    private final JButton undoButton = new RoundedButton("Undo Last Adoption");
    private final JButton backBtn = new JButton("Back to Menu");

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new String[]{"Adoption #", "Animal", "Adopter", "Date"}, 0);
    private final JTable table = new JTable(tableModel);

    public AdoptionView() {
        setTitle("Animal Rescue | Adoptions");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(LIGHT_GREEN);
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(LIGHT_GREEN);
        headerPanel.add(header("Adoptions"), BorderLayout.CENTER);
        backBtn.setFont(FIELD);
        headerPanel.add(backBtn, BorderLayout.EAST);

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setBackground(WHITE);
        form.setBorder(new EmptyBorder(22, 22, 22, 22));
        styleCombo(animalBox);
        styleCombo(adopterBox);
        styleCombo(paymentBox);
        styleField(feeField);
        styleField(cardLastFourField);
        feeField.setPreferredSize(new Dimension(250, 38));
        cardLastFourField.setPreferredSize(new Dimension(250, 38));

        addField(form, "Animal (available)", animalBox, 0);
        addField(form, "Adopter", adopterBox, 1);
        addField(form, "Adoption Fee (EGP)", feeField, 2);
        addField(form, "Payment Method", paymentBox, 3);
        addField(form, "Card Last 4 Digits", cardLastFourField, 4);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setBackground(WHITE);
        adoptButton.setPreferredSize(new Dimension(200, 42));
        undoButton.setPreferredSize(new Dimension(200, 42));
        buttons.add(adoptButton);
        buttons.add(javax.swing.Box.createHorizontalStrut(12));
        buttons.add(undoButton);
        addField(form, "", buttons, 5);

        table.setDefaultEditor(Object.class, null);   // the table is read-only
        table.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(SECTION_BORDER));
        scroll.getViewport().setBackground(WHITE);
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setBackground(LIGHT_GREEN);
        tablePanel.add(sectionTitle("Adoption Records"), BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);
        tablePanel.setPreferredSize(new Dimension(700, 200));

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setBackground(LIGHT_GREEN);
        center.add(form, BorderLayout.NORTH);
        center.add(tablePanel, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(center, BorderLayout.CENTER);
        setContentPane(mainPanel);
        pack();
        setLocationRelativeTo(null);

        // Only a card needs the last 4 digits.
        paymentBox.addActionListener(e -> updateCardField());
        updateCardField();
    }

    private void updateCardField() {
        cardLastFourField.setEnabled(getPaymentMethod() == PaymentMethod.CARD);
    }

    // ---------- the controller fills the screen with these ----------

    public void setAnimals(List<String> animals) {
        animalBox.removeAllItems();
        for (String animal : animals) {
            animalBox.addItem(animal);
        }
    }

    public void setAdopters(List<String> adopters) {
        adopterBox.removeAllItems();
        for (String adopter : adopters) {
            adopterBox.addItem(adopter);
        }
    }

    public void clearRecords() {
        tableModel.setRowCount(0);
    }

    public void addRecord(int id, String animal, String adopter, String date) {
        tableModel.addRow(new Object[]{id, animal, adopter, date});
    }

    public void clearPayment() {
        feeField.setText("0");
        cardLastFourField.setText("");
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    // ---------- the controller reads the form with these ----------

    // Items look like "3 - Bondok (Dog)", so the id is the number before " - ".
    public int getSelectedAnimalId() {
        return idOf((String) animalBox.getSelectedItem());
    }

    public int getSelectedAdopterId() {
        return idOf((String) adopterBox.getSelectedItem());
    }

    private int idOf(String item) {
        if (item == null) {
            return -1;
        }
        return Integer.parseInt(item.split(" - ")[0]);
    }

    public String getFeeText() {
        return feeField.getText().trim();
    }

    public PaymentMethod getPaymentMethod() {
        return (PaymentMethod) paymentBox.getSelectedItem();
    }

    public String getCardLastFour() {
        return cardLastFourField.getText().trim();
    }

    public void addAdoptListener(ActionListener listener) {
        adoptButton.addActionListener(listener);
    }

    public void addUndoListener(ActionListener listener) {
        undoButton.addActionListener(listener);
    }

    public JButton getBackBtn() {
        return backBtn;
    }
}
