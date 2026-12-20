package com.rescue.modules.user.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import static com.rescue.modules.shared.RescueTheme.*;

public class AuditLogView extends JFrame {
    private final JButton backBtn = new JButton("Back to Menu");
    private final JButton refreshBtn = new RoundedButton("Refresh");
    private final JComboBox<String> outcomeFilter = new JComboBox<>(new String[]{"All", "ALLOWED", "DENIED"});
    private final DefaultTableModel tableModel;
    private final JTable logTable;

    public AuditLogView() {
        setTitle("Animal Rescue | Audit Log");
        setSize(950, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBackground(LIGHT_GREEN);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LIGHT_GREEN);
        header.add(header("System Audit Log"), BorderLayout.CENTER);
        backBtn.setFont(FIELD);
        header.add(backBtn, BorderLayout.EAST);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        toolbar.setBackground(WHITE);
        toolbar.setBorder(BorderFactory.createLineBorder(SECTION_BORDER));
        JLabel filterLbl = new JLabel("Outcome:");
        filterLbl.setFont(LABEL);
        filterLbl.setForeground(TEXT);
        styleCombo(outcomeFilter);
        toolbar.add(filterLbl);
        toolbar.add(outcomeFilter);
        toolbar.add(refreshBtn);

        tableModel = new DefaultTableModel(
                new String[]{"Timestamp", "User", "Role", "Resource", "Operation", "Outcome", "Details"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        logTable = new JTable(tableModel);
        logTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        logTable.setForeground(TEXT);
        logTable.setBackground(WHITE);
        logTable.setGridColor(SECTION_BORDER);
        logTable.setSelectionBackground(LIGHT_GREEN);
        logTable.setSelectionForeground(DARK_GREEN);
        logTable.setRowHeight(24);
        logTable.getTableHeader().setFont(LABEL);
        logTable.getTableHeader().setBackground(WHITE);
        logTable.getTableHeader().setForeground(TEXT);

        JScrollPane scroll = new JScrollPane(logTable);
        scroll.setBorder(BorderFactory.createLineBorder(SECTION_BORDER));

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setBackground(LIGHT_GREEN);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(center, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    public DefaultTableModel getTableModel() { return tableModel; }
    public String getSelectedOutcomeFilter() { return (String) outcomeFilter.getSelectedItem(); }
    public JComboBox<String> getOutcomeFilter() { return outcomeFilter; }
    public JButton getRefreshBtn() { return refreshBtn; }
    public JButton getBackBtn() { return backBtn; }
}