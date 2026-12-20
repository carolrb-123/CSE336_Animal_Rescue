package com.rescue.modules.user.view;

import com.rescue.modules.user.model.LookupItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import static com.rescue.modules.shared.RescueTheme.*;

public class LookupTableView extends JFrame {
    private final JButton backBtn = new JButton("Back to Menu");
    private final JComboBox<String> categoryCombo = new JComboBox<>(LookupItem.CATEGORIES);
    private final JTextField valueField = new JTextField(16);
    private final JComboBox<String> filterCombo = new JComboBox<>(new String[]{"All", "Species", "Skill", "Event Type"});

    private final JButton addBtn = new RoundedButton("Add Entry");
    private final JButton updateBtn = new RoundedButton("Update Selected");
    private final JButton deleteBtn = new RoundedButton("Delete Selected");
    private final JButton clearBtn = new RoundedButton("Clear");

    private final DefaultTableModel tableModel;
    private final JTable table;

    public LookupTableView() {
        setTitle("Animal Rescue | Lookup Tables");
        setSize(820, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 18));
        mainPanel.setBackground(LIGHT_GREEN);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LIGHT_GREEN);
        header.add(header("Lookup Tables (Species, Skills, Event Types)"), BorderLayout.CENTER);
        backBtn.setFont(FIELD);
        header.add(backBtn, BorderLayout.EAST);

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(WHITE);
        formCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        styleCombo(categoryCombo);
        styleField(valueField);

        addField(formCard, "Category", categoryCombo, 0);
        addField(formCard, "Value", valueField, 1);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setBackground(WHITE);
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);

        GridBagConstraints bc = new GridBagConstraints();
        bc.gridx = 0;
        bc.gridy = 2;
        bc.gridwidth = 2;
        bc.anchor = GridBagConstraints.WEST;
        bc.insets = new Insets(16, 0, 0, 0);
        formCard.add(btnPanel, bc);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setBackground(LIGHT_GREEN);
        JLabel filterLbl = new JLabel("Filter by Category:");
        filterLbl.setFont(LABEL);
        filterLbl.setForeground(TEXT);
        styleCombo(filterCombo);
        filterBar.add(filterLbl);
        filterBar.add(filterCombo);

        tableModel = new DefaultTableModel(new String[]{"ID", "Category", "Value"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(WHITE);
        table.setGridColor(SECTION_BORDER);
        table.setSelectionBackground(LIGHT_GREEN);
        table.setSelectionForeground(DARK_GREEN);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(LABEL);
        table.getTableHeader().setBackground(WHITE);
        table.getTableHeader().setForeground(TEXT);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 8));
        tablePanel.setBackground(LIGHT_GREEN);
        tablePanel.add(filterBar, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(SECTION_BORDER));
        tablePanel.add(scroll, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(LIGHT_GREEN);
        center.add(formCard, BorderLayout.NORTH);
        center.add(tablePanel, BorderLayout.CENTER);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(center, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    public DefaultTableModel getTableModel() { return tableModel; }
    public JTable getTable() { return table; }
    public String getCategory() { return (String) categoryCombo.getSelectedItem(); }
    public String getValueText() { return valueField.getText().trim(); }
    public String getSelectedFilter() { return (String) filterCombo.getSelectedItem(); }
    public JComboBox<String> getFilterCombo() { return filterCombo; }

    public void setFields(String category, String value) {
        categoryCombo.setSelectedItem(category);
        valueField.setText(value);
    }

    public void clearFields() {
        valueField.setText("");
        table.clearSelection();
    }

    public JButton getAddBtn() { return addBtn; }
    public JButton getUpdateBtn() { return updateBtn; }
    public JButton getDeleteBtn() { return deleteBtn; }
    public JButton getClearBtn() { return clearBtn; }
    public JButton getBackBtn() { return backBtn; }
}